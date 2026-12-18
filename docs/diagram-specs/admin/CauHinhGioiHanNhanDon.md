# Cấu hình giới hạn nhận đơn

## Nhận diện

- Mã: `CauHinhGioiHanNhanDon`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Lưu năng lực nhận bánh tùy chỉnh theo ngày.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [CauHinhGioiHanNhanDon](../../../../drive_diagrams/Sequence%20Diagram/CauHinhGioiHanNhanDon.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở cấu hình giới hạn.
2. Tải cấu hình hiện tại.
3. Nhập số lượng mới và nhấn Lưu.
4. Kiểm tra số lượng rồi lưu NANGLUCSANXUAT.
5. Thông báo thành công và làm mới form.

## Nhánh thay thế và ngoại lệ

- Số lượng không hợp lệ báo lỗi; lỗi lưu không được cập nhật giao diện như đã thành công.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Activity: [Cấu hình giới hạn nhận đơn](../../../../drive_diagrams/Activity%20Diagram/C%E1%BA%A5u%20h%C3%ACnh%20gi%E1%BB%9Bi%20h%E1%BA%A1n%20nh%E1%BA%ADn%20%C4%91%C6%A1n.png).
- Activity vẽ cả giới hạn sản phẩm riêng và ghi NANGLUCSANPHAM; sequence ghi NANGLUCSANXUAT, code hiện chặn giới hạn bán lẻ theo sản phẩm.

- Đã có CauHinhGioiHanPresenter, chạy Task và bắt số nguyên dương. Chỉ hỗ trợ bánh tùy chỉnh; API lưu giới hạn sản phẩm bán lẻ trả lỗi, schema giới hạn chung theo ngày.
- Nguồn 1: [CauHinhGioiHanPresenter.java](../../../src/main/java/com/bakery/presenters/hethong/CauHinhGioiHanPresenter.java).
- Nguồn 2: [CauHinhGioiHanService.java](../../../src/main/java/com/bakery/services/hethong/CauHinhGioiHanService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
