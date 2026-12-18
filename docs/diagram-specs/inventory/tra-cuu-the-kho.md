# Tra cứu thẻ kho

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-tra-cuu-the-kho.
- Luồng nền: UC-KHO-25, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Tra cứu thẻ kho.png (từ workspace).
- Tác nhân: người được quyền xem thẻ kho.
- Tiền điều kiện: chọn NL có mã >0.
- Dữ liệu liên quan: maNL, từ/đến ngày tùy chọn; biến động và bộ bốn tồn đầu/nhập/xuất/tồn cuối.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- service gọi DAO lấy biến động theo kỳ
- view hợp nhất nhập và xuất theo lô
- lấy tổng hợp
- hiển thị lịch sử và số kỳ.

## Phạm vi và sai khác sơ đồ
- Code tra cứu nguyên liệu theo kỳ thay vì mọi phiếu như ảnh khái quát; lỗi DB hiện chuyển thành rỗng/0.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- mã <=0 trả rỗng/0; lỗi DAO bị service log stderr và chuyển thành rỗng/bốn số 0; vì vậy không luôn phân biệt được lỗi với không có dữ liệu.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- chỉ đọc.
- view ghi tất cả xuất NL là XUAT_SX, kể cả phiếu hỏng dùng cùng bảng; đơn giá xuất là đơn giá lô; lượng còn là hiện tại, không phải ảnh chụp lịch sử.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: TheKhoPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: TheKhoService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- tồn cuối = tồn đầu + nhập - xuất trên kỳ mẫu; thử biên ngày; xuất hỏng xuất hiện nhưng nhãn có thể vẫn Xuất sản xuất; ngắt kết nối kiểm tra biểu hiện trả rỗng.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/TheKhoService.java`, `D/TheKhoDAO.java`, `database/06_views/vw_stock_material.sql`, `F/TheKhoView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
