# Quản lý khách hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Căn cứ ảnh đã xem trực tiếp và mã nguồn bakery-public-release.

## Nguồn và phạm vi

- Use case: drive_diagrams/uc_quan_ly_khach_hang.png.
- Presenter đối chiếu: KhachHangPresenter.java.
- Dịch vụ đối chiếu: KhachHangService; HangThanhVienService.
- Đường dẫn Java gốc: src/main/java/com/bakery.
- Tác nhân vận hành theo phân quyền Thu ngân / Quản lý.

## Cấu trúc khi dựng lại

- Giữ nguyên tên chức năng tiếng Việt từ sơ đồ.
- Thay lifeline Controller trong sequence bằng KhachHangPresenter.
- FXMLController thật vẫn là View; không đổi tên lớp Java.
- Tương tác chi tiết mở rộng qua Service và DAO theo code.
- Activity giữ làn tác nhân, Hệ thống, CSDL khi có ảnh.

## Luồng và quan hệ

1. Đây là use case tổng hợp quản lý hồ sơ khách hàng.
2. Không có activity hoặc sequence riêng cho toàn bộ phân hệ trong bộ ảnh đã đối chiếu.
3. Giữ oval trung tâm Quản lý khách hàng và sáu chức năng liên quan.
4. Thêm khách hàng extend Quản lý khách hàng.
5. Sửa khách hàng extend Quản lý khách hàng.
6. Cập nhật trạng thái khách hàng extend Quản lý khách hàng.
7. Tra cứu khách hàng extend Quản lý khách hàng.
8. Xem lịch sử mua hàng extend Quản lý khách hàng.
9. Cấu hình hạng thành viên extend Quản lý khách hàng.
10. Sửa khách hàng include Tra cứu khách hàng.
11. Cập nhật trạng thái khách hàng include Tra cứu khách hàng.
12. Xem lịch sử mua hàng include Tra cứu khách hàng.
13. Không thêm include từ tạo khách hoặc cấu hình hạng tới tìm khách.
14. Mũi tên extend hướng về trung tâm; include hướng tới Tra cứu khách hàng.
15. View hiển thị danh sách hoạt động và thông tin tổng hợp.
16. Presenter taiDuLieu tải khách theo chế độ đang chọn.
17. Từ khóa không trống gọi searchCustomers; từ khóa trống tải toàn bộ khách hoạt động.
18. Presenter hỗ trợ lọc ngày, hạng và phân trang.
19. Thêm/sửa dùng kiểm tra tên, điện thoại và địa chỉ ở Service.
20. Xóa là xóa mềm, có người xóa và thời điểm xóa.
21. Thùng rác cho phép khôi phục khách.
22. Khách được chọn có thể mở lịch sử qua xemLichSuMuaHang.
23. Cấu hình hạng được thực hiện bởi HangThanhVienPresenter riêng.
24. Các luồng cụ thể và ngoại lệ được đặc tả trong tệp riêng cùng thư mục.

## Quy tắc đối chiếu

- Các nhánh chưa có trong code được ghi rõ, không coi là hành vi đã chạy.
- Giữ thông báo lỗi/thành công và nhánh rỗng đúng nguồn.
- Lời gọi nét liền, phản hồi nét đứt; guard ghi rõ điều kiện.
