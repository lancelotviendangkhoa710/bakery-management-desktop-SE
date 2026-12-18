# Cập nhật trạng thái đơn

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Cập nhật trạng thái đơn.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: CapNhatTrangThaiDon.png.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: DonHangPresenter.java.
- Service: DonHangService; QuanLyDonHangService; ThanhToanService.
- DAO: DonHangDAO; HoaDonDAO.

## Thành phần

- Tác nhân: Thu ngân.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng DonHangPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Chọn đơn và trạng thái mới.
2. Nạp lại đơn qua loadOrderById.
3. Kiểm tra mã đơn, trạng thái, nhân viên.
4. Không cho trạng thái trùng, rỗng hoặc cập nhật đơn hoàn thành.
5. Nhánh thường gọi chuyenTrangThaiDon.
6. Hoàn thành còn thiếu tiền thì mở xác nhận thanh toán.
7. Hủy xác nhận thì dừng thao tác tương ứng.
8. Kiểm tra ca trước khi chốt hóa đơn.
9. Chưa mở ca thì báo lỗi.
10. Chuyển trạng thái qua DAO/SQL.
11. Chốt hóa đơn đặt hàng.
12. Ghi lịch sử và tác động dữ liệu theo code.
13. Thành công: thông báo, làm mới danh sách.
14. Giữ alt hoàn thành thiếu tiền và chuyển bình thường.
15. Sửa nhãn activity tạo đơn đặt trước/thu cọc thành chốt phần còn lại của đơn hiện có.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
