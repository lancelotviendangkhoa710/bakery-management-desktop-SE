# Hủy phiếu thu chi

## Nhận diện

- Mã: `HuyPhieuThuChi`.
- Tác nhân trong sơ đồ: Người dùng.
- Mục tiêu: Loại bỏ tác động quỹ của phiếu sai.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Sequence: [HuyPhieuThuChi](../../../../drive_diagrams/Sequence%20Diagram/HuyPhieuThuChi.png).

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Chọn phiếu đang hiệu lực.
2. Hiển thị cảnh báo xác nhận.
3. Nhập lý do hủy theo sơ đồ.
4. Kiểm tra lý do rồi lưu trạng thái hủy.
5. Làm mới danh sách và tổng quỹ.

## Nhánh thay thế và ngoại lệ

- Hủy xác nhận giữ phiếu; lý do trống phải báo lỗi theo sơ đồ.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Activity: [Hủy phiếu thu chi](../../../../drive_diagrams/Activity%20Diagram/H%E1%BB%A7y%20phi%E1%BA%BFu%20thu%20chi.png).
- Activity cũng yêu cầu nhập lý do, xác nhận khác biệt UI gửi lý do cố định.

- UI SoQuyViewFXMLController truyền hằng "Hủy thủ công" sau hộp thoại OK; không có bước yêu cầu người dùng nhập lý do như sequence.
- Nguồn 1: [SoQuyViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/SoQuyViewFXMLController.java).
- Nguồn 2: [SoQuyService.java](../../../src/main/java/com/bakery/services/hethong/SoQuyService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
