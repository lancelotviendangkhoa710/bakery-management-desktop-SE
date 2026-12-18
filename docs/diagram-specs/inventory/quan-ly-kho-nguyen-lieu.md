# Quản lý kho và nguyên liệu

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-quan-ly-kho-nguyen-lieu.
- Luồng nền: UC-KHO-01, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/uc_quan_ly_kho_nguyen_lieu.png (từ workspace).
- Tác nhân: người dùng được cấp quyền; có nhánh thợ bếp, thủ kho.
- Tiền điều kiện: phiên đăng nhập có thông tin vai trò và chức năng.
- Dữ liệu liên quan: vai trò, quyền NHAP_KHO, tab đích.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- khởi tạo shell
- lấy quyền
- loại tab không được truy cập
- chọn Thẻ kho
- khi menu yêu cầu chuyển tab thì chỉ chọn tab còn trong TabPane.

## Phạm vi và sai khác sơ đồ
- Shell chưa có KhoPresenter; controller đang điều phối và áp quyền tab.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- tabKey không nhận diện dùng Thẻ kho; tab bị loại không được chọn. Chưa xác minh khả năng truy cập trực tiếp controller ngoài shell.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- hiển thị tập tab sau áp quyền; không thay đổi kho.
- thiếu NHAP_KHO thì bỏ tab nhập; thợ bếp còn bị bỏ NCC, kiểm kê, nhập và truy xuất; thủ kho bị bỏ tab NCC trong shell. JavaDoc cho thợ bếp xem truy xuất mâu thuẫn thân hàm; lấy thân hàm làm bằng chứng.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: KhoViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: NguyenLieuService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- mở cùng shell với từng vai trò; xác nhận tab bị loại không thể được chọn bằng chuyenTab; đối chiếu menu NCC riêng của thủ kho.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `C/KhoViewFXMLController.java`, `F/KhoView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
