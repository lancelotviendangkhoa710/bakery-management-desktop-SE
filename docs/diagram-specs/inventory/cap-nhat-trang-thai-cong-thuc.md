# Cập nhật trạng thái công thức

> ĐẶC TẢ TÁI DỰNG từ ảnh và mã hiện tại; không phải tài liệu gốc.
> Chưa chạy JavaFX/Oracle; nghiệm thu dưới đây là đề xuất, chưa phải kết quả test.

## Nhận diện
- Mã tài liệu: INV-cap-nhat-trang-thai-cong-thuc.
- Luồng nền: UC-KHO-13, docs/reconstructed-specs/use-cases-inventory.md.
- Ảnh: drive_diagrams/Sequence Diagram/CapNhatTrangThaiCongThuc.png (từ workspace).
- Tác nhân: người có quyền quản lý BOM.
- Tiền điều kiện: SP và NL tồn tại; chọn SP.
- Dữ liệu liên quan: maSP, maNL, định mức tiêu hao cho một SP.

## Luồng chính
- Tra cứu BOM sản phẩm.
- Chọn dòng nguyên liệu cần xóa.
- Presenter gọi service xóa công thức.
- DAO xóa dòng trên cặp mã sản phẩm nguyên liệu.
- Làm mới biểu mẫu bảng BOM và giá vốn.

## Phạm vi và sai khác sơ đồ
- xoaCongThuc xóa một dòng BOM được chọn; chưa chứng minh bật tắt toàn công thức. Xóa dòng cuối có thể không reset giá SP.
- Quan hệ include/extend thể hiện ý định, không tự chứng minh lời gọi trong Java.

## Thay thế và lỗi
- chưa chọn SP/NL, lượng <= 0 bị chặn; FK/SQL trả lỗi; xóa dòng không hợp lệ bị service chặn.
- Áp dụng lỗi liên quan đúng nhánh nghiệp vụ; không chuyển lỗi thành thành công.

## Hậu điều kiện và quy tắc
- khóa ghép (MASP, MANL) có tối đa một dòng; giá trị được cập nhật hoặc dòng bị loại.
- vốn BOM = SUM(định mức × vốn bình quân NL); giá trigger = 2 × vốn, làm tròn nghìn nếu >= 1.000. Xóa dòng cuối có nguy cơ không reset giá vì trigger chỉ cập nhật SP còn trong CONGTHUC.
- Với nhánh chỉ tra cứu, dữ liệu và tồn kho giữ nguyên.

## Sequence dùng Presenter
- Đổi nhãn lifeline Controller thành Presenter trong bản vẽ tái dựng.
- Đối chiếu lớp điều phối thực tế: CongThucPresenter.
- Đích nghiệp vụ hoặc DAO đang dùng: CongThucService.
- Khi có Presenter thật: Actor → View → Presenter → Service → DAO → Oracle.
- View hiển thị kết quả; SQL thuộc DAO/procedure, không thuộc View/Presenter.
- Nếu code chưa có Presenter, ghi rõ đây là vai trò thiết kế, không khẳng định có lớp.
- Lớp Java kết thúc Controller vẫn giữ đúng tên trong danh sách nguồn mã.

## Nghiệm thu đề xuất
- thêm NL mới; lưu cùng NL cập nhật định mức; lượng 0 bị chặn; xóa một dòng cập nhật giá; xóa dòng cuối đối chiếu giá còn lại và ghi nhận sai lệch nếu có.
- Chỉ thực hiện các tình huống tương ứng thao tác của tài liệu này.

## Bằng chứng mã
- `S/CongThucService.java`, `D/CongThucDAO.java`, `T/trg_recalc_product_cost.sql`, `database/03_functions/func_calccost.sql`, `F/CongThucView.fxml`.
- S/=src/main/java/com/bakery/services/kho/; D/=src/main/java/com/bakery/model/dao/kho/.
- C/=src/main/java/com/bakery/views/controllers/kho/; F/=src/main/resources/fxml/kho/.
- P/=database/05_procedures/cud/; T/=database/04_triggers/03_trg_stock_recipe/.
- Presenter thực: src/main/java/com/bakery/presenters/kho/ (nếu có lớp nêu trên).
