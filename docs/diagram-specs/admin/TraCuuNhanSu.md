# Tra cứu nhân sự

## Nhận diện

- Mã: `TraCuuNhanSu`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tìm nhân viên theo từ khóa và trạng thái.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [TraCuuNhanSu](../../../../drive_diagrams/Sequence%20Diagram/TraCuuNhanSu.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở danh sách nhân viên.
2. Nhập từ khóa.
3. Chọn bộ lọc trạng thái.
4. Áp dụng đồng thời các điều kiện.
5. Hiển thị kết quả hoặc bảng rỗng.

## Nhánh thay thế và ngoại lệ

- Không có kết quả là trạng thái hợp lệ, không phải lỗi DB.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Sơ đồ truy vấn DB theo từng điều kiện; code dùng FilteredList trên masterData, tìm họ tên, điện thoại, tên đăng nhập ngay khi thay đổi ô nhập.
- Nguồn 1: [QuanLyNhanVienViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/QuanLyNhanVienViewFXMLController.java).
- Nguồn 2: [NhanVienService.java](../../../src/main/java/com/bakery/services/nhansu/NhanVienService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
