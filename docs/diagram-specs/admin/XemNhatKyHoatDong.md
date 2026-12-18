# Xem nhật ký hoạt động

## Nhận diện

- Mã: `XemNhatKyHoatDong`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Theo dõi và lọc lịch sử thao tác.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [XemNhatKyHoatDong](../../../../drive_diagrams/Sequence%20Diagram/XemNhatKyHoatDong.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở Lịch sử hệ thống.
2. Tải danh sách ban đầu.
3. Chọn nhóm và nhập từ khóa.
4. Gửi bộ lọc và nhận kết quả.
5. Hiển thị danh sách hoặc bảng rỗng.

## Nhánh thay thế và ngoại lệ

- Sơ đồ có nhánh thiếu quyền hoặc hết phiên, cần giữ riêng với dữ liệu rỗng.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Đã có LichSuHeThongPresenter; code bổ sung từ ngày, đến ngày và chạy JavaFX Task. Lỗi Task hiển thị thông báo chung, không có nhánh xác thực riêng tại Presenter.
- Nguồn 1: [LichSuHeThongPresenter.java](../../../src/main/java/com/bakery/presenters/hethong/LichSuHeThongPresenter.java).
- Nguồn 2: [HoatDongNhanVienService.java](../../../src/main/java/com/bakery/services/hethong/HoatDongNhanVienService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
