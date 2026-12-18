# Mở ca làm việc

## Nhận diện

- Mã: `MoCaLamViec`.
- Tác nhân trong sơ đồ: Thu ngân.
- Mục tiêu: Khởi tạo ca và tiền đầu ca.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [MoCaLamViec](../../../../drive_diagrams/Sequence%20Diagram/MoCaLamViec.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở màn hình mở ca.
2. Tải hoặc hiển thị máy POS mặc định.
3. Chọn POS và nhập tiền đầu ca.
4. Kiểm tra dữ liệu và tạo ca.
5. Ghi nhận đầu ca rồi chuyển trang làm việc.

## Nhánh thay thế và ngoại lệ

- Thiếu POS, số tiền âm hoặc ca trùng phải báo lỗi.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- CaLamViecService kiểm tra POS không trống và BigDecimal không âm rồi gọi DAO.moCa; không tự ghi hai thao tác DB riêng như hai thông điệp trong sơ đồ.
- Nguồn 1: [CaLamViecService.java](../../../src/main/java/com/bakery/services/hethong/CaLamViecService.java).
- Nguồn 2: [CaLamViecDAO.java](../../../src/main/java/com/bakery/model/dao/hethong/CaLamViecDAO.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
