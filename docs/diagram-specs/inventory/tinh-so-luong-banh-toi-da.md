# Tính toán số lượng bánh làm ra

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-tinh-so-luong-banh-toi-da.
- Luồng nền: UC-KHO-14, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Tính số lượng bánh tối đa.png (từ workspace).
- Tác nhân: thợ bếp/người lập kế hoạch được cấp quyền.
- Tiền điều kiện: chọn SP; có thể chưa có BOM.
- Dữ liệu liên quan: maSP, số bánh dự kiến; BOM, tồn hiện tại và định mức tổng.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- truy vấn BOM kèm tồn
- nhân định mức theo số bánh
- gọi FUNC_SOLUONGKHADUNG để lấy số bánh tối đa
- hiển thị kế hoạch trước khi xuất.

## Phạm vi và sai khác sơ đồ
- Chưa có SanXuatPresenter. Chọn SP hiện số tối đa, nhập kế hoạch dương rồi hiện nhu cầu và dòng thiếu; không khóa hay giữ chỗ tồn.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- mã SP không hợp lệ bị service chặn hoặc trả 0 tùy phương thức; không BOM/lỗi function trả 0.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- không giữ chỗ và không trừ tồn.
- tối đa = MIN(FLOOR(tồn tổng/định mức dương)); không kiểm tra hạn từng lô. Con số xem trước có thể thay đổi bởi phiên khác trước lúc ghi.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: SanXuatViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: CongThucService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- hai NL đủ làm lần lượt 10 và 7 bánh trả 7; không BOM trả 0; giữ màn hình rồi phiên khác xuất, lần ghi phải kiểm tra tồn lại.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/CongThucService.java`, `D/CongThucDAO.java`, `database/03_functions/func_availability.sql`, `database/03_functions/func_recipe.sql`, `F/SanXuatView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
