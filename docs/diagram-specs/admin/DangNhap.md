# Đăng nhập

## Nhận diện

- Mã: `DangNhap`.
- Tác nhân trong sơ đồ: Nhân viên.
- Mục tiêu: Tạo phiên hợp lệ và điều hướng theo vai trò.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [DangNhap](../../../../drive_diagrams/Sequence%20Diagram/DangNhap.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở màn hình đăng nhập.
2. Nhập tên đăng nhập và mật khẩu.
3. Kiểm tra dữ liệu, tài khoản và trạng thái.
4. Thu hồi token cũ, tạo token và nạp quyền.
5. Thu ngân kiểm tra ca, vai trò khác vào trang làm việc.

## Nhánh thay thế và ngoại lệ

- Thiếu dữ liệu, sai mật khẩu, khóa tài khoản hoặc vai trò không hợp lệ phải báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Activity: [Đăng nhập](../../../../drive_diagrams/Activity%20Diagram/%C4%90%C4%83ng%20nh%E1%BA%ADp.png).
- Activity thể hiện phân nhánh thu ngân kiểm tra ca và các vai trò khác vào màn hình tương ứng.

- Sơ đồ ghi token 12 giờ; code dùng LocalDate.now().plusDays(1), không dùng hằng TOKEN_EXPIRY_HOURS. Code hợp nhất nhiều vai trò và bắt đổi mật khẩu seed.
- Nguồn 1: [DangNhapViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/DangNhapViewFXMLController.java).
- Nguồn 2: [XacThucService.java](../../../src/main/java/com/bakery/services/nhansu/XacThucService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
