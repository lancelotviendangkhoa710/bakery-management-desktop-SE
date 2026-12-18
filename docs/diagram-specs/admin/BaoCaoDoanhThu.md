# Báo cáo doanh thu

## Nhận diện

- Mã: `BaoCaoDoanhThu`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tổng hợp doanh thu theo kỳ.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [BaoCaoDoanhThu](../../../../drive_diagrams/Sequence%20Diagram/BaoCaoDoanhThu.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn báo cáo doanh thu.
2. Chọn khoảng thời gian.
3. Tổng hợp hóa đơn theo điều kiện.
4. Tính tổng doanh thu.
5. Hiển thị bảng chi tiết và biểu đồ.

## Nhánh thay thế và ngoại lệ

- Lỗi truy vấn báo lỗi; kỳ rỗng hiển thị giá trị 0 theo sơ đồ.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- UI chọn Ngày, Tuần, Tháng, Quý, Năm từ một ngày tham chiếu. ThongKeDAO.getDoanhThu còn cộng TIENDACOC từ DONDATHANG, vượt nguồn HOADON duy nhất của sơ đồ.
- Nguồn 1: [ThongKeDAO.java](../../../src/main/java/com/bakery/model/dao/baocao/ThongKeDAO.java).
- Nguồn 2: [BaoCaoViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/baocao/BaoCaoViewFXMLController.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
