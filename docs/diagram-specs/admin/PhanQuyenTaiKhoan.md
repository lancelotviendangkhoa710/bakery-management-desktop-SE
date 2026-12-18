# Phân quyền tài khoản

## Nhận diện

- Mã: `PhanQuyenTaiKhoan`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Cấp và thu hồi quyền chức năng.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [PhanQuyenTaiKhoan](../../../../drive_diagrams/Sequence%20Diagram/PhanQuyenTaiKhoan.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở màn hình phân quyền.
2. Chọn đối tượng phân quyền.
3. Tải chức năng và quyền hiện tại.
4. Điều chỉnh các quyền và nhấn Lưu.
5. Lưu quyền, thông báo và làm mới.

## Nhánh thay thế và ngoại lệ

- Sơ đồ chặn tài khoản vô hiệu hóa và có nhánh lỗi lưu.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- PhanQuyenVaiTroViewFXMLController chọn VAI TRÒ, không chọn tài khoản; gọi DAO trực tiếp và lưu cờ quyền chi tiết từng chức năng. Khác đối tượng thao tác của sơ đồ.
- Nguồn 1: [PhanQuyenVaiTroViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/nhansu/PhanQuyenVaiTroViewFXMLController.java).
- Nguồn 2: [PhanQuyenDAO.java](../../../src/main/java/com/bakery/model/dao/nhansu/PhanQuyenDAO.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
