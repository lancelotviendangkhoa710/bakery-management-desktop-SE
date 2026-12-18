# Sửa nguyên liệu

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-sua-nguyen-lieu.
- Luồng nền: UC-KHO-05, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Sửa nguyên liệu.png (từ workspace).
- Tác nhân: người có quyền quản lý nguyên liệu.
- Tiền điều kiện: chọn nguyên liệu đang quản lý; có đơn vị hợp lệ.
- Dữ liệu liên quan: mã NL, tên, xuất xứ, mức an toàn, đơn vị.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- kiểm tra dữ liệu như thêm
- bỏ qua chính mã hiện tại khi so trùng
- gọi DAO sửa
- procedure cập nhật và tăng PHIENBAN
- báo thành công khi DAO trả true.

## Phạm vi và sai khác sơ đồ
- Đổi đơn vị chưa được chứng minh quy đổi lại tồn và lịch sử; kiểm trùng phải bỏ qua chính mã đang sửa.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- trùng tên NL khác bị chặn; DAO false báo không thể cập nhật; lỗi DB rollback.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- thông tin được cập nhật; dữ liệu lô cũ không được service này tái diễn giải thành lần nhập mới.
- tên trim; mức an toàn âm ép 0. Chưa xác minh việc đổi đơn vị có quy đổi lại lượng tồn/lịch sử; không coi đó là hành vi đã hỗ trợ.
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
- giữ nguyên tên được chấp nhận; dùng tên NL khác bị chặn; sửa tăng phiên bản; kiểm tra riêng trường hợp đổi đơn vị khi có tồn.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/NguyenLieuService.java#suaNguyenLieu`, `D/NguyenLieuDAO.java`, `C/SuaNguyenLieuDialogController.java`, `P/proc_material_cud.sql`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
