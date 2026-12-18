# Quản lý tài khoản

## Nhận diện

- Mã: `QuanLyTaiKhoan`.
- Tác nhân trong sơ đồ: Nhân viên.
- Mục tiêu: Truy cập đăng nhập, đăng xuất và đổi mật khẩu.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [QuanLyTaiKhoan](../../../../drive_diagrams/Sequence%20Diagram/QuanLyTaiKhoan.jpg).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Hiển thị trang đăng nhập.
2. Chọn đăng nhập và cung cấp thông tin.
3. Sau xác thực mở trang làm việc.
4. Chọn đổi mật khẩu hoặc đăng xuất.
5. Chuyển tới luồng con tương ứng.

## Nhánh thay thế và ngoại lệ

- Các nhánh opt là thao tác độc lập, không phải ba bước bắt buộc liên tiếp.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Không có Presenter_XacThuc tương ứng; DangNhapViewFXMLController gọi XacThucService trực tiếp.
- Nguồn 1: [DangNhapViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/DangNhapViewFXMLController.java).
- Nguồn 2: [XacThucService.java](../../../src/main/java/com/bakery/services/nhansu/XacThucService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
