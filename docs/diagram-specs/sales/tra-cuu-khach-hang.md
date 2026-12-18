# Tra cứu khách hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Tra cứu khách hàng.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: chưa có ảnh riêng; tương tác đề xuất từ code.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: KhachHangPresenter.java.
- Service: KhachHangService.
- DAO: KhachHangDAO.

## Thành phần

- Tác nhân: Thu ngân.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng KhachHangPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Mở trang quản lý khách.
2. Hiển thị danh sách khách hoạt động ban đầu.
3. Nhập từ khóa.
4. Presenter timKiem ghi nhận từ khóa.
5. Gọi searchCustomers(keyword).
6. Null hoặc trống: getActiveCustomers.
7. Có từ khóa: DAO.searchActiveCustomers.
8. Chỉ trả dữ liệu khớp truy vấn.
9. Có kết quả: hiển thị danh sách tìm kiếm.
10. Không khớp: danh sách rỗng theo code.
11. Khác ảnh: activity ghi toàn bộ khi không tìm thấy.
12. Chuyển nhánh toàn bộ sang guard từ khóa trống khi dựng theo code.
13. Presenter có lọc ngày, hạng và phân trang.
14. Thùng rác là chế độ riêng.
15. Tra cứu không sửa hồ sơ khách.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
