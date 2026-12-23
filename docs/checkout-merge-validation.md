# Kiểm chứng ghép full-feature vào main

Ghép `a1c9dd6` vào `72f5e8b`, giữ các sửa lỗi thu cọc, đối soát và phân bổ tồn kho theo mẻ của `main`, cùng giảm giá thành viên và giỏ hàng trong dialog từ `full-feature`.

Hai lịch sử không có tổ tiên chung. Bản nhập đầu tiên của repo mới có nội dung tương ứng `8bff2c4`, trừ tài liệu phụ và cấu hình cục bộ. Dùng mốc nội dung đó để ghép ba chiều, sau đó tạo merge commit có hai parent thật. CI, tài liệu quy ước và cấu hình mẫu của `main` được giữ lại.

## Giao tiếp Java và Oracle

| Vị trí | Tham số |
|---|---|
| 1–8 | Ngày nhận, khách hàng, nhân viên, trạng thái, cọc, hình thức nhận, địa chỉ, JSON chi tiết |
| 9 | Mã đơn trả về |
| 10 | Phương thức thanh toán |
| 11 | Ca làm việc |
| 12 | Phần trăm giảm giá, thang 0–100 |

Tỷ lệ trong yêu cầu Java dùng thang 0–1. Service chuyển sang phần trăm trước khi DAO gọi procedure. Giảm giá được lưu cùng đơn để lần thanh toán sau không phụ thuộc hạng thành viên hiện tại.

Migration `database/migrations/order_checkout_upgrade.sql` gọi lại file procedure chuẩn, tránh duy trì một bản sao thiếu logic thu cọc. Migration biên dịch lại các object bị mất hiệu lực khi thêm cột.

## Kết quả kiểm thử

Môi trường: JDK 21, Maven 3.9.9, Oracle Free 23.9 trong container riêng; không thay đổi schema ứng dụng đang sử dụng.

| Kiểm tra | Kết quả |
|---|---|
| `mvn -B clean test`, bật cả hai nhóm test Oracle | 90 test, 0 lỗi, 0 bỏ qua |
| Cài mới bằng `database/install.sql` | Không có object INVALID hoặc lỗi biên dịch |
| Nâng cấp từ schema của `72f5e8b` | Migration chạy được lặp lại; các object phụ thuộc được biên dịch lại |
| 8 test checkout trên schema sau nâng cấp | 8/8 qua |
| JavaFX `CheckoutSmoke`, biên dịch lại từ source | Sửa số lượng, tra thành viên, giảm giá, chuyển khoản và xác nhận đều qua |
| `git diff --cached --check` | Không lỗi khoảng trắng |

Các test hồi quy mới kiểm tra:

- DAO truyền độc lập phương thức thanh toán, ca làm và giảm giá; không ghi đè vị trí tham số.
- Cọc đủ 29.295 đ cho tiền hàng 27.000 đ có VAT; không tạo phiếu thu lần hai khi còn phải trả 0 đ.
- Giảm 10% còn 26.366 đ; cọc chuyển khoản được ghi sổ nhưng không tăng thu tiền mặt.
- Cọc tiền mặt 13.000 đ thì lần chốt chỉ thu thêm 13.366 đ.
- Sai ca, cọc vượt tổng sau giảm hoặc thiếu tồn: không lưu đơn, không thu cọc, không giảm tồn tổng hay tồn mẻ.
- Hủy đơn hoàn đúng mẻ và cọc; yêu cầu hoàn lần hai bị chặn.
- Bán lẻ giảm giá từ chối thiếu tiền và chấp nhận đủ tiền.
- Danh sách món null/rỗng trả lỗi nghiệp vụ trước khi gọi DAO.

## Chạy lại

Chạy các test mặc định bằng `mvn -B test`. Test checkout Oracle chỉ bật khi `BAKERY_CHECKOUT_ORACLE_TEST=true`; nó ghi và COMMIT dữ liệu thật, vì vậy chỉ dùng schema thử nghiệm dùng một lần đã chạy `database/install.sql`.

Cấu hình kết nối thử nghiệm qua `BAKERY_DB_URL`, `BAKERY_DB_USER`, `BAKERY_DB_PASSWORD`. Để bật test báo cáo Oracle sẵn có, đặt `BAKERY_TEST_DB_CONFIG` tới file properties thử nghiệm chứa `db.url`, `db.user`, `db.password` của cùng schema.

Để nâng cấp, mở SQL*Plus trong thư mục `database/migrations` của bản code này và chạy `@order_checkout_upgrade.sql`. DDL Oracle tự commit; cần sao lưu và dừng giao dịch ứng dụng trước khi áp dụng vào dữ liệu thật. Lần kiểm chứng này chỉ áp dụng migration trong container thử nghiệm.

Các file trong `report/` là hiện vật kiểm thử/backup được giữ từ nhánh nguồn; định nghĩa triển khai hiện hành nằm trong `database/`, không chạy lại các bản SQL backup để nâng cấp.

Kết quả trên kiểm chứng phạm vi ghép checkout, cọc, giảm giá và hồi quy hiện có; chưa phải kiểm thử toàn bộ màn hình hoặc tải đồng thời nhiều POS.

## REVIEW AGENT REPORT

Task: Ghép full-feature vào main, giữ thu cọc/ca làm và giảm giá thành viên.

Files checked: 39 file trong diff với main, gồm SQL đơn hàng/migration, DAO/DTO/Presenter/Service, dialog FXML/CSS, hiện vật report, script demo, tài liệu này và ba lớp test hồi quy mới.

Lỗi đã sửa khi ghép:

- DAO và procedure cùng dùng 12 vị trí tham số; phương thức thanh toán/ca làm ở 10/11, giảm giá ở 12.
- Migration bỏ bản procedure sao chép lỗi thời, dùng chung định nghĩa có thu cọc trong một giao dịch và biên dịch lại phụ thuộc sau DDL.
- Service kiểm tra danh sách món trước khi stream để tránh NullPointerException.
- Dọn khoảng trắng thừa trong hiện vật kiểm thử nhập từ nhánh nguồn.

Architecture/UI/Naming audit: phần thay đổi của merge giữ ranh giới giao tiếp qua interface và DAO, không thêm SQL vào View/Service, dùng CallableStatement có tham số và try-with-resources; không thêm inline style vào dialog. Callback giỏ hàng được kiểm chứng bằng JavaFX smoke test. Cấu trúc dialog và các phụ thuộc cũ ngoài phần sửa được giữ nguyên; đây không phải đợt tái cấu trúc toàn bộ kiến trúc cũ.

SQL audit: giữ logic thu cọc/ghi sổ/hoàn kho của main, giảm giá NOT NULL có ràng buộc 0–100, giới hạn cọc theo tổng sau thuế/giảm giá; xử lý EXCEPTION/ROLLBACK hiện có được giữ. Định nghĩa PROC_TAODONHANG chuẩn chỉ COMMIT khi hoàn tất giao dịch. Metadata Oracle và các kiểm thử lỗi xác nhận không ghi dở đơn/cọc/tồn khi tạo đơn thất bại.

GitNexus Risk: CRITICAL, đã được người dùng xác nhận tiếp tục giữ cả hai nhánh. Index được tạo lại trên worktree ghép; detect_changes ghi nhận 96 symbol và 38 flow bị ảnh hưởng. Đã gọi impact upstream cho đủ 96 symbol: 2 CRITICAL, 7 HIGH, 8 MEDIUM, 23 LOW, 56 UNKNOWN. UNKNOWN chủ yếu gồm field, callback, accessor record và phương thức test không có caller tĩnh; đã kiểm tra thêm tham chiếu source/FXML, không coi số 0 là bằng chứng không được sử dụng. GitNexus không tìm thấy symbol PL/SQL; phần SQL được xác minh trực tiếp bằng metadata, cài mới, nâng cấp và test Oracle.

Changed symbols chính: `taoDonHangWithConn`, `layTomTatDonHang`, getter/setter giảm giá, `moDialogTaoDon`, `xuLyDatTruoc`, `capNhatTrangThai`, `kiemTraYeuCauDonHang`, `chuyenSangDonDatHangDTO`, `thanhToanTrucTiep`, `chotHoaDonDatHang`, các callback giỏ hàng và xác nhận trong dialog.

Affected processes chính: tạo đơn, thêm/sửa món trong dialog, cập nhật tổng sau giảm, chọn mức cọc, xác nhận đặt trước và chốt thanh toán. Call graph có giới hạn với callback/reflection; kết quả test là phần kiểm chứng bổ sung.

Status: WARNINGS về phạm vi rủi ro đã được xác nhận; không có test thất bại hoặc xung đột merge còn lại trong phạm vi kiểm chứng.
