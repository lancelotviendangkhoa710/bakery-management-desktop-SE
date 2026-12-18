# Lập đơn đặt bánh tùy chỉnh

> Đặc tả tái dựng (reconstructed) từ ảnh đã xem và mã nguồn.

## Nguồn

- Activity: `Lập hóa đơn tùy chỉnh.png`.
- Sequence: `LapDonDatBanhTuyChinh.png`.
- Thư mục ảnh: `drive_diagrams`.
- Code: `presenters/banhang/DonHangPresenter.java`.
- Code: `DonHangService`, `TuyChinhBanhService`, `QuanLyDonHangService`.

## Thành phần

- Tác nhân: Thu ngân.
- Activity gồm Thu ngân, Hệ thống, CSDL.
- View: POS, tạo đơn, thanh toán.
- Thay Controller_BanHang bằng DonHangPresenter trong sequence.
- Các FXMLController thật vẫn là View.
- Dữ liệu: sản phẩm, cấu hình bánh, khách, hạng, năng lực, đơn, tiền cọc.
- Mở rộng Service/DAO theo code khi cần chi tiết.

## Luồng chính

1. Tải sản phẩm và các tùy chọn kích cỡ, cốt, nhân, trang trí.
2. Chọn bánh tùy chỉnh và số lượng vào giỏ.
3. Tính giá bằng tinhGiaBanhTuyChinh.
4. Nhấn thanh toán để mở thông tin khách.
5. Tra cứu điện thoại trong opt tìm khách.
6. Tìm thấy: hiển thị khách, hạng và giảm giá.
7. Không thấy: hiển thị mặc định như nhánh gốc.
8. Nhấn tiếp theo để nhập thông tin đặt trước.
9. Chọn ngày nhận bánh.
10. Kiểm tra năng lực và hiển thị suất còn lại.
11. Nhập giờ, địa chỉ, tiền cọc và phương thức thanh toán.
12. Tiền mặt: nhập tiền khách đưa và tính tiền thừa.
13. Chuyển khoản: hiện thông tin thanh toán theo View.
14. Không đủ tiền: báo lỗi, giữ hộp thoại nhập lại.
15. Xác nhận và kiểm tra thông tin đặt trước.
16. Năng lực đầy hoặc dữ liệu sai: cảnh báo, giữ giao diện.
17. Kiểm tra ca khi ghi nhận khoản thu.
18. Gọi submitNewOrder với YeuCauTaoDonHangDTO.
19. Lưu đơn, chi tiết bánh và dữ liệu tiền cọc theo dịch vụ/DAO.
20. Trả mã đơn, tạo chứng từ cọc, đóng form và in phiếu.

## Hiệu chỉnh khi vẽ

- Giữ opt khách và alt hợp lệ/không hợp lệ của sequence.
- Dùng kiemTraNangLucSanXuat cho kiểm tra năng lực ở Presenter.
- Service yêu cầu ngày giờ nhận và địa chỉ cho đơn đặt hàng.
- Không vẽ lưu phiếu thu trực tiếp vào DONDATHANG như mũi tên gốc.
- Tách chứng từ, đơn và DAO theo vai trò thực tế.
- Không thêm transaction chưa được code hoặc SQL bảo đảm.
