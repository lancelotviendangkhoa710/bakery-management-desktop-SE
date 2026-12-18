# Lập phiếu nhập kho

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-lap-phieu-nhap-kho.
- Luồng nền: UC-KHO-16, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Activity Diagram/Lập phiếu nhập kho.png (từ workspace).
- Tác nhân: người có quyền NHAP_KHO.
- Tiền điều kiện: NCC/NV hợp lệ; loại thu chi `Nhap hang` thuộc `Chi` đang hoạt động; lô đáp ứng ràng buộc.
- Dữ liệu liên quan: mã NV, NCC, ca; JSON danh sách lô; ngày ISO; OUT MAPN.

## Luồng nghiệp vụ nền
- Với tài liệu thao tác con, chỉ lấy nhánh được nêu tại mục Phạm vi bên dưới.
- tạo phiếu gốc
- với từng dòng, mã NL=0/NULL thì tìm tên trim/upper trong NL hoạt động hoặc tạo mới
- lấy hệ số quy đổi
- lưu lô lượng cơ sở
- trigger tăng tồn/tính vốn/tổng phiếu
- tạo phiếu chi theo lượng đầu vào × giá
- ghi log KHO
- commit.

## Phạm vi và sai khác sơ đồ
- Chưa có NhapKhoPresenter; controller điều phối. Hệ số quy đổi khác 1 có thể gây lệch tổng phiếu với phiếu chi.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- thiếu loại chi, HSD gần hạn, mã tham chiếu sai, lượng/giá sai hoặc lỗi bất kỳ rollback; NULL HSD không bị điều kiện so ngày của trigger chặn.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- có phiếu, lô, tồn/vốn cập nhật và phiếu chi liên kết; lỗi không để chứng từ dở theo transaction procedure.
- HSD phải hơn ngày nhập 10 ngày; cấm kéo dài HSD khi sửa. Lượng cơ sở = đầu vào × hệ số nhưng đơn giá không chia hệ số; tổng phiếu trigger dùng lượng cơ sở, phiếu chi dùng lượng đầu vào, nên có thể lệch khi hệ số != 1. Procedure không insert MAVACH_LO.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: NhapKhoViewFXMLController.
- Đích nghiệp vụ hoặc DAO đang dùng: NhapKhoService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- một phiếu nhiều NL; NL mới trùng tên hoạt động được tái dùng; HSD 10 ngày thất bại, 11 ngày thành công; lỗi dòng cuối rollback các dòng trước; hệ số 10 đối chiếu tồn, tổng phiếu và phiếu chi.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `D/PhieuNhapKhoDAO.java#taoPhieuNhap`, `P/proc_stock_cud.sql#PROC_TAOPHIEUNHAPKHO`, `T/trg_prohibit_expired_scam.sql`, `T/trg_total_imports.sql`, `T/trg_avgcost_tolstock.sql`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
