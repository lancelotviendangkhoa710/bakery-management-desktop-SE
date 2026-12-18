# Hủy đơn và hoàn cọc

> Đặc tả tái dựng (reconstructed), đối chiếu ảnh và mã nguồn.

## Nguồn

- Activity: `Hủy đơn hoàn cọc.png`.
- Sequence: `HuyDonVaHoanCoc.png`.
- Ảnh thuộc `drive_diagrams`.
- Code: `DonHangPresenter.huyDonHang`.
- Code: `QuanLyDonHangService.huyDonVaHoanCoc`, `DonHangDAO`.

## Thành phần

- Tác nhân activity: Quản lý / Thu ngân.
- Tác nhân sequence: Thu ngân.
- Activity gồm tác nhân, Hệ thống, CSDL.
- View theo dõi đơn và form hủy.
- Đổi Controller_BanHang thành DonHangPresenter trong sequence.
- Service/DAO xử lý yêu cầu và dữ liệu.
- Dữ liệu gồm đơn, sản phẩm, ca, phiếu chi và lịch sử đơn.

## Luồng chính

1. Tra cứu đơn và mở màn hình chi tiết.
2. Chọn hủy đơn.
3. Presenter nạp đơn cùng trạng thái hiện hành.
4. Trạng thái không cho hủy: báo lỗi rồi dừng.
5. Mở biểu mẫu lý do và tiền hoàn.
6. Người dùng nhập lý do, điều chỉnh số tiền hoàn.
7. Chọn hủy thao tác: đóng form, không hủy đơn.
8. Chọn tiếp tục: gửi xác nhận hủy.
9. Kiểm tra mã đơn, mã nhân viên và lý do bắt buộc.
10. Nếu hoàn tiền lớn hơn 0, kiểm tra ca cần dùng.
11. Chưa có ca hợp lệ: báo yêu cầu mở ca.
12. Gọi huyDonVaHoanCoc với đơn, lý do, nhân viên, trạng thái, tiền hoàn, ca.
13. Cập nhật trạng thái hủy và lý do theo DAO/SQL.
14. Hoàn tồn kho theo xử lý dữ liệu thực tế.
15. Có tiền hoàn: tạo khoản chi hoàn cọc.
16. Ghi lịch sử đơn theo DAO/SQL.
17. Thành công: đóng form và hiện thông báo.
18. Tải lại danh sách theo bộ lọc gần nhất.

## Nhánh và hiệu chỉnh

- Giữ opt đóng/hủy thao tác.
- Giữ opt hoàn tiền cọc lớn hơn 0.
- Giữ alt trạng thái không cho hủy và lỗi ca.
- Activity kiểm tra ca sau điều kiện có tiền hoàn.
- Sequence gốc kiểm tra ca sớm hơn; khi dựng chi tiết dùng điều kiện trong code.
- Lỗi dịch vụ phải hiển thị lỗi và không báo thành công.
- Chỉ vẽ rollback tại phạm vi transaction thực tế.
- Không tự suy diễn hoàn toàn bộ cọc khi người dùng được chỉnh tiền hoàn.
