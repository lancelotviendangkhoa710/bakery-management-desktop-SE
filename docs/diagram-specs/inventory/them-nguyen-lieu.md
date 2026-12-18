# Thêm nguyên liệu

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-them-nguyen-lieu.
- Luồng nền: UC-KHO-03, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Thêm nguyên liệu.png (từ workspace).
- Tác nhân: người có quyền quản lý nguyên liệu.
- Tiền điều kiện: có đơn vị tính hợp lệ.
- Dữ liệu liên quan: tên, xuất xứ tùy chọn, mức tồn an toàn, mã đơn vị, nhân viên.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- nhập dữ liệu
- trim tên/xuất xứ
- kiểm tra tên và đơn vị
- kiểm tra trùng tên trong danh sách hoạt động
- tạo DTO
- DAO gọi thủ tục
- nhận mã mới > 0.

## Phạm vi và sai khác sơ đồ
- Service hỗ trợ thêm riêng; Presenter hiện có luồng thêm kèm nhập lần đầu. Không coi thêm danh mục là đã có tồn.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- tên trống/đơn vị <= 0/trùng tên bị chặn; mã trả về < 1 báo không thể thêm; lỗi SQL làm rollback thủ tục.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- có bản ghi nguyên liệu mới; thao tác này riêng lẻ không đồng nghĩa đã có tồn nhập.
- so tên không phân biệt hoa thường; mức an toàn âm bị ép 0; NGUYENLIEU có tên UNIQUE và FK đơn vị. Trigger VSATTP chặn ghi cờ 0.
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
- tên có khoảng trắng được chuẩn hóa; tên đổi hoa/thường bị phát hiện trùng; mức -1 trở thành 0; đơn vị không tồn tại thất bại ở DB.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/NguyenLieuService.java`, `D/NguyenLieuDAO.java`, `P/proc_material_cud.sql`, `database/01_tables/03_stock_recipe.sql`, `T/trg_check_hygienic_food.sql`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
