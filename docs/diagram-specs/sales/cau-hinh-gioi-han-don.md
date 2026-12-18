# Cấu hình giới hạn nhận đơn

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Cấu hình giới hạn nhận đơn.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: xem đặc tả ../admin/CauHinhGioiHanNhanDon.md và ảnh sequence được dẫn tại đó.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: CauHinhGioiHanPresenter.java.
- Service: CauHinhGioiHanService.
- DAO: CauHinhGioiHanDAO.

## Thành phần

- Tác nhân: Quản lý.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng CauHinhGioiHanPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Mở màn hình giới hạn nhận đơn.
2. Tải danh sách cấu hình hiện tại.
3. Chọn ngày sản xuất và nhập số bánh giới hạn.
4. Nhấn lưu cấu hình.
5. View gọi Presenter.luuCauHinh(LocalDate, String, String); Presenter chuyển dữ liệu hợp lệ tới Service.luuCauHinh(LocalDate, int).
6. Ngày sản xuất bắt buộc.
7. Giới hạn là số nguyên dương.
8. Sai dữ liệu: báo lỗi, giữ giao diện.
9. Hợp lệ: DAO lưu cấu hình.
10. Lỗi ghi: báo lỗi.
11. Thành công: thông báo và tải lại danh sách.
12. Cấu hình được dùng bởi kiemTraNangLuc.
13. Vượt suất còn lại: báo kín đơn hoặc thiếu suất.
14. Khác ảnh: theo ngày chọn, không luôn hôm nay.
15. Khác ảnh: service không nhận mã sản phẩm cho giới hạn riêng.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
