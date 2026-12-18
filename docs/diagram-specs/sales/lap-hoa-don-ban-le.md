# Lập hóa đơn bán lẻ

> Đặc tả tái dựng (reconstructed) từ ảnh và mã nguồn, không phải bản gốc.

## Nguồn

- Activity: `Lập hóa đơn bán lẻ.png`.
- Sequence: `LapHoaDonBanLe.png`.
- Các ảnh thuộc `drive_diagrams/Activity Diagram` và `Sequence Diagram`.
- Code: `presenters/banhang/DonHangPresenter.java`.
- Code: `services/banhang/ThanhToanService.java`, `DonHangService.java`.

## Thành phần

- Tác nhân: Thu ngân.
- Activity gồm Thu ngân, Hệ thống, CSDL.
- View gồm POS, form tạo đơn và thanh toán.
- Đổi Controller_BanHang trong sequence thành DonHangPresenter.
- Giữ lớp FXMLController thật ở vai trò View.
- Service điều phối nghiệp vụ, DAO truy cập dữ liệu.
- Dữ liệu: khách, hạng, đơn, hóa đơn, ca, sản phẩm, phiếu thu.

## Luồng chính

1. Hiển thị POS, sản phẩm và ca hiện tại.
2. Thu ngân chọn sản phẩm và số lượng.
3. Cập nhật giỏ và tổng tiền sau mỗi thay đổi.
4. Nhấn thanh toán, kiểm tra tồn giỏ hàng.
5. Thiếu tồn: hiển thị sản phẩm thiếu và quay lại giỏ.
6. Đủ tồn: mở hộp thoại tạo đơn.
7. Nhập điện thoại, gửi tra cứu khách.
8. Có khách: hiển thị tên, hạng và giảm giá.
9. Không có khách: dùng thông tin mặc định theo nhánh vãng lai.
10. Nhấn tiếp theo, chọn lấy ngay.
11. Chọn tiền mặt hoặc chuyển khoản.
12. Tiền mặt: nhập tiền đưa và hiển thị tiền thừa.
13. Chuyển khoản: hiển thị thông tin thanh toán theo View.
14. Thiếu tiền: báo lỗi trong hộp thoại và cho nhập lại.
15. Xác nhận; kiểm tra ca đang mở.
16. Gọi thanhToanTrucTiep(request, soTienKhachDua).
17. Tạo đơn, hóa đơn và xử lý tồn/điểm theo dịch vụ, DAO và SQL.
18. Trả HoaDonDTO, đóng form, hiển thị thành công và in hóa đơn.

## Nhánh và hiệu chỉnh

- Giữ opt tìm kiếm khách trong sequence.
- Giữ alt lấy ngay/đặt trước của ảnh sequence gốc.
- Đặt trước chuyển sang submitNewOrder và chứng từ cọc.
- Chưa mở ca: yêu cầu mở ca trước thanh toán.
- Lỗi nghiệp vụ/dữ liệu: hiển thị lỗi tương ứng.
- Khác activity: ThanhToanService ghi rõ lỗi ghi phiếu thu chỉ log cảnh báo.
- Không khẳng định rollback thanh toán đã thành công vì lỗi ghi sổ quỹ.
