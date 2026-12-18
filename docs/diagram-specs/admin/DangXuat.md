# Đăng xuất

## Nhận diện

- Mã: `DangXuat`.
- Tác nhân trong sơ đồ: Nhân viên.
- Mục tiêu: Kết thúc phiên làm việc.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [DangXuat](../../../../drive_diagrams/Sequence%20Diagram/DangXuat.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Nhấn Đăng xuất.
2. GUI gửi yêu cầu kết thúc phiên.
3. Thu hồi token hiện tại.
4. Xóa UserSession và SessionContext.
5. Hiển thị màn hình đăng nhập.

## Nhánh thay thế và ngoại lệ

- Lỗi thu hồi token cần được phân biệt với việc xóa phiên cục bộ.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- dangXuat bắt lỗi revoke token và chỉ ghi stderr rồi vẫn xóa phiên; sơ đồ chỉ vẽ nhánh thu hồi thành công.
- Nguồn 1: [XacThucService.java](../../../src/main/java/com/bakery/services/nhansu/XacThucService.java).
- Nguồn 2: [SessionContext.java](../../../src/main/java/com/bakery/utils/SessionContext.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
