# Cập nhật trạng thái danh mục

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-cap-nhat-trang-thai-danh-muc.
- Luồng nền: UC-KHO-10, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Quản lý danh mục.png (từ workspace).
- Tác nhân: người có quyền quản lý danh mục.
- Tiền điều kiện: sửa/xóa chọn danh mục; xóa phải không còn SP hoạt động theo kiểm tra service.
- Dữ liệu liên quan: tên danh mục, MADM khi sửa/xóa, nhân viên xóa, từ khóa.

## Luồng chính
- Chọn danh mục.
- Yêu cầu xóa và xác nhận.
- Service đếm sản phẩm liên quan và chặn nếu còn.
- DAO gọi procedure ghi dấu xóa.
- Tải lại danh sách hoạt động.

## Phạm vi và sai khác sơ đồ
- Chỉ nhánh xóa: xác nhận rồi service chặn danh mục còn SP; thủ tục tự nó chỉ UPDATE dấu xóa. Không có bộ trạng thái tùy ý.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- tên trống/trùng bị chặn; tìm không có kết quả báo lỗi; danh mục còn SP không cho xóa; DAO false hoặc mã không tồn tại báo lỗi.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- danh mục được thêm/sửa hoặc ghi THOIDIEMXOA/MANX.
- tên trim; sửa bỏ qua chính danh mục khi so trùng; guard danh mục còn SP ở service, thủ tục xóa tự nó chỉ UPDATE xóa mềm.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: DanhMucSPPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: DanhMucSPService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- thêm trùng khác hoa/thường; sửa giữ tên; xóa danh mục có SP bị chặn; xóa danh mục rỗng biến mất khỏi danh sách hoạt động.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/DanhMucSPService.java`, `D/DanhMucSPDAO.java`, `P/proc_product_cud.sql`, `F/DanhMucSPView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
