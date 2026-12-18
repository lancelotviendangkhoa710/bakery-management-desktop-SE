# Use case tái dựng — kho, nguyên liệu, nhà cung cấp, sản phẩm và sản xuất

## Cách đọc và giới hạn bằng chứng

Đây là đặc tả tái dựng từ mã nguồn hiện tại, không phải đặc tả gốc. ID UC-KHO-* do tài liệu này đặt để truy vết, không khẳng định trùng mã use case trong báo cáo trước đây. Chưa chạy ứng dụng/Oracle hoặc kiểm thử các tiêu chí nghiệm thu dưới đây. “Nghiệm thu” là tình huống cần kiểm tra dựa trên hành vi mã, không phải kết quả test đã đạt.

Tác nhân ghi “người có quyền” nghĩa là tài khoản được menu/ma trận quyền cho phép mở chức năng; không suy ra quyền ghi DB chỉ từ việc hiện nút. Vai trò cụ thể cần đối chiếu `src/main/java/com/bakery/services/nhansu/PhanQuyenService.java`. Tiền điều kiện chung của các thao tác DB: đăng nhập, kết nối Oracle hoạt động, schema/procedure/trigger đã cài. Khi procedure có COMMIT/ROLLBACK, lỗi phải hoàn giao dịch của procedure; điều này chưa được kiểm chứng chạy thực tế.

Các đường dẫn rút gọn dưới đây được định nghĩa chính xác:

- `S/` = `src/main/java/com/bakery/services/kho/`.
- `D/` = `src/main/java/com/bakery/model/dao/kho/`.
- `C/` = `src/main/java/com/bakery/views/controllers/kho/`.
- `F/` = `src/main/resources/fxml/kho/`.
- `P/` = `database/05_procedures/cud/`.
- `T/` = `database/04_triggers/03_trg_stock_recipe/`.

## UC-KHO-01 — Mở phân hệ kho

- **Tác nhân:** người dùng được cấp quyền; có nhánh thợ bếp, thủ kho.
- **Tiền điều kiện:** phiên đăng nhập có thông tin vai trò và chức năng.
- **Dữ liệu:** vai trò, quyền NHAP_KHO, tab đích.
- **Luồng chính:** khởi tạo shell; lấy quyền; loại tab không được truy cập; chọn Thẻ kho; khi menu yêu cầu chuyển tab thì chỉ chọn tab còn trong TabPane.
- **Thay thế/lỗi:** tabKey không nhận diện dùng Thẻ kho; tab bị loại không được chọn. Chưa xác minh khả năng truy cập trực tiếp controller ngoài shell.
- **Hậu điều kiện:** hiển thị tập tab sau áp quyền; không thay đổi kho.
- **Quy tắc:** thiếu NHAP_KHO thì bỏ tab nhập; thợ bếp còn bị bỏ NCC, kiểm kê, nhập và truy xuất; thủ kho bị bỏ tab NCC trong shell. JavaDoc cho thợ bếp xem truy xuất mâu thuẫn thân hàm; lấy thân hàm làm bằng chứng.
- **Nghiệm thu:** mở cùng shell với từng vai trò; xác nhận tab bị loại không thể được chọn bằng chuyenTab; đối chiếu menu NCC riêng của thủ kho.
- **Nguồn:** `C/KhoViewFXMLController.java`, `F/KhoView.fxml`.

## UC-KHO-02 — Tra cứu nguyên liệu

- **Tác nhân:** người có quyền xem danh mục nguyên liệu.
- **Tiền điều kiện:** điều kiện chung; có thể chưa có nguyên liệu.
- **Dữ liệu:** từ khóa tên; kết quả gồm tên, xuất xứ, đơn vị, giá vốn, tồn và mức an toàn.
- **Luồng chính:** tải nguyên liệu hoạt động; nhập từ khóa; service trim và gọi DAO tìm; trả danh sách để hiển thị.
- **Thay thế/lỗi:** từ khóa NULL/rỗng tải toàn bộ; không tìm thấy báo “Không tìm thấy nguyên liệu nào phù hợp”; lỗi DB truyền lên tầng gọi.
- **Hậu điều kiện:** chỉ đọc; dữ liệu kho không đổi.
- **Quy tắc:** danh sách sử dụng cho quản lý là nguyên liệu chưa xóa mềm; không coi “không tìm thấy” đồng nghĩa lỗi DB.
- **Nghiệm thu:** thử từ khóa trống, khoảng trắng, tên có kết quả và tên không có; nguyên liệu đã xóa mềm không xuất hiện trong danh sách hoạt động.
- **Nguồn:** `S/NguyenLieuService.java`, `D/NguyenLieuDAO.java`, `C/NguyenLieuViewFXMLController.java`, `F/NguyenLieuView.fxml`.

## UC-KHO-03 — Thêm nguyên liệu

- **Tác nhân:** người có quyền quản lý nguyên liệu.
- **Tiền điều kiện:** có đơn vị tính hợp lệ.
- **Dữ liệu:** tên, xuất xứ tùy chọn, mức tồn an toàn, mã đơn vị, nhân viên.
- **Luồng chính:** nhập dữ liệu; trim tên/xuất xứ; kiểm tra tên và đơn vị; kiểm tra trùng tên trong danh sách hoạt động; tạo DTO; DAO gọi thủ tục; nhận mã mới > 0.
- **Thay thế/lỗi:** tên trống/đơn vị <= 0/trùng tên bị chặn; mã trả về < 1 báo không thể thêm; lỗi SQL làm rollback thủ tục.
- **Hậu điều kiện:** có bản ghi nguyên liệu mới; thao tác này riêng lẻ không đồng nghĩa đã có tồn nhập.
- **Quy tắc:** so tên không phân biệt hoa thường; mức an toàn âm bị ép 0; NGUYENLIEU có tên UNIQUE và FK đơn vị. Trigger VSATTP chặn ghi cờ 0.
- **Nghiệm thu:** tên có khoảng trắng được chuẩn hóa; tên đổi hoa/thường bị phát hiện trùng; mức -1 trở thành 0; đơn vị không tồn tại thất bại ở DB.
- **Nguồn:** `S/NguyenLieuService.java`, `D/NguyenLieuDAO.java`, `P/proc_material_cud.sql`, `database/01_tables/03_stock_recipe.sql`, `T/trg_check_hygienic_food.sql`.

## UC-KHO-04 — Thêm nguyên liệu kèm nhập lần đầu

- **Tác nhân:** người có quyền thực hiện chức năng thêm và nhập đầu.
- **Tiền điều kiện:** đơn vị, NCC, NV hợp lệ; cấu hình HSD phù hợp.
- **Dữ liệu:** dữ liệu UC-03, NCC, lượng, đơn giá, NSX/HSD tùy chọn; procedure hỗ trợ hệ số quy đổi mặc định 1.
- **Luồng chính:** validate tên/đơn vị/NCC, lượng và giá; kiểm tra trùng; procedure tạo NL → phiếu nhập → lô với lượng cơ sở → log; commit; trả mã NL và MAPN.
- **Thay thế/lỗi:** NCC <= 0, lượng/giá <= 0 chặn ở service; vi phạm hạn dùng/FK/UNIQUE rollback toàn bộ.
- **Hậu điều kiện:** NL và phiếu/lô cùng tồn tại; trigger cập nhật tồn và giá vốn.
- **Quy tắc:** lượng cơ sở = lượng nhập × hệ số; mức an toàn âm ép 0; thủ tục này không tạo PHIEUTHUCHI như nhập kho thường. Chưa xác minh có bước bổ sung tài chính ở nơi gọi khác.
- **Nghiệm thu:** nhập hợp lệ có đủ NL/phiếu/lô; HSD không hợp lệ không để sót NL; đối chiếu có/không phiếu chi; thử hệ số khác 1 khi gọi procedure.
- **Nguồn:** `S/NguyenLieuService.java#themNguyenLieuVaNhapKho`, `D/NguyenLieuDAO.java`, `P/proc_material_cud.sql#PROC_THEM_NGUYENLIEU_VA_NHAP_KHO`.

## UC-KHO-05 — Sửa nguyên liệu

- **Tác nhân:** người có quyền quản lý nguyên liệu.
- **Tiền điều kiện:** chọn nguyên liệu đang quản lý; có đơn vị hợp lệ.
- **Dữ liệu:** mã NL, tên, xuất xứ, mức an toàn, đơn vị.
- **Luồng chính:** kiểm tra dữ liệu như thêm; bỏ qua chính mã hiện tại khi so trùng; gọi DAO sửa; procedure cập nhật và tăng PHIENBAN; báo thành công khi DAO trả true.
- **Thay thế/lỗi:** trùng tên NL khác bị chặn; DAO false báo không thể cập nhật; lỗi DB rollback.
- **Hậu điều kiện:** thông tin được cập nhật; dữ liệu lô cũ không được service này tái diễn giải thành lần nhập mới.
- **Quy tắc:** tên trim; mức an toàn âm ép 0. Chưa xác minh việc đổi đơn vị có quy đổi lại lượng tồn/lịch sử; không coi đó là hành vi đã hỗ trợ.
- **Nghiệm thu:** giữ nguyên tên được chấp nhận; dùng tên NL khác bị chặn; sửa tăng phiên bản; kiểm tra riêng trường hợp đổi đơn vị khi có tồn.
- **Nguồn:** `S/NguyenLieuService.java#suaNguyenLieu`, `D/NguyenLieuDAO.java`, `C/SuaNguyenLieuDialogController.java`, `P/proc_material_cud.sql`.

## UC-KHO-06 — Xóa nguyên liệu

- **Tác nhân:** người có quyền xóa; mã nhân viên dùng ghi nhận người xóa.
- **Tiền điều kiện:** chọn mã NL tồn tại.
- **Dữ liệu:** maNL, maNv.
- **Luồng chính:** service gọi DAO; procedure kiểm tra lịch sử nhập; có lịch sử thì ghi THOIDIEMXOA/MANX và tăng phiên bản; chưa có thì DELETE; commit.
- **Thay thế/lỗi:** không xóa được/DAO false báo lỗi; FK từ công thức có thể khiến xóa cứng thất bại; rollback khi lỗi.
- **Hậu điều kiện:** NL bị loại khỏi danh sách hoạt động hoặc bị xóa vật lý; lịch sử nhập được bảo toàn ở nhánh xóa mềm.
- **Quy tắc:** nhánh xóa dựa vào lịch sử nhập, không đơn giản dựa tồn bằng 0.
- **Nghiệm thu:** NL từng nhập nhưng hết tồn vẫn xóa mềm; NL mới không quan hệ xóa cứng; NL trong công thức chưa nhập cần xác nhận thông báo FK.
- **Nguồn:** `S/NguyenLieuService.java#xoaNguyenLieu`, `P/proc_material_cud.sql#PROC_XOA_NGUYENLIEU`.

## UC-KHO-07 — Tra cứu nhà cung cấp

- **Tác nhân:** người có quyền xem NCC.
- **Tiền điều kiện:** điều kiện chung.
- **Dữ liệu:** từ khóa tên hoặc điện thoại; danh sách NCC.
- **Luồng chính:** tải danh sách qua DAO; service lọc trong bộ nhớ theo tên chứa từ khóa hoặc SDT chứa từ khóa.
- **Thay thế/lỗi:** NULL/rỗng trả tất cả; không khớp trả danh sách rỗng; lỗi tải DB truyền lên.
- **Hậu điều kiện:** chỉ đọc.
- **Quy tắc:** tên tìm không phân biệt hoa thường; từ khóa được trim.
- **Nghiệm thu:** tìm một phần tên, SDT, từ khóa rỗng, không có kết quả; đối chiếu danh sách hoạt động sau xóa mềm.
- **Nguồn:** `S/NhaCungCapService.java`, `D/NhaCungCapDAO.java`, `C/QuanLyNhaCungCapViewFXMLController.java`.

## UC-KHO-08 — Thêm hoặc sửa nhà cung cấp

- **Tác nhân:** người có quyền quản lý NCC.
- **Tiền điều kiện:** sửa cần mã tồn tại; thêm không cần chọn bản ghi.
- **Dữ liệu:** tên, SDT, địa chỉ; mã khi sửa.
- **Luồng chính:** kiểm tra tên không rỗng; gọi DAO thêm hoặc sửa; thêm nhận mã mới; procedure commit; tải lại danh sách.
- **Thay thế/lỗi:** tên trống bị service chặn; SDT thiếu/trùng bị DB chặn; sửa mã không tồn tại báo lỗi; service có ánh xạ một số mã SQL sang thông báo thân thiện.
- **Hậu điều kiện:** có NCC mới hoặc dữ liệu NCC đã cập nhật.
- **Quy tắc:** SDT NOT NULL UNIQUE; khi sửa SQL dùng NVL nên NULL giữ giá trị cũ; thủ tục sửa không lọc trạng thái xóa mềm. Lỗi UNIQUE có thể bị procedure bọc bằng mã khác với ánh xạ service, chưa kiểm chứng thông báo thực tế.
- **Nghiệm thu:** thêm/sửa hợp lệ; trùng SDT; bỏ tên; thử cập nhật địa chỉ NULL; kiểm tra thông báo khi mã không tồn tại và NCC đã xóa mềm.
- **Nguồn:** `S/NhaCungCapService.java`, `C/NhaCungCapDialogController.java`, `P/proc_supplier_cud.sql`, `database/01_tables/03_stock_recipe.sql`.

## UC-KHO-09 — Xóa/ngừng giao dịch NCC

- **Tác nhân:** người có quyền xóa NCC.
- **Tiền điều kiện:** NCC tồn tại; có mã nhân viên xóa.
- **Dữ liệu:** MANCC, MANX.
- **Luồng chính:** đếm phiếu nhập; có ít nhất một phiếu thì xóa mềm và ghi người xóa; chưa có thì DELETE; commit.
- **Thay thế/lỗi:** không có bản ghi bị tác động báo NCC không tồn tại; SQL khác rollback.
- **Hậu điều kiện:** NCC không còn hoạt động hoặc bị xóa hẳn; phiếu nhập cũ vẫn có quan hệ ở nhánh mềm.
- **Quy tắc:** lịch sử nhập quyết định nhánh; không khẳng định DB cấm mọi tham chiếu mới tới NCC đã xóa mềm.
- **Nghiệm thu:** NCC mới xóa vật lý; NCC đã nhập xóa mềm; truy xuất phiếu cũ còn tên NCC; mã sai báo lỗi.
- **Nguồn:** `P/proc_supplier_cud.sql#PROC_XOA_NHACUNGCAP`, `S/NhaCungCapService.java`.

## UC-KHO-10 — Quản lý danh mục sản phẩm

- **Tác nhân:** người có quyền quản lý danh mục.
- **Tiền điều kiện:** sửa/xóa chọn danh mục; xóa phải không còn SP hoạt động theo kiểm tra service.
- **Dữ liệu:** tên danh mục, MADM khi sửa/xóa, nhân viên xóa, từ khóa.
- **Luồng chính:** tải/tìm danh mục hoạt động; thêm/sửa kiểm tra tên và trùng không phân biệt hoa thường; gọi DAO; xóa đếm SP rồi gọi procedure ghi xóa mềm.
- **Thay thế/lỗi:** tên trống/trùng bị chặn; tìm không có kết quả báo lỗi; danh mục còn SP không cho xóa; DAO false hoặc mã không tồn tại báo lỗi.
- **Hậu điều kiện:** danh mục được thêm/sửa hoặc ghi THOIDIEMXOA/MANX.
- **Quy tắc:** tên trim; sửa bỏ qua chính danh mục khi so trùng; guard danh mục còn SP ở service, thủ tục xóa tự nó chỉ UPDATE xóa mềm.
- **Nghiệm thu:** thêm trùng khác hoa/thường; sửa giữ tên; xóa danh mục có SP bị chặn; xóa danh mục rỗng biến mất khỏi danh sách hoạt động.
- **Nguồn:** `S/DanhMucSPService.java`, `D/DanhMucSPDAO.java`, `P/proc_product_cud.sql`, `F/DanhMucSPView.fxml`.

## UC-KHO-11 — Xem, thêm và sửa sản phẩm

- **Tác nhân:** người có quyền quản lý sản phẩm.
- **Tiền điều kiện:** có danh mục; sửa cần mã SP tồn tại.
- **Dữ liệu:** tên, danh mục, ảnh, cho phép tùy chỉnh, thời gian bảo quản/chuẩn bị, giá vốn, giá bán.
- **Luồng chính:** tải danh sách quản lý (không loại SP chỉ vì hết tồn); nhập DTO; validate; nếu vốn <= 0 và đã có mã thì lấy BOM; nếu giá bán <= 0 tính từ vốn, nếu > 0 làm tròn; gọi DAO thêm/sửa; nhận mã hoặc kết quả thành công.
- **Thay thế/lỗi:** tên thiếu, danh mục <= 0, vốn âm, thời gian âm bị chặn; DAO false/mã mới <= 0 báo lỗi; FK/SQL rollback ở procedure.
- **Hậu điều kiện:** SP được tạo/cập nhật; tạo mới chưa có công thức có thể có vốn/giá 0.
- **Quy tắc:** Java tính giá bán 2 × vốn, làm tròn nghìn cả giá dưới 1.000; SQL giữ giá nhỏ hơn 1.000 trong một số nhánh. Trigger BOM có thể ghi đè giá sau đó. Không khẳng định mọi đường gọi cho cùng giá.
- **Nghiệm thu:** tạo SP chưa BOM; sửa vốn 0 lấy BOM; vốn âm và thời gian âm bị chặn; thử giá 400/1.400 qua UI và SQL để xác nhận khác biệt làm tròn.
- **Nguồn:** `S/SanPhamService.java`, `D/SanPhamDAO.java`, `P/proc_product_cud.sql#PROC_THEM_SANPHAM`, `#PROC_SUA_SANPHAM`, `F/ThemSanPhamDialog.fxml`, `F/SuaSanPhamDialog.fxml`.

## UC-KHO-12 — Xóa sản phẩm

- **Tác nhân:** người có quyền xóa SP.
- **Tiền điều kiện:** maSP > 0; nhân viên xóa hợp lệ.
- **Dữ liệu:** mã SP, mã người xóa.
- **Luồng chính:** kiểm tra mã; procedure đếm CTDONHANG; có lịch sử đơn thì xóa mềm, ghi người xóa và tăng phiên bản; chưa có thì xóa công thức rồi SP; ghi log SAN_PHAM; commit.
- **Thay thế/lỗi:** mã <= 0 chặn service; mã không tồn tại báo lỗi; quan hệ mẻ hoặc xuất TP khác có thể gây FK ở nhánh xóa cứng, cần kiểm chứng; rollback toàn bộ.
- **Hậu điều kiện:** SP không còn trong tập hoạt động hoặc bị xóa vật lý.
- **Quy tắc:** nhánh mềm dựa lịch sử chi tiết đơn, không bao phủ mặc nhiên mọi lịch sử kho.
- **Nghiệm thu:** SP đã có đơn chỉ xóa mềm; SP không quan hệ xóa cứng cùng BOM; SP có mẻ nhưng chưa có đơn kiểm tra kết quả FK và rollback BOM.
- **Nguồn:** `S/SanPhamService.java#xoaSanPham`, `P/proc_product_cud.sql#PROC_XOA_SANPHAM`.

## UC-KHO-13 — Xem, lưu và xóa công thức

- **Tác nhân:** người có quyền quản lý BOM.
- **Tiền điều kiện:** SP và NL tồn tại; chọn SP.
- **Dữ liệu:** maSP, maNL, định mức tiêu hao cho một SP.
- **Luồng chính:** tải SP/NL; chọn SP xem BOM và giá vốn; chọn NL và lượng; service kiểm tra mã/lượng dương; gọi upsert; xóa dòng qua thủ tục riêng; trigger tính lại vốn/giá SP.
- **Thay thế/lỗi:** chưa chọn SP/NL, lượng <= 0 bị chặn; FK/SQL trả lỗi; xóa dòng không hợp lệ bị service chặn.
- **Hậu điều kiện:** khóa ghép (MASP, MANL) có tối đa một dòng; giá trị được cập nhật hoặc dòng bị loại.
- **Quy tắc:** vốn BOM = SUM(định mức × vốn bình quân NL); giá trigger = 2 × vốn, làm tròn nghìn nếu >= 1.000. Xóa dòng cuối có nguy cơ không reset giá vì trigger chỉ cập nhật SP còn trong CONGTHUC.
- **Nghiệm thu:** thêm NL mới; lưu cùng NL cập nhật định mức; lượng 0 bị chặn; xóa một dòng cập nhật giá; xóa dòng cuối đối chiếu giá còn lại và ghi nhận sai lệch nếu có.
- **Nguồn:** `S/CongThucService.java`, `D/CongThucDAO.java`, `T/trg_recalc_product_cost.sql`, `database/03_functions/func_calccost.sql`, `F/CongThucView.fxml`.

## UC-KHO-14 — Dự kiến nguyên liệu và khả năng sản xuất

- **Tác nhân:** thợ bếp/người lập kế hoạch được cấp quyền.
- **Tiền điều kiện:** chọn SP; có thể chưa có BOM.
- **Dữ liệu:** maSP, số bánh dự kiến; BOM, tồn hiện tại và định mức tổng.
- **Luồng chính:** truy vấn BOM kèm tồn; nhân định mức theo số bánh; gọi FUNC_SOLUONGKHADUNG để lấy số bánh tối đa; hiển thị kế hoạch trước khi xuất.
- **Thay thế/lỗi:** mã SP không hợp lệ bị service chặn hoặc trả 0 tùy phương thức; không BOM/lỗi function trả 0.
- **Hậu điều kiện:** không giữ chỗ và không trừ tồn.
- **Quy tắc:** tối đa = MIN(FLOOR(tồn tổng/định mức dương)); không kiểm tra hạn từng lô. Con số xem trước có thể thay đổi bởi phiên khác trước lúc ghi.
- **Nghiệm thu:** hai NL đủ làm lần lượt 10 và 7 bánh trả 7; không BOM trả 0; giữ màn hình rồi phiên khác xuất, lần ghi phải kiểm tra tồn lại.
- **Nguồn:** `S/CongThucService.java`, `D/CongThucDAO.java`, `database/03_functions/func_availability.sql`, `database/03_functions/func_recipe.sql`, `F/SanXuatView.fxml`.

## UC-KHO-15 — Đọc tệp nhập kho JSON/CSV

- **Tác nhân:** người được quyền nhập kho.
- **Tiền điều kiện:** có tệp đọc được; có NCC để lập phiếu sau bước đọc.
- **Dữ liệu:** object/cột maNL, tenNL, xuatXu, maDVT, soLuong, donGia, ngaySanXuat, hanSuDung.
- **Luồng chính:** chọn tệp; đọc UTF-8 bỏ BOM; parse dòng/object; chuyển DTO; validate toàn danh sách; trả danh sách lỗi hoặc dữ liệu để lập phiếu.
- **Thay thế/lỗi:** CSV rỗng báo lỗi; JSON mảng không parse được báo lỗi; NL mới thiếu tên/lượng hoặc giá <= 0/HSD quá khứ sinh lỗi theo dòng; ngày sai thành NULL, số sai thành 0.
- **Hậu điều kiện:** dữ liệu đã đọc trong bộ nhớ, chưa mặc nhiên có phiếu DB.
- **Quy tắc:** JSON regex chỉ object phẳng; CSV split dấu phẩy không xử lý đầy đủ quoted field; maDVT không được giữ, build payload luôn maDVT=1; xuatXu truyền tạm trong maVachLo DTO. Không coi maVachLo lúc này là mã vạch thật.
- **Nghiệm thu:** đọc mẫu hợp lệ và mẫu lỗi; UTF-8 BOM; tên có dấu phẩy; ngày sai; maDVT khác 1 phải ghi nhận giới hạn thay vì khẳng định bảo toàn.
- **Nguồn:** `S/NhapKhoService.java`, `src/main/resources/samples/nhap_kho_mau_hopLe.json`, `nhap_kho_mau_hopLe.csv`, `nhap_kho_mau_coLoi.json` cùng thư mục.

## UC-KHO-16 — Lập phiếu nhập kho

- **Tác nhân:** người có quyền NHAP_KHO.
- **Tiền điều kiện:** NCC/NV hợp lệ; loại thu chi `Nhap hang` thuộc `Chi` đang hoạt động; lô đáp ứng ràng buộc.
- **Dữ liệu:** mã NV, NCC, ca; JSON danh sách lô; ngày ISO; OUT MAPN.
- **Luồng chính:** tạo phiếu gốc; với từng dòng, mã NL=0/NULL thì tìm tên trim/upper trong NL hoạt động hoặc tạo mới; lấy hệ số quy đổi; lưu lô lượng cơ sở; trigger tăng tồn/tính vốn/tổng phiếu; tạo phiếu chi theo lượng đầu vào × giá; ghi log KHO; commit.
- **Thay thế/lỗi:** thiếu loại chi, HSD gần hạn, mã tham chiếu sai, lượng/giá sai hoặc lỗi bất kỳ rollback; NULL HSD không bị điều kiện so ngày của trigger chặn.
- **Hậu điều kiện:** có phiếu, lô, tồn/vốn cập nhật và phiếu chi liên kết; lỗi không để chứng từ dở theo transaction procedure.
- **Quy tắc:** HSD phải hơn ngày nhập 10 ngày; cấm kéo dài HSD khi sửa. Lượng cơ sở = đầu vào × hệ số nhưng đơn giá không chia hệ số; tổng phiếu trigger dùng lượng cơ sở, phiếu chi dùng lượng đầu vào, nên có thể lệch khi hệ số != 1. Procedure không insert MAVACH_LO.
- **Nghiệm thu:** một phiếu nhiều NL; NL mới trùng tên hoạt động được tái dùng; HSD 10 ngày thất bại, 11 ngày thành công; lỗi dòng cuối rollback các dòng trước; hệ số 10 đối chiếu tồn, tổng phiếu và phiếu chi.
- **Nguồn:** `D/PhieuNhapKhoDAO.java#taoPhieuNhap`, `P/proc_stock_cud.sql#PROC_TAOPHIEUNHAPKHO`, `T/trg_prohibit_expired_scam.sql`, `T/trg_total_imports.sql`, `T/trg_avgcost_tolstock.sql`.

## UC-KHO-17 — Hủy phiếu nhập

- **Tác nhân:** người có quyền hủy phiếu nhập.
- **Tiền điều kiện:** MAPN tồn tại; chưa có lô nào xuất một phần.
- **Dữ liệu:** mã phiếu nhập.
- **Luồng chính:** khóa phiếu FOR UPDATE; đếm lô có còn lại < lượng gốc; không có thì đánh dấu phiếu chi `Đã hủy` và bỏ MAPN; xóa lô, trigger hoàn tồn/vốn; xóa phiếu; commit.
- **Thay thế/lỗi:** phiếu không tồn tại hoặc có ít nhất một lô đã xuất bị chặn; lỗi khác rollback.
- **Hậu điều kiện:** phiếu/lô không còn; phiếu chi được giữ dưới trạng thái hủy; tồn giảm về trước nhập theo logic trigger.
- **Quy tắc:** phiếu chi không bị xóa vật lý; kiểm tra “đã xuất” dựa so sánh lượng còn lại và lượng nhập.
- **Nghiệm thu:** hủy phiếu chưa xuất hoàn đúng tồn; phiếu đã xuất 0,01 đơn vị bị chặn; đối chiếu phiếu chi còn bản ghi và MAPN NULL; kiểm tra hai phiên hủy cùng phiếu.
- **Nguồn:** `D/PhieuNhapKhoDAO.java#huyPhieuNhap`, `P/proc_huy_phieunhapkho.sql`.

## UC-KHO-18 — Xuất sản xuất một sản phẩm

- **Tác nhân:** thợ bếp/người được quyền sản xuất.
- **Tiền điều kiện:** SP có công thức; NV hợp lệ; đủ tồn tổng và tồn lô.
- **Dữ liệu:** maSP, số lượng sản xuất > 0, maNV.
- **Luồng chính:** service kiểm tra dữ liệu/BOM; procedure duyệt MANL tăng dần, khóa tồn FOR UPDATE; kiểm đủ lượng; tạo phiếu `Lam banh` và MESANXUAT; phân bổ từng NL trên lô còn hàng theo HSD rồi MALO; insert chi tiết xuất; trigger giảm tồn; tăng tồn SP; log và commit.
- **Thay thế/lỗi:** chưa BOM bị chặn service; thiếu tồn báo NL thiếu; tồn tổng đủ nhưng lô thiếu báo tồn ảo; lỗi/khóa phát sinh rollback.
- **Hậu điều kiện:** có phiếu và mẻ; NL giảm đúng định mức × lượng bánh; SP tăng tương ứng. HSD mẻ = phần ngày sản xuất + thời gian bảo quản; lượng còn mẻ khởi tạo bằng lượng SX.
- **Quy tắc:** SQL là FEFO dù bình luận gọi FIFO; cursor không loại lô hết hạn; có SLEEP(5) mỗi NL trong procedure đơn. Dự báo trước đó không thay thế kiểm tra dưới khóa.
- **Nghiệm thu:** nhu cầu chia qua hai lô xuất đúng HSD trước; thiếu NL cuối rollback toàn bộ; hai phiên dùng cùng NL không làm âm tồn; lô hết hạn vẫn có khả năng được chọn theo mã hiện tại, cần ghi nhận và xác nhận yêu cầu sửa.
- **Nguồn:** `S/XuatKhoSanXuatService.java#yeuCauSanXuat`, `P/proc_stock_cud.sql#PROC_XUATKHOSANXUAT`, `T/trg_materials_export.sql`, `T/trg_set_expiry_batch.sql`.

## UC-KHO-19 — Xuất sản xuất nhiều sản phẩm

- **Tác nhân:** người có quyền xuất mẻ nhiều loại.
- **Tiền điều kiện:** các SP/NV/định mức đáp ứng procedure và ràng buộc DB.
- **Dữ liệu:** JSON `[{"maSP":1,"soLuong":5}]`, maNV.
- **Luồng chính:** service chặn JSON trống và NV không hợp lệ; gọi PROC_XUATKHOMULTISANXUAT; tổng hợp nhu cầu nguyên liệu cho danh sách; khóa theo MANL; kiểm tồn; tạo phiếu chung, các mẻ và chi tiết lô; cập nhật tồn; commit.
- **Thay thế/lỗi:** NULL/blank/[] bị chặn; thiếu tồn/lô hoặc SQL lỗi rollback; service không tự validate đầy đủ từng object JSON.
- **Hậu điều kiện:** nhiều mẻ có thể chung MAPX; nguyên liệu trừ cho toàn đợt.
- **Quy tắc:** nhu cầu NL dùng chung phải cộng dồn; view truy xuất theo MAPX có thể trả toàn bộ NL của phiếu cho từng mẻ, chưa có phân bổ riêng chính xác theo SP trong view.
- **Nghiệm thu:** hai SP cùng dùng một NL phải kiểm tổng nhu cầu; đủ cho từng SP riêng nhưng thiếu tổng phải thất bại; kiểm truy xuất từng mẻ và ghi nhận mức độ chi tiết thực tế.
- **Nguồn:** `S/XuatKhoSanXuatService.java#yeuCauMultiSanXuat`, `D/PhieuXuatKhoDAO.java`, `P/proc_stock_cud.sql#PROC_XUATKHOMULTISANXUAT`, `database/06_views/vw_traceability.sql`.

## UC-KHO-20 — Xuất nguyên liệu hỏng

- **Tác nhân:** người có quyền xuất hỏng; controller điều hướng thủ kho trực tiếp vào nhánh này.
- **Tiền điều kiện:** có NL và tồn đủ lượng hủy; NV hợp lệ.
- **Dữ liệu:** maNL, số lượng hủy, maNV.
- **Luồng chính:** chọn NL/nhập lượng; gọi DAO/procedure; khóa NL; kiểm tồn; phân bổ lô theo HSD/MALO; lập phiếu lý do `Nguyen lieu hong`; insert chi tiết; trigger giảm tồn; commit.
- **Thay thế/lỗi:** NL không tồn tại, lượng vượt tồn, tổng lô không khớp hoặc ràng buộc lượng dương gây lỗi/rollback.
- **Hậu điều kiện:** tồn NL/lô giảm; có chứng từ xuất hỏng.
- **Quy tắc:** xuất theo lượng NL tổng và chọn lô bằng procedure; không mặc định UI cho chọn chính xác lô hỏng riêng biệt.
- **Nghiệm thu:** hủy một phần qua nhiều lô; hủy vượt tồn không tạo phiếu; kiểm chứng lô được chọn có đúng ý định loại bỏ lô hỏng cụ thể hay chỉ thứ tự FEFO.
- **Nguồn:** `C/XuatKhoViewFXMLController.java#moDialogNguyenLieuHong`, `D/PhieuXuatKhoDAO.java#xuatHuyNguyenLieu`, `P/proc_stock_cud.sql#PROC_XUATNGUYENLIEUHONG`.

## UC-KHO-21 — Xuất bánh hỏng hoặc sai sót sản xuất

- **Tác nhân:** người có quyền xuất hủy thành phẩm.
- **Tiền điều kiện:** SP tồn tại, đủ tồn; NV hợp lệ.
- **Dữ liệu:** maSP, lượng hủy, maNV; lý do hỏng bảo quản hoặc sai sót làm bánh.
- **Luồng chính:** chọn nhánh; nhập SP/lượng; gọi PROC_XUATHUYBANH hoặc PROC_XUATSAISOTBANH; kiểm tồn; tạo phiếu và CTPHIEUXUAT_TP với giá vốn; trigger trừ tồn SP; commit.
- **Thay thế/lỗi:** SP không có/không đủ tồn hoặc lượng không dương gây lỗi; rollback khi lỗi.
- **Hậu điều kiện:** tồn SP giảm; có phiếu với lý do `San pham hong` hoặc `Sai sot trong qua trinh lam banh`.
- **Quy tắc:** trigger chống tồn SP âm. Chưa xác minh đồng bộ lượng còn của từng MESANXUAT trong các nhánh hủy thông thường; không suy diễn từ việc tồn tổng đã giảm.
- **Nghiệm thu:** hủy đúng toàn tồn thành 0; hủy quá tồn không ghi; kiểm lý do chính xác theo constraint; đối chiếu tồn tổng với tổng lượng còn mẻ sau hủy.
- **Nguồn:** `C/XuatKhoViewFXMLController.java`, `D/PhieuXuatKhoDAO.java#xuatHuyBanh`, `#xuatSaiSotBanh`, `P/proc_stock_cud.sql`, `T/trg_remove_expired_cakes.sql`.

## UC-KHO-22 — Xem/in phiếu nhập và xuất; yêu cầu xóa phiếu xuất

- **Tác nhân:** người được quyền xem/in chứng từ, người thấy nút xóa.
- **Tiền điều kiện:** có phiếu được chọn để xem chi tiết/in; cấu hình Jasper hoạt động.
- **Dữ liệu:** MAPN/MAPX, header, dòng chi tiết, người lập/ngày/giá trị.
- **Luồng chính:** tải danh sách; chọn phiếu; DAO đọc chi tiết; nút in dựng báo cáo Jasper từ mẫu tương ứng.
- **Thay thế/lỗi:** không chọn phiếu thì không thực hiện; lỗi truy vấn/in phải được UI phản hồi theo controller. Với xóa phiếu xuất, onXoa chỉ báo “Hệ thống chưa cấu hình Procedure hủy phiếu xuất kho”, không gọi thủ tục ghi.
- **Hậu điều kiện:** xem/in không thay đổi tồn; yêu cầu xóa phiếu xuất hiện chưa hủy chứng từ.
- **Quy tắc:** không mô tả nút xóa hiện diện là đã triển khai hoàn xuất.
- **Nghiệm thu:** chi tiết và tổng in trùng phiếu; in phiếu NL và TP; chọn phiếu xuất bấm xóa chỉ nhận thông báo, DB và tồn giữ nguyên.
- **Nguồn:** `D/PhieuNhapKhoDAO.java`, `D/PhieuXuatKhoDAO.java`, `C/NhapKhoViewFXMLController.java`, `C/XuatKhoViewFXMLController.java#onXoa`, `src/main/resources/reports/kho/phieu_nhap_kho.jrxml`, `phieu_xuat_kho.jrxml` cùng thư mục.

## UC-KHO-23 — Xem tồn và kiểm kê

- **Tác nhân:** người có quyền kiểm kê/xem kho.
- **Tiền điều kiện:** điều kiện chung.
- **Dữ liệu:** danh sách NL và SP, tồn, đơn vị, mức an toàn; thao tác làm mới.
- **Luồng chính:** controller tải nền NL/SP; gán loại hàng, tên, đơn vị, tồn và trạng thái; cập nhật bảng; làm mới chạy lại tải.
- **Thay thế/lỗi:** danh sách trống hiển thị kho chưa có hàng; lỗi tải hiện thông báo lỗi; không suy ra tải đã hoàn tất chỉ từ nhãn “Đã làm mới”.
- **Hậu điều kiện:** chỉ đọc; không có bút toán điều chỉnh chênh lệch được chứng minh trong controller.
- **Quy tắc:** NL hết khi <=0, sắp hết khi <= mức an toàn; SP hết khi <=0, sắp hết khi <5; SP dùng đơn vị cái.
- **Nghiệm thu:** NL đúng bằng mức an toàn là sắp hết; SP tồn 4 sắp hết, 5 đủ; làm mới phản ánh nhập mới; không coi bảng này là nhập số đếm thực tế.
- **Nguồn:** `C/KiemKeKhoViewFXMLController.java`, `F/KiemKeKhoView.fxml`.

## UC-KHO-24 — Lập báo cáo kiểm kê phiếu nhập

- **Tác nhân:** người có quyền lập báo cáo kiểm kê.
- **Tiền điều kiện:** Jasper và procedure báo cáo hoạt động; người dùng chấp nhận dialog.
- **Dữ liệu:** số phiếu trước chạy, danh sách phiếu trả về, tổng tiền, người/ngày lập.
- **Luồng chính:** đếm nhanh phiếu hiện có; hỏi xác nhận; disable nút; background gọi PROC_LAPBAOCAOPHIEUNHAP; nhận số đếm/danh sách; tính tổng; dựng PDF và thông báo tình huống demo.
- **Thay thế/lỗi:** hủy dialog không gọi procedure; lỗi đếm hoặc báo cáo thông báo lỗi; procedure có khoảng chờ 20 giây nên chưa trả ngay.
- **Hậu điều kiện:** có báo cáo; không chủ đích điều chỉnh tồn.
- **Quy tắc:** mã chứa kịch bản minh họa phantom read và chuyển isolation bằng chỉnh procedure; phải đối chiếu SQL đang cài, không lấy bình luận BUG/FIX làm trạng thái DB đã xác nhận.
- **Nghiệm thu:** không có nhập đồng thời số dòng khớp; phiên khác nhập trong khoảng chờ rồi đối chiếu số đếm/dòng theo isolation thực tế; hủy dialog không xuất báo cáo.
- **Nguồn:** `C/KiemKeKhoViewFXMLController.java#onLapBaoCao`, `D/PhieuNhapKhoDAO.java#lapBaoCaoPhieuNhap`, `database/05_procedures/proc_lapbaocao_phieunhap.sql`, `src/main/resources/reports/kho/bao_cao_kiem_ke_nhap_kho.jrxml`.

## UC-KHO-25 — Tra cứu thẻ kho

- **Tác nhân:** người được quyền xem thẻ kho.
- **Tiền điều kiện:** chọn NL có mã >0.
- **Dữ liệu:** maNL, từ/đến ngày tùy chọn; biến động và bộ bốn tồn đầu/nhập/xuất/tồn cuối.
- **Luồng chính:** service gọi DAO lấy biến động theo kỳ; view hợp nhất nhập và xuất theo lô; lấy tổng hợp; hiển thị lịch sử và số kỳ.
- **Thay thế/lỗi:** mã <=0 trả rỗng/0; lỗi DAO bị service log stderr và chuyển thành rỗng/bốn số 0; vì vậy không luôn phân biệt được lỗi với không có dữ liệu.
- **Hậu điều kiện:** chỉ đọc.
- **Quy tắc:** view ghi tất cả xuất NL là XUAT_SX, kể cả phiếu hỏng dùng cùng bảng; đơn giá xuất là đơn giá lô; lượng còn là hiện tại, không phải ảnh chụp lịch sử.
- **Nghiệm thu:** tồn cuối = tồn đầu + nhập - xuất trên kỳ mẫu; thử biên ngày; xuất hỏng xuất hiện nhưng nhãn có thể vẫn Xuất sản xuất; ngắt kết nối kiểm tra biểu hiện trả rỗng.
- **Nguồn:** `S/TheKhoService.java`, `D/TheKhoDAO.java`, `database/06_views/vw_stock_material.sql`, `F/TheKhoView.fxml`.

## UC-KHO-26 — Truy xuất nguồn gốc mẻ

- **Tác nhân:** người có quyền truy xuất; khả năng mở tab cần kiểm tra UC-01.
- **Tiền điều kiện:** có MESANXUAT gắn MAPX và các lô liên quan.
- **Dữ liệu:** từ khóa tên SP, từ/đến ngày, maMe; nguồn gốc NL/lô/phiếu nhập/NCC.
- **Luồng chính:** lọc danh sách mẻ; chọn mẻ; DAO đọc view theo maMe; hiển thị lượng dùng, NSX/HSD NL, giá nhập, NCC và liên hệ.
- **Thay thế/lỗi:** không có mẻ/kết quả trả rỗng; service bắt mọi lỗi truy vấn, log stderr rồi trả rỗng.
- **Hậu điều kiện:** chỉ đọc; truy xuất được chuỗi quan hệ còn lưu.
- **Quy tắc:** nối mẻ → phiếu xuất → chi tiết NL → lô → phiếu nhập → NCC. Với nhiều mẻ chung MAPX, view có thể lặp toàn bộ lượng NL chung cho mỗi mẻ; không mặc định lượng ấy là tiêu hao riêng của SP.
- **Nghiệm thu:** mẻ đơn truy về đúng NCC/lô đã xuất FEFO; lọc ngày/tên; mẻ nhiều SP so sánh chi tiết với tổng phiếu; kiểm tra lỗi DB khác với không có kết quả ở UX thực tế.
- **Nguồn:** `S/TraCuuNguonGocService.java`, `D/TraCuuNguonGocDAO.java`, `database/06_views/vw_traceability.sql`, `F/TraCuuNguonGocView.fxml`.

## Phần chưa đủ bằng chứng để coi là use case hoàn chỉnh

Chưa xác minh toàn bộ luồng quản lý kích cỡ/cốt/nhân/trang trí, điều chỉnh kiểm kê thực tế, đồng bộ hủy vào từng mẻ và tác vụ tự hủy hết hạn. SQL liên quan nằm ở `P/proc_product_cud.sql`, `database/05_procedures/proc_xuat_hethan_banh.sql`, `database/05_procedures/job_quet_banh_hethan.sql`; cần đọc sâu và chạy thử trước khi bổ sung cam kết chi tiết. Đặc tả nền và các bất nhất dữ liệu được ghi thêm trong `docs/reconstructed-specs/03-inventory.md`.
