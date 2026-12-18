# Báo cáo lợi nhuận

## Nhận diện

- Mã: `BaoCaoLoiNhuan`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tổng hợp doanh thu, chi phí và lợi nhuận.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [BaoCaoLoiNhuan](../../../../drive_diagrams/Sequence%20Diagram/BaoCaoLoiNhuan.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn báo cáo lợi nhuận.
2. Chọn kỳ và tạo báo cáo.
3. Tổng hợp doanh thu hóa đơn hoàn tất theo sơ đồ.
4. Lấy chi phí và tính lợi nhuận, tỷ suất.
5. Hiển thị báo cáo chi tiết.

## Nhánh thay thế và ngoại lệ

- Lỗi kết nối hoặc tính toán báo lỗi; không doanh thu hiển thị báo cáo rỗng.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Activity: [Báo cáo lợi nhuận](../../../../drive_diagrams/Activity%20Diagram/B%C3%A1o%20c%C3%A1o%20l%E1%BB%A3i%20nhu%E1%BA%ADn.png).
- Activity dùng giá vốn CTDONHANG và thêm chi phí PHIEUTHUCHI; sequence dùng PHIEUNHAPKHO. Hai sơ đồ hiện không thống nhất công thức.

- Sơ đồ lấy chi phí từ PHIEUNHAPKHO; code getGiaVon lấy SOLUONG × DONGIAVON snapshot trên CTDONHANG liên kết HOADON. Đây là khác biệt công thức trọng yếu.
- Nguồn 1: [ThongKeService.java](../../../src/main/java/com/bakery/services/baocao/ThongKeService.java).
- Nguồn 2: [ThongKeDAO.java](../../../src/main/java/com/bakery/model/dao/baocao/ThongKeDAO.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
