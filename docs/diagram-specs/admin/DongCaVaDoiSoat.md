# Đóng ca và đối soát

## Nhận diện

- Mã: `DongCaVaDoiSoat`.
- Tác nhân trong sơ đồ: Thu ngân.
- Mục tiêu: So sánh tiền đếm thực tế và khóa sổ ca.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [DongCaVaDoiSoat](../../../../drive_diagrams/Sequence%20Diagram/DongCaVaDoiSoat.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở hộp thoại đối soát.
2. Tải dữ liệu ca và tính tiền lý tưởng.
3. Nhập tiền đếm rồi kiểm tra.
4. Nhập lý do khi có chênh lệch.
5. Khóa sổ, lưu đối soát và trở lại đăng nhập.

## Nhánh thay thế và ngoại lệ

- Theo sơ đồ mọi chênh lệch đều mở trường lý do; lỗi lưu không được báo thành công.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Activity: [Đóng ca đối soát](../../../../drive_diagrams/Activity%20Diagram/%C4%90%C3%B3ng%20ca%20%C4%91%E1%BB%91i%20so%C3%A1t.png).
- Activity chỉ yêu cầu lý do khi thiếu tiền, phù hợp code nhưng khác sequence ghi chung lệch tiền.

- DoiSoatService chỉ bắt lý do khi THIẾU tiền; thừa tiền lưu lý do null. Code lưu đối soát trước rồi đóng ca, ngược thứ tự hai bước DB trong sơ đồ.
- Nguồn 1: [DoiSoatService.java](../../../src/main/java/com/bakery/services/hethong/DoiSoatService.java).
- Nguồn 2: [DoiSoatDongCaPresenter.java](../../../src/main/java/com/bakery/presenters/hethong/DoiSoatDongCaPresenter.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
