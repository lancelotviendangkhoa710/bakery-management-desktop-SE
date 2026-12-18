# Thêm nhà cung cấp

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-them-nha-cung-cap.
- Luồng nền: UC-KHO-08, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/uc_quan_ly_nha_cung_cap.png (từ workspace).
- Tác nhân: người có quyền quản lý NCC.
- Tiền điều kiện: sửa cần mã tồn tại; thêm không cần chọn bản ghi.
- Dữ liệu liên quan: tên, SDT, địa chỉ; mã khi sửa.

## Luồng chính
- Mở biểu mẫu thêm NCC.
- Nhập tên điện thoại địa chỉ.
- Kiểm tra tên bắt buộc.
- DAO thêm NCC và nhận mã mới.
- Thông báo và tải lại danh sách.

## Phạm vi và sai khác sơ đồ
- Chỉ lấy nhánh thêm trong luồng dùng chung: không yêu cầu mã cũ, DAO trả mã mới. Điện thoại NOT NULL UNIQUE do DB ràng buộc.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- tên trống bị service chặn; SDT thiếu/trùng bị DB chặn; sửa mã không tồn tại báo lỗi; service có ánh xạ một số mã SQL sang thông báo thân thiện.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- có NCC mới hoặc dữ liệu NCC đã cập nhật.
- SDT NOT NULL UNIQUE; khi sửa SQL dùng NVL nên NULL giữ giá trị cũ; thủ tục sửa không lọc trạng thái xóa mềm. Lỗi UNIQUE có thể bị procedure bọc bằng mã khác với ánh xạ service, chưa kiểm chứng thông báo thực tế.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: NhaCungCapDialogController.
- Đích nghiệp vụ hoặc DAO đang dùng: NhaCungCapService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- thêm/sửa hợp lệ; trùng SDT; bỏ tên; thử cập nhật địa chỉ NULL; kiểm tra thông báo khi mã không tồn tại và NCC đã xóa mềm.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/NhaCungCapService.java`, `C/NhaCungCapDialogController.java`, `P/proc_supplier_cud.sql`, `database/01_tables/03_stock_recipe.sql`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
