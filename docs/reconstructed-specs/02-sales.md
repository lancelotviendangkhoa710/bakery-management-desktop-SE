# Đặc tả tái dựng: bán hàng, khách hàng, sản phẩm và ưu đãi

Tài liệu được suy ra từ mã Java/SQL trong bản phát hành hiện tại; không phải yêu cầu gốc đã được chủ nghiệp vụ xác nhận. Các mô tả “hiện có” là hành vi quan sát qua mã tĩnh, chưa phải kết quả chạy tích hợp Oracle. Đường dẫn nguồn tính từ thư mục tài liệu này.

## 1. Phạm vi và đối tượng

- Nhân viên bán hàng thao tác giỏ hàng, tra khách theo số điện thoại, bán ngay hoặc lập đơn hẹn nhận.
- Thu ngân cần ca đang mở để thanh toán/chốt hóa đơn; mã nhân viên và ca được lấy từ `SessionContext`.
- Bộ phận bếp nhận các đơn có bánh tùy chỉnh chưa hoàn thành/hủy. Hoàn tất sản xuất dẫn đến chờ giao hoặc chờ khách lấy; hoàn thành giao dịch là bước riêng.
- Quản lý danh mục sản phẩm, khách hàng và hạng thành viên có các thao tác bảo trì dữ liệu. Phân quyền chính xác phải đối chiếu cấu hình điều hướng/quyền; sự tồn tại của phương thức service không chứng minh mọi nhân viên được gọi.

Nguồn: [DonHangService](../../src/main/java/com/bakery/services/banhang/DonHangService.java), [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java).

## 2. Dữ liệu nghiệp vụ

| Đối tượng | Nội dung có trong nguồn |
| --- | --- |
| Đơn đặt hàng | Mã đơn, ngày lập, ngày giờ nhận, khách có thể vắng, nhân viên lập, trạng thái, tổng tiền hàng, tiền cọc, hình thức nhận, địa chỉ giao |
| Dòng bán sẵn | Đơn, sản phẩm, số lượng, đơn giá và thông tin giá vốn theo triển khai DB |
| Dòng tùy chỉnh | Sản phẩm, số lượng, đơn giá, kích cỡ, cốt, nhân, trang trí, lời chúc, ghi chú thợ, thời gian chuẩn bị |
| Hóa đơn | Đơn liên kết, loại `BAN_LE`/`DAT_HANG`, phương thức thanh toán, tiền hàng/thuế/thực thu, nhân viên và ca |
| Khách hàng | Họ tên, số điện thoại, địa chỉ, ngày đăng ký, điểm tích lũy, hạng; dấu xóa mềm |
| Hạng | Tên hạng, ngưỡng điểm tối thiểu, phần trăm giảm giá, dấu xóa mềm |
| Sản phẩm | Danh mục, tên, giá vốn, giá bán, hình ảnh, cho phép tùy chỉnh, bảo quản, chuẩn bị, tồn, phiên bản, dấu xóa mềm |

Nguồn: [bảng đơn](../../database/01_tables/04_order.sql), [bảng sản phẩm](../../database/01_tables/02_product.sql), [bảng khách](../../database/01_tables/01_employee_customer.sql), [bảng tài chính](../../database/01_tables/05_finance.sql).

## 3. Bán ngay tại quầy

1. Tải sản phẩm chưa xóa; nhóm theo danh mục đang hoạt động. Truy vấn POS còn ghép tên nguyên liệu để hiển thị thành phần. Truy vấn không tự loại sản phẩm có tồn bằng không.
2. Nhân viên thêm sản phẩm vào giỏ, thay đổi số lượng; có thể tra khách bằng điện thoại. Khi chọn khách, phần trăm ưu đãi lấy từ hạng và chuyển từ đơn vị 0–100 sang tỷ lệ 0–1.
3. Trước hộp thoại thanh toán, kiểm tồn theo từng dòng bán sẵn; bỏ qua dòng tùy chỉnh. Thông báo thiếu gồm tên, số yêu cầu và tồn hiện tại. Đây là kiểm tra sớm, không thay thế kiểm tra tại DB.
4. Thanh toán yêu cầu ca đang mở. Gọi `tinhTienHoaDon`: tiền hàng `S = Σ(số lượng × đơn giá)`; tổng có thuế `T = S × 1,085`; giảm giá `D = T × tỷ lệ hạng`; phải trả `P = T − D`.
5. Từ chối nếu tiền khách đưa nhỏ hơn `P − 1` đồng. Sai số 1 đồng được cho phép trong service. Request được đặt trạng thái Hoàn thành, tiền cọc bằng 0, thời gian nhận được Presenter đặt bằng hiện tại cộng 30 giây.
6. Tạo đơn và hóa đơn bán lẻ; phương thức từ request, mặc định tiền mặt nếu thiếu. Gọi procedure chốt và cộng điểm. Chỉ phương thức tiền mặt tạo phiếu thu sổ quỹ cho số thực thu sau giảm.
7. Tải lại hóa đơn để in/hiển thị; có tính tiền thừa trên giao diện. Hỏng việc tải lại hoặc tạo hóa đơn được báo lỗi.

Nguồn: [Presenter bán hàng](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [service thanh toán](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java), [service sản phẩm](../../src/main/java/com/bakery/services/kho/SanPhamService.java), [DAO sản phẩm](../../src/main/java/com/bakery/model/dao/kho/SanPhamDAO.java).

## 4. Đặt bánh và tùy chỉnh

- Giỏ phải có ít nhất một dòng; mã nhân viên lập dương, cọc không âm, thời gian nhận bắt buộc. Service hiện đọc `items.stream()` trước kiểm tra `items == null`, nên request null-list có thể lỗi kỹ thuật thay vì thông báo nghiệp vụ.
- `hinhThucNhan = 1` là trực tiếp và bị xóa địa chỉ giao; `2` yêu cầu địa chỉ. Một số thông báo gọi `2` là “Đặt hàng”, trong khi procedure trạng thái hiểu là giao hàng: cần thống nhất thuật ngữ.
- Có bánh tùy chỉnh thì giờ nhận sớm nhất là 09:00 ngày hôm sau theo đồng hồ Java. Đây là mốc lịch, không phải bảo đảm đủ 24 giờ kể từ lúc đặt.
- Hộp thoại đặt hàng chặn thời gian quá khứ, yêu cầu cọc tối thiểu 50% số phải trả đang hiển thị; tiền mặt khách đưa phải đủ cọc.
- Các lựa chọn tùy chỉnh gồm kích cỡ, cốt, nhân, trang trí; lưu lời chúc và chỉ dẫn thợ. Giá tùy chỉnh bằng giá cơ sở cộng bốn phụ phí. Tùy chọn đã xóa không đóng góp phụ phí; hàm SQL trả 0 khi phát sinh lỗi.
- Có API kiểm tra năng lực sản xuất theo ngày và số bánh tùy chỉnh qua `CauHinhGioiHanService`; cần đối chiếu đường gọi UI khi nghiệm thu để bảo đảm mọi luồng đặt bánh đều kiểm tra.
- Trạng thái mặc định là Đã cọc khi cọc > 0, ngược lại Mới đặt/Chờ xử lý; nếu thiếu Đã cọc thì fallback về Mới đặt/Chờ xử lý. Bán ngay chủ động ghi đè thành Hoàn thành.
- Presenter tạo đối tượng hóa đơn/biên nhận cọc để hiển thị sau tạo đơn. Không nên diễn giải đối tượng DTO này thành bằng chứng đã lưu một hóa đơn cọc riêng.

Nguồn: [QuanLyDonHangService](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [dialog đặt hàng](../../src/main/java/com/bakery/views/controllers/banhang/TaoDonHangViewFXMLController.java), [hàm giá tùy chỉnh](../../database/03_functions/func_customprice.sql), [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java).

## 5. Theo dõi, giao nhận và hủy

Tra cứu theo mã đơn, tên khách, ngày nhận, khoảng giờ và trạng thái; mở tóm tắt, chi tiết bán sẵn, tùy chỉnh. Service trả danh sách rỗng khi lớp theo dõi trả null. Thay trạng thái yêu cầu mã đơn/trạng thái/nhân viên hợp lệ, tên trạng thái không rỗng; chặn trùng và chặn sửa đơn Hoàn thành.

Procedure khóa dòng đơn, ghi trạng thái, lịch sử và hoạt động nhân viên trong một giao dịch. Khi bếp truyền hình thức nhận kèm đích Hoàn thành, DB đổi thành Chờ giao (`2`) hoặc Chờ khách lấy (`1`). Service cấp trên lại quyết định chốt hóa đơn theo tên trạng thái được yêu cầu; cần kiểm tra caller có tách đúng thao tác bếp khỏi thao tác thu ngân.

Chốt đơn đặt hàng yêu cầu ca mở. Hiện tính `tổng có thuế = tổng tiền hàng × 1,085`, `còn thu = max(0, tổng có thuế − cọc)`; tạo hóa đơn DAT_HANG và cộng điểm trên tổng có thuế. Phương thức mặc định tiền mặt; không thấy áp lại giảm hạng trong nhánh này, khác bán ngay.

Hủy đơn thông thường chỉ cho Mới đặt/Đã cọc/Chờ xử lý, bắt buộc lý do và nhân viên hợp lệ; façade còn chặn riêng “Đang sản xuất”. Có yêu cầu hoàn cọc theo số nhập và ca. Hủy hóa đơn bán lẻ hoàn thành là thao tác riêng, hoàn kho; chú thích service cho biết hoàn tiền mặt do quản lý xử lý ngoài hệ thống.

Nguồn: [façade đơn](../../src/main/java/com/bakery/services/banhang/DonHangService.java), [vòng đời đơn](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [procedure trạng thái](../../database/05_procedures/proc_change_status.sql), [hủy hóa đơn](../../database/05_procedures/proc_cancel_invoice.sql).

## 6. Khách hàng và thành viên

- Tạo/sửa trim họ tên, điện thoại, địa chỉ. Tên bắt buộc, tối đa 100 ký tự; điện thoại đúng 10 chữ số; địa chỉ tối đa 255 ký tự.
- Tạo mới chặn số điện thoại đã hoạt động; nếu nằm trong thùng rác thì yêu cầu phục hồi bản ghi cũ. Có hàm tìm số điện thoại cả hoạt động lẫn đã xóa để hỗ trợ luồng này.
- Điểm khách mới mặc định 0 nếu null; hạng chọn theo điểm. Service không bắt buộc mọi caller phải truyền điểm bằng 0.
- Sửa yêu cầu khách tồn tại và không trùng điện thoại khách hoạt động khác. Xóa mềm cần mã khách và người xóa hợp lệ; có danh sách đã xóa và khôi phục.
- Hỗ trợ tìm từ khóa, đếm khách hoạt động, khách mới theo tháng và lịch sử đơn theo mã khách.
- Hạng: tên bắt buộc tối đa 50 ký tự, điểm tối thiểu không âm, giảm giá 0–100. Tạo mới chặn trùng tên cả hoạt động và thùng rác. Tạo/sửa/xóa/khôi phục hạng đều yêu cầu đồng bộ lại hạng tất cả khách.
- Procedure thanh toán cộng `floor(số tiền được truyền / 10.000)` điểm nếu có khách; khóa dòng khách để tránh mất cập nhật, chọn hạng còn hoạt động có ngưỡng cao nhất không vượt điểm mới. Khách vãng lai không cộng điểm.

Nguồn: [KhachHangService](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java), [HangThanhVienService](../../src/main/java/com/bakery/services/khachhang/HangThanhVienService.java), [thanh toán và thăng hạng](../../database/05_procedures/proc_payment_uprannk.sql).

## 7. Danh mục sản phẩm và chính sách giá

Quản lý xem sản phẩm chưa xóa không lọc tồn; thêm/sửa/xóa qua DAO. Kiểm tra tên, danh mục dương, giá vốn/thời gian bảo quản/thời gian chuẩn bị không âm. Giá vốn chưa có trên sản phẩm đã tồn tại được tính từ BOM. Nếu chưa có giá bán: lấy hai lần giá vốn, làm tròn nghìn gần nhất. Giá bán người dùng nhập cũng bị làm tròn nghìn. Java tính BOM để xem trước, chú thích cho biết DB trigger tiếp tục đồng bộ.

Không tìm thấy module chiến dịch khuyến mãi/voucher/coupon độc lập qua tìm kiếm tên nghiệp vụ trong `src` và `database`. Cơ chế ưu đãi xác nhận được là phần trăm giảm theo hạng. Không suy diễn có thời gian hiệu lực, mã giảm giá, ngân sách, điều kiện sản phẩm hay cộng dồn ưu đãi.

Nguồn: [SanPhamService](../../src/main/java/com/bakery/services/kho/SanPhamService.java), [schema sản phẩm](../../database/01_tables/02_product.sql), [hạng thành viên](../../src/main/java/com/bakery/services/khachhang/HangThanhVienService.java).

## 8. Rủi ro và điểm cần xác nhận trước sử dụng như yêu cầu chuẩn

1. Thuế 8,5% là hằng số trong mã, chưa có bằng chứng đây là chính sách thuế được xác nhận. Tài liệu chỉ ghi nhận giá trị triển khai.
2. Ưu đãi và điểm giữa bán ngay/đặt hàng khác nhau: bán ngay giảm trên tổng có thuế, cộng điểm theo sau giảm; đặt hàng chốt trên tổng có thuế trước giảm và trừ cọc. Cần thống nhất với chủ nghiệp vụ.
3. Service bán ngay thực hiện tạo đơn, tạo hóa đơn, chốt điểm, phiếu thu qua các lời gọi riêng; không có transaction bao trùm tại phương thức này. Lỗi giữa chừng có nguy cơ dữ liệu từng phần. Overload dùng Connection tồn tại nhưng không được dùng ở nhánh này.
4. DAO gọi `PROC_HUYDON_HOANCOC` với 5 tham số trong khi file procedure đang có 4; procedure còn cập nhật cột `TONKHO`, khác `SOLUONGTON` trong schema/DAO. Đây là bất nhất nguồn, không thể cam kết luồng hoàn cọc chạy thành công.
5. `PROC_TAODONHANG` có các đoạn phục vụ demo đồng thời, snapshot tồn, COMMIT giữa pha và tắt trigger kho. Không nên coi mô tả “SERIALIZABLE” là bằng chứng toàn luồng chống bán vượt tồn; cần kiểm thử đồng thời và kiểm tổng số lượng khi cùng sản phẩm xuất hiện nhiều dòng.
6. Quy tắc chuyển trạng thái hiện không thể hiện đồ thị chuyển hợp lệ đầy đủ tại service/procedure đã đọc; ngoài chặn hoàn thành/trùng, không nên khẳng định luôn phải đi qua mọi bước.

Nguồn bổ sung: [DAO đơn](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java), [hủy và hoàn cọc](../../database/05_procedures/proc_cancel_refund.sql), [tạo đơn](../../database/05_procedures/cud/proc_order_cud.sql).

## 9. Ca nghiệm thu đề xuất (chưa thực thi)

- Bán sẵn đủ/thiếu tồn; hai quầy mua đồng thời đơn vị cuối; giỏ có nhiều dòng cùng mã sản phẩm.
- Ca chưa mở bị chặn; tiền mặt tạo phiếu thu, chuyển khoản không tạo phiếu thu tiền mặt.
- Khách có hạng giảm giá: so tiền trên POS, hóa đơn, thực thu và số điểm; kiểm riêng đơn hẹn nhận có cọc.
- Custom nhận 08:59 và 09:00 ngày mai; hết năng lực ngày; tùy chọn đã xóa.
- Cọc dưới/đúng 50%; nhận tại quầy không lưu địa chỉ; giao hàng thiếu địa chỉ bị chặn.
- Bếp hoàn tất dẫn đúng trạng thái chờ; thu ngân xác nhận giao mới chốt; thao tác lặp không cộng điểm/lập hóa đơn lần hai.
- Hủy trước sản xuất, hủy khi đang sản xuất, hủy hóa đơn bán lẻ; xác minh kho và sổ quỹ.
- Điện thoại trùng bản ghi hoạt động/đã xóa, phục hồi khách, đổi ngưỡng hạng và đồng bộ khách.
