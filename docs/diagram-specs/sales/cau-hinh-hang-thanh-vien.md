# Cấu hình hạng thành viên

> Đặc tả tái dựng (reconstructed), không phải tài liệu nguyên bản.
> Đối chiếu trực tiếp ảnh và mã nguồn bakery-public-release.

## Nguồn

- Activity: Cấu hình hạng thành viên.png.
- Thư mục ảnh: drive_diagrams/Activity Diagram.
- Sequence: chưa có ảnh riêng; tương tác đề xuất từ code.
- Thư mục sequence: drive_diagrams/Sequence Diagram.
- Presenter: HangThanhVienPresenter.java.
- Service: HangThanhVienService.
- DAO: HangThanhVienDAO.

## Thành phần

- Tác nhân: Quản lý.
- Activity giữ làn tác nhân, Hệ thống, CSDL.
- Sequence dùng HangThanhVienPresenter thay Controller trong ảnh gốc.
- FXMLController Java thực tế vẫn giữ vai trò giao diện.
- View chuyển sự kiện sang Presenter.
- Presenter điều phối Service; DAO thực hiện truy cập dữ liệu.
- Giữ nhánh, thông báo, vòng quay lại và điểm kết thúc.

## Luồng nghiệp vụ

1. Mở biểu mẫu cấu hình hạng.
2. Tải getAllTiers.
3. Chọn hạng cần điều chỉnh.
4. Mở hộp thoại sửa.
5. Nhập tên, điểm tối thiểu, phần trăm giảm.
6. Xác nhận cập nhật.
7. Gọi validateTierInput.
8. Tên bắt buộc tối đa 50 ký tự.
9. Điểm tối thiểu không âm.
10. Phần trăm giảm bắt buộc, từ 0 đến 100.
11. Sai dữ liệu: báo lỗi, quay lại nhập.
12. Kiểm tra mã tồn tại và tên không trùng hạng khác.
13. Gọi updateTier.
14. Code đồng bộ lại hạng khách hàng sau cấu hình.
15. Activity chỉ mô tả sửa; thêm/xóa/khôi phục ngoài luồng chính.

## Quy tắc dựng lại

- Lời gọi nét liền; phản hồi nét đứt, có activation.
- Điều kiện nhánh đặt trong guard; giữ opt/alt đúng phạm vi.
- Lỗi dịch vụ/DAO: hiện lỗi, không báo thành công.
- Chỉ vẽ commit/rollback khi code hoặc SQL bảo đảm.
- Những tương tác không có ảnh riêng phải ghi rõ là tái dựng.
