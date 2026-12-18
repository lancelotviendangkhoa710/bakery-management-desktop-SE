# Thêm loại thu chi

## Nhận diện

- Mã: `ThemLoaiThuChi`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tạo danh mục Thu hoặc Chi.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [ThemLoaiThuChi](../../../../drive_diagrams/Sequence%20Diagram/ThemLoaiThuChi.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở form thêm loại.
2. Mặc định chọn Thu theo sơ đồ.
3. Nhập tên và phân loại.
4. Kiểm tra rồi lưu loại mới.
5. Đóng form và tải lại danh sách.

## Nhánh thay thế và ngoại lệ

- Hủy không lưu; tên trống hoặc phân loại sai báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Luồng UI dùng ThemSuaLoaiThuChiDialogController và service hethong, không có QuanLyThuChiPresenter điều phối theo sơ đồ.
- Nguồn 1: [ThemSuaLoaiThuChiDialogController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/ThemSuaLoaiThuChiDialogController.java).
- Nguồn 2: [SoQuyService.java](../../../src/main/java/com/bakery/services/hethong/SoQuyService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
