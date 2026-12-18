# Tra cứu nguyên liệu

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-tra-cuu-nguyen-lieu.
- Luồng nền: UC-KHO-02, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/uc_quan_ly_kho_nguyen_lieu.png (từ workspace).
- Tác nhân: người có quyền xem danh mục nguyên liệu.
- Tiền điều kiện: điều kiện chung; có thể chưa có nguyên liệu.
- Dữ liệu liên quan: từ khóa tên; kết quả gồm tên, xuất xứ, đơn vị, giá vốn, tồn và mức an toàn.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- tải nguyên liệu hoạt động
- nhập từ khóa
- service trim và gọi DAO tìm
- trả danh sách để hiển thị.

## Phạm vi và sai khác sơ đồ
- Từ khóa không khớp gây thông báo không tìm thấy, không tự trả toàn danh sách.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- từ khóa NULL/rỗng tải toàn bộ; không tìm thấy báo “Không tìm thấy nguyên liệu nào phù hợp”; lỗi DB truyền lên tầng gọi.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- chỉ đọc; dữ liệu kho không đổi.
- danh sách sử dụng cho quản lý là nguyên liệu chưa xóa mềm; không coi “không tìm thấy” đồng nghĩa lỗi DB.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: NguyenLieuPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: NguyenLieuService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- thử từ khóa trống, khoảng trắng, tên có kết quả và tên không có; nguyên liệu đã xóa mềm không xuất hiện trong danh sách hoạt động.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/NguyenLieuService.java`, `D/NguyenLieuDAO.java`, `C/NguyenLieuViewFXMLController.java`, `F/NguyenLieuView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
