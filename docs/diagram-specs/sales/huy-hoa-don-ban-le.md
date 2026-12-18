# Hủy hóa đơn bán lẻ

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity riêng: chưa có; đối chiếu use case uc_quan_ly_ban_hang.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: chưa có ảnh riêng; tương tác đề xuất từ code.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: DonHangPresenter.java.
- Service: DonHangService; QuanLyDonHangService.
- DAO: DonHangDAO.

## Thành phần

- Tác nhân: Thu ngân / Quản lý.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng DonHangPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Tái dựng từ code và use case bán hàng; chưa có activity riêng.
2. Use case include tra cứu danh sách đơn.
3. Chọn hóa đơn rồi gọi huyHoaDonBanLe(maDonStr).
4. Parse mã đơn; sai thì báo lỗi tra cứu.
5. Cần dialogFactory đã khởi tạo.
6. Mở showCancelOrderDialog(maDon, 0).
7. Nhập lý do và xác nhận.
8. Không xác nhận: return.
9. Lấy nhân viên hiện tại.
10. Tác vụ DB chạy background thread.
11. Gọi orderService.huyHoaDonBanLe.
12. Service kiểm tra mã đơn và nhân viên dương.
13. Lý do bắt buộc không trống.
14. DAO gọi thủ tục hủy; thành công báo kho đã hoàn trả.
15. Tải lại danh sách theo lastSearch.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
