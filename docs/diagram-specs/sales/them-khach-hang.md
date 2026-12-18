# Thêm khách hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Thêm khách hàng.png.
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

1. Mở quản lý khách hàng.
2. Chọn thêm và mở biểu mẫu trống.
3. Nhập tên, điện thoại, địa chỉ.
4. Xác nhận tới themKhachHang.
5. Service validateCustomerInput.
6. Tên bắt buộc, tối đa 100 ký tự.
7. Điện thoại đúng 10 chữ số.
8. Địa chỉ tối đa 255 ký tự.
9. Sai định dạng: báo lỗi, quay lại nhập.
10. Kiểm tra số điện thoại tồn tại.
11. Trùng khách hoạt động: báo trùng.
12. Trùng trong thùng rác: yêu cầu khôi phục khách cũ.
13. Không trùng: createCustomer lưu bản ghi.
14. Trả mã khách mới.
15. Thành công: thông báo, làm mới danh sách.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
