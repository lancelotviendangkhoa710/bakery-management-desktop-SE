# Xem lịch sử mua hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Căn cứ ảnh đã xem trực tiếp và mã nguồn bakery-public-release.

## Nguồn và phạm vi

- Use case: drive_diagrams/uc_quan_ly_khach_hang.png.
- Presenter đối chiếu: KhachHangPresenter.java.
- Dịch vụ đối chiếu: KhachHangService.
- Đường dẫn Java gốc: src/main/java/com/bakery.
- Tác nhân vận hành theo phân quyền Thu ngân / Quản lý.

## Cấu trúc khi dựng lại

- Giữ nguyên tên chức năng tiếng Việt từ sơ đồ.
- Thay lifeline Controller trong sequence bằng KhachHangPresenter.
- FXMLController thật vẫn là View; không đổi tên lớp Java.
- Tương tác chi tiết mở rộng qua Service và DAO theo code.
- Activity giữ làn tác nhân, Hệ thống, CSDL khi có ảnh.

## Luồng và quan hệ

1. Activity nguồn: drive_diagrams/Activity Diagram/Xem lịch sử mua hàng.png.
2. Sequence nguồn: drive_diagrams/Sequence Diagram/TraCuuLichSuMuaHang.png.
3. Tác nhân activity là Thu ngân / Quản lý; sequence ghi Nhân viên.
4. Chọn khách ở trang quản lý khách hàng rồi chọn xem lịch sử.
5. Use case include Tra cứu khách hàng và extend Quản lý khách hàng.
6. View chuyển xemLichSuMuaHang(kh) tới Presenter.
7. Chưa chọn khách: báo lỗi Chưa chọn khách hàng rồi kết thúc.
8. Presenter bật trạng thái bận và chạy Task ở luồng nền.
9. Gọi KhachHangService.layLichSuMuaHang(kh.getMaKH()).
10. Service kiểm tra mã khách dương rồi gọi KhachHangDAO.layLichSuDonHang.
11. DAO truy vấn VW_DanhSachDonHang theo MAKH bằng tham số.
12. Sắp xếp theo NGAYGIONHANBANH giảm dần.
13. Thành công: tắt trạng thái bận và gọi hienThiLichSuMuaHang.
14. Không có lịch sử: hiển thị danh sách rỗng và thông báo tương ứng.
15. Có lịch sử: hiển thị mã đơn, ngày, tổng tiền và trạng thái.
16. Dialog hiển thị tên/điện thoại khách, tổng đơn và tổng chi tiêu.
17. Lỗi Task: tắt trạng thái bận, hiển thị Không tải được lịch sử.
18. Giữ alt lỗi truy xuất / chưa mua / có lịch sử của sequence.
19. Ảnh có bước chọn chi tiết đơn với alt bán lẻ / bánh tùy chỉnh.
20. Dialog code đã đọc chưa có handler chọn chi tiết đơn: đánh dấu phần này là luồng ảnh chưa được hiện thực tại dialog.
21. Không mô tả các lời gọi chi tiết như hành vi đã có của KhachHangPresenter.
22. Activity lặp nhãn DONDATHANG cho các nguồn chi tiết; không xem đó là bốn bảng khác nhau.
23. Dialog hiện hỗ trợ xuất PDF; danh sách rỗng thì vô hiệu hóa xuất.
24. DAO điền ngày nhận nhưng cột ngày trong dialog dùng ngayLap: cần ghi rõ bất nhất này khi dựng theo code.

## Quy tắc đối chiếu

- Các nhánh chưa có trong code được ghi rõ, không coi là hành vi đã chạy.
- Giữ thông báo lỗi/thành công và nhánh rỗng đúng nguồn.
- Lời gọi nét liền, phản hồi nét đứt; guard ghi rõ điều kiện.
