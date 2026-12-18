# Cập nhật trạng thái khách hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Cập nhật trạng thái khách hàng.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: CapNhatTrangThaiKhachHang.png.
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

1. Hiển thị danh sách hoặc thùng rác.
2. Chọn khách cần cập nhật.
3. Chọn Xóa hoặc Khôi phục.
4. View mở hộp thoại xác nhận.
5. Nhánh Hủy: đóng hộp thoại, kết thúc.
6. Nhánh OK: gửi tới Presenter.
7. Xóa gọi xoaKhachHang với mã khách và nhân viên.
8. Khôi phục gọi khoiPhucKhachHang.
9. Service kiểm tra định danh.
10. Xóa mềm gọi softDeleteCustomer.
11. Khôi phục gọi restoreCustomer.
12. DAO cập nhật hoặc xóa dấu thời điểm/người xóa.
13. Không xóa vật lý bản ghi.
14. Giữ alt xác nhận và alt lỗi/thành công lồng bên trong.
15. Thành công: thông báo và tải lại đúng chế độ.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
