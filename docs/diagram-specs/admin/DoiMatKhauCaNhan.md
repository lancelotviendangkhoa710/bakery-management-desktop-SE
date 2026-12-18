# Đổi mật khẩu cá nhân

## Nhận diện

- Mã: `DoiMatKhauCaNhan`.
- Tác nhân trong sơ đồ: Nhân viên.
- Mục tiêu: Đổi mật khẩu đang sử dụng.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [DoiMatKhauCaNhan](../../../../drive_diagrams/Sequence%20Diagram/DoiMatKhauCaNhan.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở biểu mẫu đổi mật khẩu.
2. Nhập mật khẩu cũ, mới và xác nhận.
3. Kiểm tra phiên, mật khẩu cũ và xác nhận.
4. Băm và lưu mật khẩu mới.
5. Báo thành công và kết thúc biểu mẫu.

## Nhánh thay thế và ngoại lệ

- Sai mật khẩu cũ, xác nhận sai hoặc lỗi DB giữ luồng tại thông báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- doiMatKhau mặc định đăng xuất sau khi lưu; nhánh bắt buộc lần đầu truyền false để giữ phiên. capNhatThongTinCaNhan là API khác, không yêu cầu mật khẩu cũ.
- Nguồn 1: [XacThucService.java](../../../src/main/java/com/bakery/services/nhansu/XacThucService.java).
- Nguồn 2: [DangNhapViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/DangNhapViewFXMLController.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
