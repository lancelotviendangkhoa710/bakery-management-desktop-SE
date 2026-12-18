# Quản lý bán hàng

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Căn cứ ảnh đã xem trực tiếp và mã nguồn bakery-public-release.

## Nguồn và phạm vi

- Use case: drive_diagrams/uc_quan_ly_ban_hang.png.
- Presenter đối chiếu: DonHangPresenter.java.
- Dịch vụ đối chiếu: DonHangService; QuanLyDonHangService; ThanhToanService.
- Đường dẫn Java gốc: src/main/java/com/bakery.
- Tác nhân vận hành theo phân quyền Thu ngân / Quản lý.

## Cấu trúc khi dựng lại

- Giữ nguyên tên chức năng tiếng Việt từ sơ đồ.
- Thay lifeline Controller trong sequence bằng DonHangPresenter.
- FXMLController thật vẫn là View; không đổi tên lớp Java.
- Tương tác chi tiết mở rộng qua Service và DAO theo code.
- Activity giữ làn tác nhân, Hệ thống, CSDL khi có ảnh.

## Luồng và quan hệ

1. Đây là đặc tả use case tổng hợp của phân hệ bán hàng.
2. Không có activity hoặc sequence riêng cho toàn bộ phân hệ trong bộ ảnh đã đối chiếu.
3. Giữ oval trung tâm Quản lý bán hàng và sáu oval chức năng liên quan.
4. Lập hóa đơn bán lẻ extend Quản lý bán hàng.
5. Hủy hóa đơn bán lẻ extend Quản lý bán hàng.
6. Lập đơn đặt bánh tùy chỉnh extend Quản lý bán hàng.
7. Cập nhật trạng thái đơn extend Quản lý bán hàng.
8. Tra cứu danh sách đơn extend Quản lý bán hàng.
9. Hủy đơn và hoàn cọc extend Quản lý bán hàng.
10. Hủy hóa đơn bán lẻ include Tra cứu danh sách đơn.
11. Cập nhật trạng thái đơn include Tra cứu danh sách đơn.
12. Hủy đơn và hoàn cọc include Tra cứu danh sách đơn.
13. Không tự thêm quan hệ include từ lập hóa đơn tới tra cứu đơn.
14. Mũi tên extend trỏ về use case trung tâm đúng ảnh.
15. Mũi tên include trỏ tới Tra cứu danh sách đơn đúng ảnh.
16. Người dùng mở POS để chọn sản phẩm, cấu hình bánh và giỏ hàng.
17. Presenter tải dữ liệu ban đầu qua taiDuLieuBanDau.
18. Thanh toán lấy ngay gọi thanhToanTrucTiep qua dịch vụ.
19. Đặt trước gọi submitNewOrder cùng yêu cầu tạo đơn.
20. Theo dõi đơn hỗ trợ bộ lọc và mở chi tiết.
21. Chuyển trạng thái có nhánh thu phần còn lại trước khi hoàn tất.
22. Hủy đơn đặt trước và hủy hóa đơn bán lẻ dùng hai thao tác riêng.
23. Thành công làm mới danh sách theo điều kiện gần nhất.
24. Chi tiết từng luồng nằm trong các tệp riêng cùng thư mục.

## Quy tắc đối chiếu

- Các nhánh chưa có trong code được ghi rõ, không coi là hành vi đã chạy.
- Giữ thông báo lỗi/thành công và nhánh rỗng đúng nguồn.
- Lời gọi nét liền, phản hồi nét đứt; guard ghi rõ điều kiện.
