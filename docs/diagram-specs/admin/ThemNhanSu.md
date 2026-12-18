# Thêm nhân sự

## Nhận diện

- Mã: `ThemNhanSu`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tạo hồ sơ, tài khoản và gán vai trò.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [ThemNhanSu](../../../../drive_diagrams/Sequence%20Diagram/ThemNhanSu.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn Thêm mới.
2. Mở form và tải vai trò hoạt động.
3. Nhập thông tin và chọn vai trò.
4. Kiểm tra, băm mật khẩu và lưu hồ sơ.
5. Gán vai trò, đóng form và tải lại danh sách.

## Nhánh thay thế và ngoại lệ

- Hủy form không lưu; dữ liệu sai, trùng tên đăng nhập hoặc lỗi DB phải báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- ThemNhanVienDialogController tự băm và gọi service. Mật khẩu bỏ trống được đặt seed "1" chưa băm; khác bước luôn mã hóa trong sơ đồ.
- Nguồn 1: [ThemNhanVienDialogController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/ThemNhanVienDialogController.java).
- Nguồn 2: [NhanVienDAO.java](../../../src/main/java/com/bakery/model/dao/nhansu/NhanVienDAO.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
