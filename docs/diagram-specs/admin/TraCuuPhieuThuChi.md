# Tra cứu phiếu thu chi

## Nhận diện

- Mã: `TraCuuPhieuThuChi`.
- Tác nhân trong sơ đồ: Quản lý.
- Mục tiêu: Tìm phiếu giao dịch thu chi trong sổ quỹ.
- Phạm vi: mô tả tài liệu thiết kế và đối chiếu mã nguồn hiện có.
- Nguồn: [Use case thu chi](../../../../drive_diagrams/uc_quan_ly_thu_chi.png); không có sequence riêng trong bộ ảnh.

## Điều kiện và dữ liệu

- Tiền điều kiện: người dùng truy cập đúng chức năng của vai trò.
- Với nghiệp vụ sau đăng nhập, cần phiên làm việc hợp lệ.
- Dữ liệu đầu vào và đối tượng thay đổi được mô tả trong luồng dưới.
- Không coi dữ liệu rỗng là bằng chứng truy vấn thất bại.

## Luồng chính theo sơ đồ

1. Mở danh sách phiếu trong sổ quỹ.
2. Tải giao dịch theo ca hoặc tất cả ca tùy chế độ.
3. Nhập từ khóa và chọn điều kiện lọc có trên màn hình.
4. Hiển thị danh sách phù hợp.
5. Chọn phiếu để thực hiện nghiệp vụ hủy khi cần.

## Nhánh thay thế và ngoại lệ

- Không có kết quả là trạng thái hợp lệ, không phải lỗi DB.
- Khi thao tác bị hủy trước khi lưu, không ghi thay đổi.
- Chỉ thông báo hoàn tất sau khi bước lưu hoặc đọc dữ liệu trả kết quả.

## Quy ước Presenter

- Đổi lifeline `Controller_*` của sequence thành `Presenter_*` tương ứng.
- Đây là tên lớp điều phối trong tài liệu, không phải khẳng định lớp đã tồn tại.
- GUI/Form thuộc View; Service xử lý nghiệp vụ; DAO truy cập dữ liệu.
- FXML controller trong code vẫn là bộ nối giao diện JavaFX.

## Đối chiếu triển khai

- Use case tổng quan có Tra cứu phiếu thu chi và các quan hệ include từ sửa loại, trạng thái loại, hủy phiếu; không có sequence/activity riêng để xác nhận thuật toán. Luồng trên tái dựng từ UI, không coi là nội dung ảnh chi tiết.
- Nguồn 1: [SoQuyViewFXMLController.java](../../../src/main/java/com/bakery/views/controllers/taichinh/SoQuyViewFXMLController.java).
- Nguồn 2: [SoQuyService.java](../../../src/main/java/com/bakery/services/hethong/SoQuyService.java).
- Đối chiếu bằng đọc mã nguồn; chưa chạy ứng dụng hoặc cơ sở dữ liệu.

## Tiêu chí rà soát

- Rà đủ nhánh thành công, hủy và lỗi nêu trong sequence.
- Kiểm tra dữ liệu hiển thị sau tải lại so với dữ liệu đã lưu.
- Giữ rõ khác biệt giữa hành vi sơ đồ và hành vi code đã ghi ở trên.
- Nếu sửa sơ đồ theo code, cập nhật cả nguồn dữ liệu và lớp điều phối.
