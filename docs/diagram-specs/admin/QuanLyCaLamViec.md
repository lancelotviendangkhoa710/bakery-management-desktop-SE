# Quản lý ca làm việc

## Nhận diện

- Mã: `QuanLyCaLamViec`.
- Tác nhân trong sơ đồ: Thu ngân.
- Mục tiêu: Mở và đóng ca gắn với POS.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [QuanLyCaLamViec](../../../../drive_diagrams/Sequence%20Diagram/QuanLyCaLamViec.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Truy cập chức năng ca.
2. Xác định phiên và ca hiện tại.
3. Chọn mở ca khi chưa có ca.
4. Chọn đối soát và đóng ca khi đang làm.
5. Thực hiện luồng con tương ứng.

## Nhánh thay thế và ngoại lệ

- Hai nhánh opt là chức năng thay thế theo trạng thái ca.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Không có một CaLamViecPresenter duy nhất; code tách CaLamViecService và DoiSoatDongCaPresenter, việc kiểm tra ca sau đăng nhập nằm trong FXML controller.
- Nguồn 1: [CaLamViecService.java](../../../src/main/java/com/bakery/services/hethong/CaLamViecService.java).
- Nguồn 2: [DoiSoatDongCaPresenter.java](../../../src/main/java/com/bakery/presenters/hethong/DoiSoatDongCaPresenter.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
