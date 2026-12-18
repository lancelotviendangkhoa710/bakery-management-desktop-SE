# Lập phiếu xuất hủy

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-lap-phieu-xuat-huy.
- Luồng nền: UC-KHO-20, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Lập phiếu xuất hủy.png (từ workspace).
- Tác nhân: người có quyền xuất hỏng; controller điều hướng thủ kho trực tiếp vào nhánh này.
- Tiền điều kiện: có NL và tồn đủ lượng hủy; NV hợp lệ.
- Dữ liệu liên quan: maNL, số lượng hủy, maNV.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- chọn NL/nhập lượng
- gọi DAO/procedure
- khóa NL
- kiểm tồn
- phân bổ lô theo HSD/MALO
- lập phiếu lý do `Nguyen lieu hong`
- insert chi tiết
- trigger giảm tồn
- commit.

## Phạm vi và sai khác sơ đồ
- Ảnh có CTPHIEUXUAT_TP nhưng nhánh nguyên liệu phải ghi CTPHIEUXUAT_NL. Code gọi DAO trực tiếp, chưa có Service/Presenter chuyên biệt.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- NL không tồn tại, lượng vượt tồn, tổng lô không khớp hoặc ràng buộc lượng dương gây lỗi/rollback.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- tồn NL/lô giảm; có chứng từ xuất hỏng.
- xuất theo lượng NL tổng và chọn lô bằng procedure; không mặc định UI cho chọn chính xác lô hỏng riêng biệt.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: XuatKhoViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: PhieuXuatKhoDAO (gọi trực tiếp).
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- hủy một phần qua nhiều lô; hủy vượt tồn không tạo phiếu; kiểm chứng lô được chọn có đúng ý định loại bỏ lô hỏng cụ thể hay chỉ thứ tự FEFO.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `C/XuatKhoViewFXMLController.java#moDialogNguyenLieuHong`, `D/PhieuXuatKhoDAO.java#xuatHuyNguyenLieu`, `P/proc_stock_cud.sql#PROC_XUATNGUYENLIEUHONG`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
