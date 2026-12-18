# Quản lý sản phẩm

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-quan-ly-san-pham.
- Luồng nền: UC-KHO-11, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Quản lý sản phẩm.png (từ workspace).
- Tác nhân: người có quyền quản lý sản phẩm.
- Tiền điều kiện: có danh mục; sửa cần mã SP tồn tại.
- Dữ liệu liên quan: tên, danh mục, ảnh, cho phép tùy chỉnh, thời gian bảo quản/chuẩn bị, giá vốn, giá bán.

## Luồng chính
- Mở màn hình quản lý.
- Tải danh sách SP và danh mục.
- Chọn xem thêm sửa hoặc xóa SP.
- Presenter gọi service ứng với thao tác.
- Làm mới bảng và trạng thái lựa chọn.

## Phạm vi và sai khác sơ đồ
- Danh sách quản lý vẫn có sản phẩm hết tồn; các thao tác thêm sửa trạng thái và tra cứu có tài liệu riêng.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- tên thiếu, danh mục <= 0, vốn âm, thời gian âm bị chặn; DAO false/mã mới <= 0 báo lỗi; FK/SQL rollback ở procedure.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- SP được tạo/cập nhật; tạo mới chưa có công thức có thể có vốn/giá 0.
- Java tính giá bán 2 × vốn, làm tròn nghìn cả giá dưới 1.000; SQL giữ giá nhỏ hơn 1.000 trong một số nhánh. Trigger BOM có thể ghi đè giá sau đó. Không khẳng định mọi đường gọi cho cùng giá.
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
- tạo SP chưa BOM; sửa vốn 0 lấy BOM; vốn âm và thời gian âm bị chặn; thử giá 400/1.400 qua UI và SQL để xác nhận khác biệt làm tròn.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/SanPhamService.java`, `D/SanPhamDAO.java`, `P/proc_product_cud.sql#PROC_THEM_SANPHAM`, `#PROC_SUA_SANPHAM`, `F/ThemSanPhamDialog.fxml`, `F/SuaSanPhamDialog.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
