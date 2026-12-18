# Cập nhật trạng thái nhân sự

## Nhận diện

- Mã: `CapNhatTrangThaiNhanSu`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Vô hiệu hóa hoặc khôi phục nhân viên.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [CapNhatTrangThaiNhanSu](../../../../drive_diagrams/Sequence%20Diagram/CapNhatTrangThaiNhanSu.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn nhân viên.
2. Chọn trạng thái cần đổi.
3. Hiển thị xác nhận.
4. Cập nhật trạng thái làm việc, tài khoản và nhật ký.
5. Tải lại danh sách và báo kết quả.

## Nhánh thay thế và ngoại lệ

- Từ chối xác nhận giữ nguyên dữ liệu; lỗi cập nhật phải báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Service có thoiViec và khoiPhucNhanVien, còn controller danh sách có luồng thoiViec; không suy ra cả hai chiều đều có nút UI từ sự tồn tại API.
- Nguồn 1: [NhanVienService.java](../../../src/main/java/com/bakery/services/nhansu/NhanVienService.java).
- Nguồn 2: [QuanLyNhanVienViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/QuanLyNhanVienViewFXMLController.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
