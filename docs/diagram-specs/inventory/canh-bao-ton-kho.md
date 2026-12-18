# Cảnh báo tồn kho

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; không xác nhận tác vụ định kỳ đã hoạt động.

## Nhận diện
- Mã tài liệu: INV-canh-bao-ton-kho.
- Ảnh activity: drive_diagrams/Activity Diagram/Cảnh báo tồn kho.png.
- Ảnh sequence: drive_diagrams/Sequence Diagram/CanhBaoTonKho.png.
- Tác nhân trong ảnh: hệ thống và thủ kho/nhân viên.
- Mục tiêu: nhận biết nguyên liệu có tồn ở ngưỡng an toàn.
- Tiền điều kiện: có dữ liệu nguyên liệu và quyền mở màn hình kho.
- Đầu vào: tồn hiện tại và mức tồn an toàn của nguyên liệu.
- Đầu ra hiện có: trạng thái hàng trên bảng kiểm kê.

## Luồng thể hiện trong ảnh
1. Hệ thống định kỳ gọi kiểm tra tồn kho.
2. Lấy danh sách nguyên liệu và mức an toàn.
3. So sánh tồn với mức an toàn.
4. Nếu có nguyên liệu thiếu, cập nhật danh sách và hiện cảnh báo.
5. Người dùng có thể chọn Xem chi tiết hoặc bỏ qua.
6. Hiển thị thông tin nguyên liệu khi yêu cầu xem chi tiết.
7. Không có nguyên liệu thiếu thì kết thúc kiểm tra.

## Hành vi đối chiếu mã hiện tại
- KiemKeKhoViewFXMLController tải dữ liệu nguyên liệu và sản phẩm.
- Nguyên liệu tồn <= 0 có trạng thái Hết hàng.
- Nguyên liệu còn tồn nhưng <= mức an toàn có trạng thái Sắp hết.
- Nguyên liệu trên mức an toàn có trạng thái Đủ hàng.
- Làm mới tải lại dữ liệu, không ghi thay đổi tồn.
- Chưa tìm thấy bằng chứng scheduler và popup cảnh báo định kỳ riêng cho use case này.
- Không lấy sơ đồ làm bằng chứng tính năng định kỳ đã triển khai.

## Sequence dùng Presenter
- Đổi Controller_NguyenLieu thành Presenter_NguyenLieu trong bản vẽ tái dựng.
- Lớp NguyenLieuPresenter có thật nhưng chưa chứng minh có hàm kiểm tra định kỳ.
- Luồng trạng thái kiểm kê hiện được KiemKeKhoViewFXMLController điều phối.
- Nếu vẽ sequence bám code, ghi Presenter là vai trò thiết kế do controller này đảm nhiệm.
- Không tự thêm phương thức kiểm tra hay gửi thông báo vào danh sách API hiện có.

## Sai khác và lỗi
- Activity ghi dưới mức an toàn; sequence ghi dưới hoặc bằng.
- Mã hiện tại dùng <=, nên đúng bằng ngưỡng vẫn là Sắp hết nếu tồn > 0.
- Lỗi tải dữ liệu cần hiển thị lỗi, không coi kho trống là kết quả kiểm tra thành công.
- Cảnh báo trên màn hình không tự đặt mua hoặc tự tạo phiếu nhập.
- Hậu điều kiện: dữ liệu kho giữ nguyên.

## Nghiệm thu đề xuất và nguồn
- Kiểm tra tồn 0, dưới ngưỡng, bằng ngưỡng và trên ngưỡng.
- Làm mới sau một phiếu nhập/xuất phải phản ánh trạng thái mới khi tải xong.
- Nguồn: src/main/java/com/bakery/views/controllers/kho/KiemKeKhoViewFXMLController.java.
- Đối chiếu: src/main/java/com/bakery/presenters/kho/NguyenLieuPresenter.java.
