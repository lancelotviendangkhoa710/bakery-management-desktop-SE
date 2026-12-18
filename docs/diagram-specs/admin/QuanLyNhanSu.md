# Quản lý nhân sự

## Nhận diện

- Mã: `QuanLyNhanSu`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Quản trị hồ sơ, vai trò và trạng thái nhân viên.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [QuanLyNhanSu](../../../../drive_diagrams/Sequence%20Diagram/QuanLyNhanSu.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở màn hình nhân sự.
2. Tải hồ sơ và thông tin tài khoản.
3. Hiển thị vai trò của nhân viên.
4. Chọn thêm, sửa, trạng thái hoặc tra cứu.
5. Chuyển tới phân quyền hay nhật ký khi cần.

## Nhánh thay thế và ngoại lệ

- Danh sách rỗng và lỗi truy vấn cần có thông báo riêng.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- QuanLyNhanVienViewFXMLController gọi NhanVienService trực tiếp và tự lọc dữ liệu; chưa có NhanSuPresenter như tên đích của sơ đồ.
- Nguồn 1: [QuanLyNhanVienViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/QuanLyNhanVienViewFXMLController.java).
- Nguồn 2: [NhanVienService.java](../../../src/main/java/com/bakery/services/nhansu/NhanVienService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
