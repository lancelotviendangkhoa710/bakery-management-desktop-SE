# Sửa khách hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Sửa khách hàng.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: chưa có ảnh riêng; tương tác đề xuất từ code.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: KhachHangPresenter.java.
- Service: KhachHangService.
- DAO: KhachHangDAO.

## Thành phần

- Tác nhân: Thu ngân / Quản lý.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng KhachHangPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Mở danh sách khách.
2. Chọn khách và sửa.
3. Biểu mẫu hiển thị dữ liệu hiện tại.
4. Nhập thay đổi và xác nhận.
5. Gọi capNhatKhachHang.
6. Nạp khách getCustomerById.
7. Kiểm tra mã hợp lệ, bản ghi tồn tại.
8. Tên không trống, tối đa 100 ký tự.
9. Điện thoại đúng 10 chữ số.
10. Địa chỉ tối đa 255 ký tự.
11. Sai định dạng: thông báo, nhập lại.
12. Kiểm tra trùng điện thoại với khách khác.
13. Giữ điện thoại của chính khách không phải trùng.
14. Gọi updateCustomer khi hợp lệ.
15. Thành công: thông báo và tải lại danh sách.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
