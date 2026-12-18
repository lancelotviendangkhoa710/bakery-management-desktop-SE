# Lập phiếu xuất kho

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-lap-phieu-xuat-kho.
- Luồng nền: UC-KHO-18, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Lập phiếu xuất kho.png (từ workspace).
- Tác nhân: thợ bếp/người được quyền sản xuất.
- Tiền điều kiện: SP có công thức; NV hợp lệ; đủ tồn tổng và tồn lô.
- Dữ liệu liên quan: maSP, số lượng sản xuất > 0, maNV.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- service kiểm tra dữ liệu/BOM
- procedure duyệt MANL tăng dần, khóa tồn FOR UPDATE
- kiểm đủ lượng
- tạo phiếu `Lam banh` và MESANXUAT
- phân bổ từng NL trên lô còn hàng theo HSD rồi MALO
- insert chi tiết xuất
- trigger giảm tồn
- tăng tồn SP
- log và commit.

## Phạm vi và sai khác sơ đồ
- Chưa có XuatKhoPresenter; SQL xuất theo HSD rồi mã lô tức FEFO dù bình luận gọi FIFO. Nhánh nguyên liệu hỏng xem phiếu xuất hủy.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- chưa BOM bị chặn service; thiếu tồn báo NL thiếu; tồn tổng đủ nhưng lô thiếu báo tồn ảo; lỗi/khóa phát sinh rollback.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- có phiếu và mẻ; NL giảm đúng định mức × lượng bánh; SP tăng tương ứng. HSD mẻ = phần ngày sản xuất + thời gian bảo quản; lượng còn mẻ khởi tạo bằng lượng SX.
- SQL là FEFO dù bình luận gọi FIFO; cursor không loại lô hết hạn; có SLEEP(5) mỗi NL trong procedure đơn. Dự báo trước đó không thay thế kiểm tra dưới khóa.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: XuatKhoViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: XuatKhoSanXuatService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- nhu cầu chia qua hai lô xuất đúng HSD trước; thiếu NL cuối rollback toàn bộ; hai phiên dùng cùng NL không làm âm tồn; lô hết hạn vẫn có khả năng được chọn theo mã hiện tại, cần ghi nhận và xác nhận yêu cầu sửa.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/XuatKhoSanXuatService.java#yeuCauSanXuat`, `P/proc_stock_cud.sql#PROC_XUATKHOSANXUAT`, `T/trg_materials_export.sql`, `T/trg_set_expiry_batch.sql`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
