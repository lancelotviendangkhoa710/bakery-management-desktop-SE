# Cập nhật trạng thái sản phẩm

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-cap-nhat-trang-thai-san-pham.
- Luồng nền: UC-KHO-12, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Sequence Diagram/CapNhatTrangThaiSanPham.png (từ workspace).
- Tác nhân: người có quyền xóa SP.
- Tiền điều kiện: maSP > 0; nhân viên xóa hợp lệ.
- Dữ liệu liên quan: mã SP, mã người xóa.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- kiểm tra mã
- procedure đếm CTDONHANG
- có lịch sử đơn thì xóa mềm, ghi người xóa và tăng phiên bản
- chưa có thì xóa công thức rồi SP
- ghi log SAN_PHAM
- commit.

## Phạm vi và sai khác sơ đồ
- Có CTDONHANG thì xóa mềm; chưa có thì xóa BOM rồi SP. Quan hệ mẻ hoặc xuất thành phẩm có thể gây lỗi FK ở nhánh cứng.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- mã <= 0 chặn service; mã không tồn tại báo lỗi; quan hệ mẻ hoặc xuất TP khác có thể gây FK ở nhánh xóa cứng, cần kiểm chứng; rollback toàn bộ.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- SP không còn trong tập hoạt động hoặc bị xóa vật lý.
- nhánh mềm dựa lịch sử chi tiết đơn, không bao phủ mặc nhiên mọi lịch sử kho.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: SanPhamPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: SanPhamService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- SP đã có đơn chỉ xóa mềm; SP không quan hệ xóa cứng cùng BOM; SP có mẻ nhưng chưa có đơn kiểm tra kết quả FK và rollback BOM.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/SanPhamService.java#xoaSanPham`, `P/proc_product_cud.sql#PROC_XOA_SANPHAM`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
