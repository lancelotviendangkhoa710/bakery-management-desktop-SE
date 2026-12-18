# Tra cứu danh sách đơn

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Tra cứu danh sách đơn.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: chưa có ảnh riêng; tương tác đề xuất từ code.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: DonHangPresenter.java.
- Service: DonHangService; TheoDoiDonService.
- DAO: DonHangDAO.

## Thành phần

- Tác nhân: Quản lý.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng DonHangPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Mở màn hình theo dõi đơn.
2. Activity mặc định đơn chưa hoàn thành trong ngày.
3. Nhập mã đơn hoặc tên khách.
4. Chọn ngày nhận, khoảng giờ và trạng thái.
5. Có bộ lọc ALL/NOT_COMPLETED trong Presenter.
6. Nhấn tìm kiếm gọi timKiemDonTheoDoi.
7. Ghi nhớ bộ lọc lastSearch.
8. Kiểm tra mã đơn nếu nhập.
9. Mã sai: hiện lỗi, giữ kết quả trước.
10. Truy vấn theo toàn bộ điều kiện.
11. Kết hợp thông tin khách và trạng thái.
12. Có kết quả: làm mới danh sách.
13. Không khớp: hiển thị danh sách rỗng.
14. Có thể mở chi tiết bán sẵn và tùy chỉnh.
15. Sau hủy/cập nhật gọi lại bộ lọc gần nhất.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
