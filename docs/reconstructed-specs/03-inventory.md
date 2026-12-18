# Đặc tả tái dựng: Kho, nhà cung cấp và công thức

Tài liệu được suy ra từ mã Java/JavaFX và SQL trong bản mã nguồn hiện tại; không phải đặc tả gốc hay bằng chứng hệ thống đã chạy đúng trên Oracle. Các mô tả hành vi dưới đây dựa trên thân hàm, không mặc định bình luận mã là yêu cầu đã được thực thi.

## 1. Phạm vi và nguồn đối chiếu

Phân hệ gồm danh mục nguyên liệu, nhà cung cấp, định mức công thức, nhập kho theo lô, xuất sản xuất/hủy, tồn kho, thẻ kho, kiểm kê và truy xuất nguồn gốc. Giao diện JavaFX nằm tại `src/main/resources/fxml/kho/`; controller tại `src/main/java/com/bakery/views/controllers/kho/`; service, DAO, DTO lần lượt tại `src/main/java/com/bakery/services/kho/`, `src/main/java/com/bakery/model/dao/kho/`, `src/main/java/com/bakery/model/dto/kho/`.

Nguồn dữ liệu chính: `database/01_tables/03_stock_recipe.sql`, `database/02_constraints/03_ck_stock_recipe.sql`, `database/05_procedures/cud/proc_material_cud.sql`, `proc_supplier_cud.sql`, `proc_stock_cud.sql`, `proc_huy_phieunhapkho.sql`; trigger trong `database/04_triggers/03_trg_stock_recipe/`.

## 2. Mô hình dữ liệu

| Thực thể | Thuộc tính và quan hệ quan trọng |
| --- | --- |
| DONVITINH | Mã identity, tên bắt buộc; thời điểm xóa và nhân viên xóa |
| NGUYENLIEU | Tên duy nhất, xuất xứ, đơn vị bắt buộc, giá vốn bình quân, tồn tổng, mức an toàn, cờ VSATTP, hệ số quy đổi mặc định 1, phiên bản mặc định 1; hỗ trợ xóa mềm |
| NHACUNGCAP | Tên và điện thoại bắt buộc, điện thoại duy nhất, địa chỉ; hỗ trợ xóa mềm |
| CONGTHUC | Khóa ghép (sản phẩm, nguyên liệu), định mức `SOLUONGTIEUHAO` có 3 chữ số thập phân |
| PHIEUNHAPKHO | Mã, ngày nhập, nhân viên, nhà cung cấp bắt buộc, tổng tiền |
| CTPHIEUNHAP | Mỗi dòng là một lô có mã riêng; phiếu nhập, nguyên liệu, số lượng ban đầu, đơn giá, số lượng còn lại, NSX, HSD, mã vạch lô |
| PHIEUXUATKHO | Ngày, lý do, nhân viên; chi tiết nguyên liệu theo (phiếu, lô) hoặc thành phẩm theo (phiếu, sản phẩm) |
| MESANXUAT | Sản phẩm, lượng sản xuất, ngày, nhân viên, phiếu xuất liên kết, HSD, lượng còn lại |

Ràng buộc SQL: tồn tổng và mức an toàn không âm; lượng nhập/xuất dương; đơn giá nhập không âm; lượng còn lại không âm; cờ VSATTP thuộc 0/1; tổng nhập không âm. Bốn lý do xuất được cho phép đúng chuỗi: `Lam banh`, `San pham hong`, `Nguyen lieu hong`, `Sai sot trong qua trinh lam banh`.

Chưa thấy CHECK trong tệp ràng buộc kho bảo đảm định mức công thức dương, hệ số quy đổi dương, lượng còn lại không vượt lượng gốc hoặc NSX <= HSD. Service công thức có kiểm tra định mức dương, nhưng không nên coi đó là ràng buộc toàn hệ thống.

## 3. Nguyên liệu

`NguyenLieuService.java` cung cấp tải danh sách hoạt động, tìm theo tên, thêm/sửa/xóa và thêm nguyên liệu kèm nhập lần đầu. Tên được trim, không rỗng, chặn trùng không phân biệt hoa thường trong danh sách DAO trả về; mã đơn vị phải > 0. Mức an toàn âm được ép về 0. Tìm không có kết quả phát sinh thông báo lỗi.

Thêm kèm nhập đầu yêu cầu NCC, lượng và đơn giá dương; trả về mã nguyên liệu và phiếu nhập. `PROC_THEM_NGUYENLIEU_VA_NHAP_KHO` tạo nguyên liệu, phiếu, lô, log rồi COMMIT; lỗi ROLLBACK. Số lượng lưu là lượng nhập nhân hệ số quy đổi. Thủ tục này không có bước tạo phiếu chi như thủ tục nhập kho thông thường: đây là khác biệt hiện hữu cần xác minh nghiệp vụ tài chính.

`PROC_XOA_NGUYENLIEU` xóa mềm khi có lịch sử nhập, ghi người/thời điểm xóa và tăng phiên bản; nếu không có lịch sử thì DELETE. Quan hệ công thức có thể tiếp tục gây lỗi khóa ngoại khi xóa cứng. Sửa tăng phiên bản; chưa đủ bằng chứng trong phạm vi này để khẳng định phiên bản luôn được dùng làm khóa lạc quan.

## 4. Nhà cung cấp

`NhaCungCapService.java` cho tải, tìm theo tên/điện thoại, thêm/sửa/xóa. Tìm kiếm xử lý trong bộ nhớ, tên không phân biệt hoa thường; service bắt buộc tên. SQL bắt buộc và duy nhất điện thoại.

`proc_supplier_cud.sql`: thêm trả mã, sửa dùng NVL nên tham số NULL giữ giá trị cũ; xóa mềm nếu từng có phiếu nhập, xóa cứng nếu chưa có. Mỗi thao tác COMMIT/ROLLBACK độc lập. Thủ tục sửa không lọc `THOIDIEMXOA IS NULL`; không suy ra rằng DB cấm sửa NCC đã ngừng giao dịch. Service có ánh xạ một số mã lỗi sang thông báo thân thiện, nhưng lỗi UNIQUE bị procedure bọc lại có thể không trùng mã mà service dự kiến.

## 5. Nhập kho và nhập tệp

Giao diện `NhapKhoView.fxml` và `NhapKhoViewFXMLController.java`; DAO `PhieuNhapKhoDAO.java`; xử lý tệp `NhapKhoService.java`. Tài nguyên mẫu: `src/main/resources/samples/nhap_kho_mau_hopLe.json`, `.csv`, `nhap_kho_mau_coLoi.json`.

Luồng cốt lõi:

1. Chọn NCC, nhân viên/ca hiện tại và danh sách lô.
2. Dữ liệu JSON dùng các khóa `maNL`, `tenNL`, `xuatXu`, `maDVT`, `soLuong`, `donGia`, `ngaySanXuat`, `hanSuDung`; ngày định dạng ISO YYYY-MM-DD.
3. `PROC_TAOPHIEUNHAPKHO` tạo phiếu, đọc JSON_TABLE. Nếu mã nguyên liệu thiếu/0, tìm nguyên liệu hoạt động cùng tên sau trim/upper; nếu chưa có thì tạo mới. Mã đã có được dùng trực tiếp.
4. Lấy hệ số quy đổi, lưu lượng cơ sở và lượng còn lại bằng lượng đầu vào × hệ số. Trigger tính tồn, giá vốn và tổng phiếu.
5. Tạo phiếu chi thuộc loại `Nhap hang`/`Chi` đang hoạt động, số tiền bằng tổng lượng đầu vào × đơn giá; gắn phiếu nhập, nhân viên và ca (0 chuyển NULL).
6. Ghi HOATDONGNHANVIEN nhóm KHO, COMMIT. Lỗi bất kỳ ROLLBACK và trả lỗi nhập kho.

Validation nhập tệp: danh sách không rỗng; nguyên liệu mới phải có tên; lượng và đơn giá > 0; HSD nếu có không được trước hôm nay. CSV UTF-8 hỗ trợ BOM, dò tên cột không phân biệt hoa thường nhưng tách bằng dấu phẩy đơn giản, không hỗ trợ đầy đủ trường có dấu phẩy trong dấu nháy. JSON parser tự viết bằng regex chỉ phù hợp object phẳng. Số lỗi chuyển thành 0; ngày sai định dạng chuyển NULL.

Giới hạn thực tế: `maDVT` trong tệp không được parser giữ lại và payload luôn ghi `maDVT:1`. Trường `maVachLo` của DTO được dùng tạm để mang xuất xứ; thủ tục nhập không INSERT MAVACH_LO. Không được mô tả rằng nhập file đã bảo toàn đơn vị hoặc mã vạch lô.

`TRG_KIEMTRA_HSD`: HSD phải cách ngày nhập hơn 10 ngày (đúng 10 ngày cũng bị chặn); khi sửa không được kéo dài HSD. NULL không thỏa biểu thức so sánh nên không bị chặn bởi điều kiện này. Quy tắc DB chặt hơn kiểm tra ngày trong service.

Hủy phiếu qua `PROC_HUYPHIEUNHAPKHO`: khóa phiếu; chặn nếu có lô còn lại ít hơn lượng nhập; đánh dấu phiếu chi liên quan `Đã hủy`, bỏ liên kết MAPN; xóa lô rồi xóa phiếu. Trigger hoàn tồn/giá vốn. Giao dịch COMMIT hoặc ROLLBACK toàn bộ.

## 6. Công thức, giá vốn và khả năng sản xuất

`CongThucService.java`, `CongThucDAO.java`, `CongThucPresenter.java`, `CongThucView.fxml`: chọn sản phẩm, xem nguyên liệu/định mức/giá, thêm hoặc cập nhật một dòng qua `PROC_UPSERT_CONGTHUC`, xóa qua `PROC_XOA_CONGTHUC`; chỉ chấp nhận mã SP/NL và định mức dương ở service. Có truy vấn công thức kèm tồn kho, nhân định mức theo số bánh dự kiến và tính giá vốn xem trước.

`database/03_functions/func_calccost.sql`: giá vốn BOM = tổng (định mức × giá vốn bình quân nguyên liệu). `func_availability.sql`: `FUNC_SOLUONGKHADUNG` trả 0 nếu không có công thức; còn lại lấy MIN(FLOOR(tồn/định mức)) trên các dòng định mức dương; lỗi trả 0. Đây là dự báo theo tồn tổng, không lọc hạn sử dụng từng lô.

Trigger `trg_recalc_product_cost.sql` tính lại giá vốn, giá bán = 2 × giá vốn, làm tròn tới nghìn khi kết quả >= 1.000; tăng phiên bản SP. Trigger áp dụng cho mọi SP hoạt động còn xuất hiện trong CONGTHUC. Khi xóa dòng công thức cuối cùng của một SP, SP ấy không nằm trong tập cập nhật, vì vậy có nguy cơ giữ giá cũ. `trg_update_product_cost_on_nl_change.sql` cập nhật các SP liên quan khi giá vốn NL thay đổi.

`trg_avgcost_tolstock.sql` duy trì giá bình quân theo giá trị tồn cũ và lượng/giá lô nhập; hỗ trợ INSERT/UPDATE/DELETE. `trg_total_imports.sql` cộng trừ tổng phiếu theo lượng lưu × đơn giá. Với hệ số quy đổi khác 1, tổng này có thể khác phiếu chi (tính lượng đầu vào × đơn giá); đơn giá chưa được chia cho hệ số trong procedure. Cần quyết định rõ đơn giá thuộc đơn vị nhập hay đơn vị cơ sở trước khi dùng số liệu kế toán.

## 7. Xuất sản xuất, hủy và mẻ

`XuatKhoSanXuatService.java` kiểm tra SP, lượng, NV dương và có công thức trước khi gọi `PROC_XUATKHOSANXUAT`. Hỗ trợ nhiều SP bằng JSON `[{"maSP":1,"soLuong":5}]` qua `PROC_XUATKHOMULTISANXUAT`; service chỉ chặn payload trống và NV không hợp lệ.

Thủ tục xuất đơn: duyệt nguyên liệu theo MANL tăng dần, khóa tồn nguyên liệu bằng FOR UPDATE, kiểm tra đủ định mức, tạo phiếu lý do `Lam banh`, tạo MESANXUAT, phân bổ lượng cần trên các lô có tồn, tạo chi tiết xuất; nếu tổng lô thiếu dù tồn tổng đủ thì báo tồn ảo và rollback. Sau cùng tăng tồn SP, ghi log, commit. Có `DBMS_SESSION.SLEEP(5)` mỗi nguyên liệu trong luồng đơn, là dấu hiệu mã demo đồng thời ảnh hưởng thời gian chờ thực tế.

Dù bình luận Java gọi FIFO, SQL thực thi sắp `HANSUDUNG ASC, MALO ASC`: ưu tiên hạn gần nhất, tức FEFO. Cursor chỉ lọc tồn > 0, không loại lô đã hết hạn. `func_fefo.sql` cũng trả danh sách ưu tiên và không lọc lô quá hạn.

`trg_materials_export.sql` giảm tồn lô và tồn tổng theo chênh lệch chi tiết xuất, có hoàn ngược khi DELETE. `trg_set_expiry_batch.sql` khởi tạo HSD mẻ = ngày sản xuất lấy phần ngày + thời gian bảo quản SP; tồn mẻ ban đầu = lượng sản xuất.

Cùng `proc_stock_cud.sql` có `PROC_XUATHUYBANH`, `PROC_XUATNGUYENLIEUHONG`, `PROC_XUATSAISOTBANH`. Trigger `trg_remove_expired_cakes.sql` giảm tồn SP theo chi tiết xuất TP, chặn tồn âm. Không suy diễn rằng mọi luồng hủy đều phân bổ đầy đủ lượng hủy vào từng MESANXUAT; cần đối chiếu thêm các thủ tục hết hạn `proc_xuat_hethan_banh.sql`, `job_quet_banh_hethan.sql` khi đặc tả toàn bộ vòng đời mẻ.

## 8. Tồn, thẻ kho, truy xuất và báo cáo

`KiemKeKhoViewFXMLController.java` hiển thị nguyên liệu và thành phẩm. NL hết khi tồn <= 0, sắp hết khi tồn <= mức an toàn; SP hết khi <= 0, sắp hết khi < 5. Nút làm mới tải lại dữ liệu ở background. Chưa thấy luồng nhập số đếm thực tế và tự điều chỉnh chênh lệch trong controller này; “kiểm kê” hiện chủ yếu là xem tồn và lập báo cáo phiếu nhập.

`TheKhoService.java`/`TheKhoDAO.java`, `database/06_views/vw_stock_material.sql`: biến động từng NL, bộ lọc ngày, tổng hợp tồn đầu/nhập/xuất/tồn cuối. View hợp nhất nhập và mọi chi tiết xuất NL; tất cả dòng xuất được gán `XUAT_SX`/“Xuất sản xuất”, kể cả phiếu lý do hỏng nếu dùng cùng bảng. Giá trị xuất dùng đơn giá lô gốc. Lượng còn lại được đọc hiện tại, không phải ảnh chụp tại thời điểm lịch sử. Service bắt lỗi và trả danh sách rỗng hoặc bốn số 0, nên UI có thể không phân biệt lỗi dữ liệu với không có phát sinh.

`TraCuuNguonGocService.java`/`TraCuuNguonGocDAO.java`, `database/06_views/vw_traceability.sql`: lọc mẻ theo tên SP/ngày, chọn mẻ xem phiếu xuất → lô nhập → phiếu nhập → NCC, gồm lượng dùng, ngày, giá và thông tin liên hệ. View liên kết mẻ với toàn bộ dòng xuất của MAPX. Với phiếu xuất nhiều SP dùng chung MAPX, lượng nguyên liệu trả cho mỗi mẻ có thể là toàn phiếu; chưa đủ bằng chứng coi đó là phân bổ chính xác theo sản phẩm.

Báo cáo Jasper: `src/main/resources/reports/kho/phieu_nhap_kho.jrxml`, `phieu_xuat_kho.jrxml`, `bao_cao_kiem_ke_nhap_kho.jrxml`. Luồng lập báo cáo kiểm kê gọi `PROC_LAPBAOCAOPHIEUNHAP` trong `database/05_procedures/proc_lapbaocao_phieunhap.sql`, có kịch bản đếm rồi đọc sau khoảng chờ 20 giây để minh họa phantom read; controller hiển thị xác nhận và xuất PDF. Đây có thành phần phục vụ demo, không nên mặc định là quy trình kiểm kê vận hành hoàn chỉnh.

## 9. Phân quyền quan sát được và điểm cần xác nhận

`KhoViewFXMLController.java` lấy quyền NHAP_KHO từ PhanQuyenService để ẩn tab nhập. Thợ bếp bị bỏ NCC, kiểm kê, nhập và cả truy xuất trong thân hàm hiện tại, dù JavaDoc nói được xem truy xuất. Thủ kho bị bỏ tab NCC trong shell với chú thích có màn hình riêng. Cần kiểm tra menu và ma trận quyền để kết luận khả năng truy cập toàn ứng dụng; ẩn tab không đồng nghĩa DB đã kiểm soát quyền thao tác.

Các điểm chưa kiểm chứng khi chạy: cài đặt SQL thành công, quyền Oracle, đồng thời nhiều phiên, tính nhất quán tổng tồn/lô, in báo cáo và đường đi thao tác thực tế. Các tình huống nghiệm thu cần ưu tiên: HSD đúng 10/11 ngày và NULL; nhập có hệ số khác 1; hủy phiếu đã xuất một phần; thiếu tồn lô nhưng đủ tồn tổng; xóa công thức cuối; dùng lô quá hạn khi xuất; truy xuất một phiếu sản xuất nhiều SP; thêm NL kèm nhập đầu có sinh chi hay không; xử lý trùng điện thoại và lỗi tải thẻ kho.
