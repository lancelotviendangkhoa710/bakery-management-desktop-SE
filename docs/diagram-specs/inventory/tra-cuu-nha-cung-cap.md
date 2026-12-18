# Tra cứu nhà cung cấp

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-tra-cuu-nha-cung-cap.
- Luồng nền: UC-KHO-07, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Tra cứu nhà cung cấp.png (từ workspace).
- Tác nhân: người có quyền xem NCC.
- Tiền điều kiện: điều kiện chung.
- Dữ liệu liên quan: từ khóa tên hoặc điện thoại; danh sách NCC.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- tải danh sách qua DAO
- service lọc trong bộ nhớ theo tên chứa từ khóa hoặc SDT chứa từ khóa.

## Phạm vi và sai khác sơ đồ
- Ảnh cho không tìm thấy trả toàn bộ; service thực tế lọc trong bộ nhớ và trả rỗng.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- NULL/rỗng trả tất cả; không khớp trả danh sách rỗng; lỗi tải DB truyền lên.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- chỉ đọc.
- tên tìm không phân biệt hoa thường; từ khóa được trim.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: QuanLyNhaCungCapViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: NhaCungCapService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- tìm một phần tên, SDT, từ khóa rỗng, không có kết quả; đối chiếu danh sách hoạt động sau xóa mềm.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/NhaCungCapService.java`, `D/NhaCungCapDAO.java`, `C/QuanLyNhaCungCapViewFXMLController.java`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
