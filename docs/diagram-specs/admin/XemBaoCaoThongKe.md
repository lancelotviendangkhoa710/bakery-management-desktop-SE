# Xem báo cáo thống kê

## Nhận diện

- Mã: `XemBaoCaoThongKe`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Chọn và xem báo cáo doanh thu hoặc lợi nhuận.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [XemBaoCaoThongKe](../../../../drive_diagrams/Sequence%20Diagram/XemBaoCaoThongKe.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở màn hình thống kê.
2. Chọn chức năng báo cáo.
3. Chọn kỳ xem dữ liệu.
4. Thực hiện luồng doanh thu hoặc lợi nhuận.
5. Hiển thị số liệu tương ứng.

## Nhánh thay thế và ngoại lệ

- Các luồng con tự xử lý lỗi truy vấn và kỳ không có dữ liệu.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- BaoCaoViewFXMLController gọi ThongKeService trực tiếp; màn hình còn tích hợp sổ quỹ, giám sát ca và danh mục loại, rộng hơn hai nhánh trong sơ đồ.
- Nguồn 1: [BaoCaoViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/baocao/BaoCaoViewFXMLController.java).
- Nguồn 2: [ThongKeService.java](../../../src/main/java/com/bakery/services/baocao/ThongKeService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
