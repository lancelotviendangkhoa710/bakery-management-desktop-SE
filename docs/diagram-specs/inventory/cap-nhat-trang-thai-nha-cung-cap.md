# Cập nhật trạng thái nhà cung cấp

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-cap-nhat-trang-thai-nha-cung-cap.
- Luồng nền: UC-KHO-09, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Cập nhật trạng thái nhà cung cấp.png (từ workspace).
- Tác nhân: người có quyền xóa NCC.
- Tiền điều kiện: NCC tồn tại; có mã nhân viên xóa.
- Dữ liệu liên quan: MANCC, MANX.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- đếm phiếu nhập
- có ít nhất một phiếu thì xóa mềm và ghi người xóa
- chưa có thì DELETE
- commit.

## Phạm vi và sai khác sơ đồ
- Trạng thái trong ảnh là thao tác Xóa có xác nhận; có lịch sử nhập thì xóa mềm, chưa có thì DELETE. Không suy ra khả năng khôi phục.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- không có bản ghi bị tác động báo NCC không tồn tại; SQL khác rollback.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- NCC không còn hoạt động hoặc bị xóa hẳn; phiếu nhập cũ vẫn có quan hệ ở nhánh mềm.
- lịch sử nhập quyết định nhánh; không khẳng định DB cấm mọi tham chiếu mới tới NCC đã xóa mềm.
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
- NCC mới xóa vật lý; NCC đã nhập xóa mềm; truy xuất phiếu cũ còn tên NCC; mã sai báo lỗi.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `P/proc_supplier_cud.sql#PROC_XOA_NHACUNGCAP`, `S/NhaCungCapService.java`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
