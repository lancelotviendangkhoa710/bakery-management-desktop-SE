# Truy vết nguồn gốc

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-truy-vet-nguon-goc.
- Luồng nền: UC-KHO-26, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Truy vết nguồn gốc.png (từ workspace).
- Tác nhân: người có quyền truy xuất; khả năng mở tab cần kiểm tra UC-01.
- Tiền điều kiện: có MESANXUAT gắn MAPX và các lô liên quan.
- Dữ liệu liên quan: từ khóa tên SP, từ/đến ngày, maMe; nguồn gốc NL/lô/phiếu nhập/NCC.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- lọc danh sách mẻ
- chọn mẻ
- DAO đọc view theo maMe
- hiển thị lượng dùng, NSX/HSD NL, giá nhập, NCC và liên hệ.

## Phạm vi và sai khác sơ đồ
- Ảnh có nhánh lỗi riêng nhưng service hiện bắt lỗi rồi trả rỗng; nhiều mẻ chung MAPX có thể hiện toàn lượng NL chung cho từng mẻ.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- không có mẻ/kết quả trả rỗng; service bắt mọi lỗi truy vấn, log stderr rồi trả rỗng.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- chỉ đọc; truy xuất được chuỗi quan hệ còn lưu.
- nối mẻ → phiếu xuất → chi tiết NL → lô → phiếu nhập → NCC. Với nhiều mẻ chung MAPX, view có thể lặp toàn bộ lượng NL chung cho mỗi mẻ; không mặc định lượng ấy là tiêu hao riêng của SP.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: TraCuuNguonGocPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: TraCuuNguonGocService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- mẻ đơn truy về đúng NCC/lô đã xuất FEFO; lọc ngày/tên; mẻ nhiều SP so sánh chi tiết với tổng phiếu; kiểm tra lỗi DB khác với không có kết quả ở UX thực tế.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/TraCuuNguonGocService.java`, `D/TraCuuNguonGocDAO.java`, `database/06_views/vw_traceability.sql`, `F/TraCuuNguonGocView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
