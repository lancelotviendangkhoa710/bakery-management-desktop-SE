# Sửa loại thu chi

## Nhận diện

- Mã: `SuaLoaiThuChi`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Thay đổi tên và phân loại danh mục.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [SuaLoaiThuChi](../../../../drive_diagrams/Sequence%20Diagram/SuaLoaiThuChi.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn loại và nhấn Sửa.
2. Mở form với thông tin hiện tại.
3. Nhập thay đổi.
4. Kiểm tra tên rồi lưu.
5. Đóng form và cập nhật danh sách.

## Nhánh thay thế và ngoại lệ

- Hủy giữ dữ liệu cũ; tên trống hoặc lỗi DB báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Controller quản lý truyền DTO existing vào khoiTao của dialog dùng chung; khác chuỗi đọc lại dữ liệu loại theo ID mà sequence mô tả.
- Nguồn 1: [QuanLyLoaiThuChiViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/QuanLyLoaiThuChiViewFXMLController.java).
- Nguồn 2: [ThemSuaLoaiThuChiDialogController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/ThemSuaLoaiThuChiDialogController.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
