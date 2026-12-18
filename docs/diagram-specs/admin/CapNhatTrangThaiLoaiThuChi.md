# Cập nhật trạng thái loại thu chi

## Nhận diện

- Mã: `CapNhatTrangThaiLoaiThuChi`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Khóa và mở khóa danh mục.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [CapNhatTrangThaiLoaiThuChi](../../../../drive_diagrams/Sequence%20Diagram/CapNhatTrangThaiLoaiThuChi.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn loại thu chi.
2. Chọn khóa hoặc mở khóa.
3. Xác nhận thay đổi.
4. Lưu trạng thái mới.
5. Làm mới và có thể xem danh sách đã khóa.

## Nhánh thay thế và ngoại lệ

- Từ chối xác nhận giữ nguyên; lỗi cập nhật phải báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Service hethong dùng xoaLoai để xóa mềm và moKhoaLoai để mở khóa; danh sách cấu hình lấy cả loại khóa, combo lập phiếu chỉ lấy loại hoạt động.
- Nguồn 1: [SoQuyService.java](../../../src/main/java/com/bakery/services/hethong/SoQuyService.java).
- Nguồn 2: [QuanLyLoaiThuChiViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/QuanLyLoaiThuChiViewFXMLController.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
