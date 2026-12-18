# Use case tái dựng — bán hàng, đơn hàng, khách hàng và hội viên

Các ID `BH`, `DH`, `KH`, `HV` dưới đây do tài liệu này đặt để truy vết, không khẳng định trùng hệ thống ID yêu cầu gốc. Đặc tả suy ra từ mã tĩnh, chưa chạy tích hợp Oracle. “Nghiệm thu” là kịch bản cần thực hiện, chưa phải kiểm thử đã đạt. Tác nhân mô tả vai trò công việc, không xác nhận quyền truy cập thực tế. Đường dẫn tương đối trỏ về mã nguồn.

## BH-01 — Tìm sản phẩm và quản lý giỏ hàng

- **Tác nhân:** Nhân viên bán hàng.
- **Tiền điều kiện:** Màn hình POS tải thành công danh sách sản phẩm chưa xóa và danh mục đang hoạt động.
- **Dữ liệu:** Từ khóa tên; sản phẩm, tồn hiện tải, giá bán; chỉ số dòng và số thay đổi.
- **Luồng chính:** (1) Hiển thị danh sách, nhóm danh mục. (2) Lọc tên theo chuỗi chứa, không phân biệt hoa thường. (3) Chọn bánh bán sẵn: tăng dòng cùng mã nếu đã có hoặc tạo dòng số lượng 1. (4) Tăng/giảm số lượng. (5) Cập nhật giỏ và số tiền.
- **Thay thế/lỗi:** Từ khóa trống trả toàn bộ; hết hàng hoặc tăng vượt tồn hiện tải bị chặn; thay đổi bằng 0 xóa dòng; số lượng sau giảm <= 0 cũng xóa. Chỉ số dòng ngoài phạm vi không thay đổi giỏ.
- **Hậu điều kiện:** Giỏ trong bộ nhớ phản ánh lựa chọn, chưa tạo đơn DB.
- **Quy tắc:** Chỉ gộp dòng bán sẵn cùng sản phẩm; tồn tại POS là snapshot và sẽ được kiểm lại trước thanh toán.
- **Nghiệm thu:** Thêm cùng sản phẩm hai lần thành một dòng SL 2; tồn 1 chặn lần thêm thứ hai; giảm về 0 mất dòng; tìm tên hoa/thường cho cùng kết quả.
- **Nguồn:** [Presenter: thêm, sửa số lượng, tìm kiếm](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [DAO POS](../../src/main/java/com/bakery/model/dao/kho/SanPhamDAO.java).
- **Chưa xác minh:** Bộ lọc danh mục và trình bày sản phẩm hết hàng tại mọi FXML; truy vấn DAO không tự loại tồn 0.

## BH-02 — Thêm và sửa bánh tùy chỉnh

- **Tác nhân:** Nhân viên bán hàng.
- **Tiền điều kiện:** Có sản phẩm và dữ liệu kích cỡ/cốt/nhân/trang trí.
- **Dữ liệu:** Mã sản phẩm, số lượng, bốn lựa chọn, lời chúc, ghi chú thợ, đơn giá.
- **Luồng chính:** (1) Chọn cấu hình. (2) Gọi tính giá. (3) Tạo dòng `YeuCauChiTietDonTuyChinhDTO`. (4) Thêm vào giỏ. (5) Khi chỉnh cấu hình, tính lại đơn giá và tổng giỏ.
- **Thay thế/lỗi:** Lỗi Java tính giá hiển thị thông báo và trả 0; hàm SQL bắt cả lỗi và trả 0. Mỗi lần thêm custom tạo một dòng riêng.
- **Hậu điều kiện:** Dòng giỏ giữ cấu hình và chỉ dẫn, chưa ghi đơn.
- **Quy tắc:** Giá = giá cơ sở + phụ phí kích cỡ + cốt + nhân + trang trí; tùy chọn đã xóa không được cộng phụ phí trong hàm. Giỏ custom không được bán ngay.
- **Nghiệm thu:** Cấu hình giá cơ sở 100.000 và tổng phụ phí 30.000 cho đơn giá 130.000; thay nhân cập nhật giá; giữ nguyên lời chúc khi lưu đơn.
- **Nguồn:** [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [hàm giá custom](../../database/03_functions/func_customprice.sql), [dịch vụ tùy chỉnh](../../src/main/java/com/bakery/services/banhang/TuyChinhBanhService.java).
- **Chưa xác minh:** Tất cả ràng buộc số lượng/lựa chọn bắt buộc tại dialog; giá 0 do lỗi có bị chặn ở mọi tầng hay không.

## BH-03 — Gắn khách hàng và ưu đãi hạng vào giao dịch

- **Tác nhân:** Nhân viên bán hàng.
- **Tiền điều kiện:** POS sẵn sàng; khách có bản ghi hoạt động nếu muốn hưởng ưu đãi.
- **Dữ liệu:** Điện thoại 10 chữ số; mã khách, họ tên, phần trăm giảm từ hạng.
- **Luồng chính:** (1) Nhập điện thoại. (2) Tra khách hoạt động. (3) Hiển thị thông tin khách. (4) Đổi phần trăm 0–100 thành tỷ lệ 0–1. (5) Tính lại tiền.
- **Thay thế/lỗi:** Điện thoại trống làm mới khách; không tìm thấy hoặc lỗi tra cứu không tạo khách tự động; hộp thoại tạo đơn có callback tra khách và có thể trả khách khác, Presenter đọc lại ưu đãi sau xác nhận. Thiếu khách/ưu đãi thì tỷ lệ 0.
- **Hậu điều kiện:** Giao dịch gắn mã khách hoặc khách vãng lai; tỷ lệ ưu đãi trong bộ nhớ được cập nhật.
- **Quy tắc:** Ưu đãi xác nhận trong nguồn là hạng thành viên; chưa thấy cơ chế mã coupon/chiến dịch độc lập.
- **Nghiệm thu:** Hạng giảm 5% được chuyển thành 0,05; bỏ chọn khách trả ưu đãi về 0; khách bị xóa không được tra như khách hoạt động.
- **Nguồn:** [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [KhachHangService](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java).
- **Chưa xác minh:** Tổng hiển thị trong dialog có luôn được tính lại khi đổi khách ngay trong dialog; Presenter tính tổng trước mở dialog rồi đọc lại hạng sau xác nhận.

## BH-04 — Thanh toán bán ngay

- **Tác nhân:** Thu ngân/nhân viên bán hàng.
- **Tiền điều kiện:** Có nhân viên phiên hiện tại; giỏ không trống, chỉ bánh bán sẵn; ca đang mở. Nếu chưa có ca, POS yêu cầu mở ca rồi kiểm lại.
- **Dữ liệu:** Giỏ, mã khách có thể null, hình thức thanh toán, số tiền khách đưa, tỷ lệ giảm.
- **Luồng chính:** (1) Kiểm tồn thực thời từng dòng. (2) Mở dialog và chọn bán ngay. (3) Tính tổng có VAT 8,5%, giảm theo hạng. (4) Kiểm tiền khách đưa. (5) Gán Hoàn thành, cọc 0, nhận hiện tại +30 giây. (6) Tạo đơn, hóa đơn BAN_LE. (7) Chốt và cộng điểm. (8) Nếu tiền mặt, tạo phiếu thu số thực thu. (9) Tải lại/in hóa đơn, làm mới giỏ và danh sách đơn.
- **Thay thế/lỗi:** Hủy dialog dừng luồng; custom bị yêu cầu đặt hàng; thiếu tồn hoặc lỗi đồng thời hiện cảnh báo; chưa mở ca bị chặn; tiền đưa < phải trả −1 đồng bị từ chối; lỗi tạo/tải hóa đơn được báo.
- **Hậu điều kiện:** Thành công có đơn hoàn thành, hóa đơn và điểm khách cập nhật; tiền mặt có phiếu thu nếu tạo thành công. Khi lỗi giữa các bước, không bảo đảm rollback toàn bộ luồng.
- **Quy tắc:** `S=Σ(q×p)`; `P=S×1,085×(1−r)`. Chỉ tiền mặt tạo phiếu thu tự động. Mã phương thức thiếu được fallback tiền mặt.
- **Nghiệm thu:** Hàng 100.000, hạng 10%: phải trả 97.650; tiền 97.648 bị chặn, 97.649 qua kiểm service; tiền mặt có phiếu thu, chuyển khoản không có phiếu thu tiền mặt; custom không qua bán ngay.
- **Nguồn:** [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java), [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [procedure chốt](../../database/05_procedures/proc_payment_uprannk.sql).
- **Chưa xác minh:** VAT là hằng triển khai, chưa xác nhận chính sách nghiệp vụ; tính nguyên tử và hành vi khi in thất bại cần thử DB.

## DH-01 — Lập đơn hẹn giao và thu cọc

- **Tác nhân:** Nhân viên bán hàng.
- **Tiền điều kiện:** Giỏ có hàng, ca tại điểm vào POS đã mở; thông tin phiên nhân viên hợp lệ.
- **Dữ liệu:** Khách/vãng lai; ngày giờ nhận, địa chỉ giao, cọc, phương thức, tiền đưa, dòng thường/custom.
- **Luồng chính:** (1) Chọn đặt trước. (2) Kiểm năng lực tại dialog. (3) Nhập ngày/giờ và địa chỉ. (4) Thu cọc tối thiểu 50% tổng đang hiển thị. (5) Nếu có custom, Presenter cộng tổng số custom và gọi kiểm năng lực ngày nhận. (6) Tạo request với hình thức 2. (7) Service kiểm dữ liệu, chọn Đã cọc/Mới đặt. (8) DAO gọi procedure tạo đơn. (9) Hiển thị mã và phiếu hẹn lấy bánh.
- **Thay thế/lỗi:** Thiếu/ngày giờ sai hoặc quá khứ, thiếu địa chỉ, cọc dưới 50%, tiền mặt đưa thiếu cọc đều bị chặn. Custom nhận trước 09:00 ngày mai bị chặn ở service. Kín năng lực cảnh báo chọn ngày khác. Hủy dialog không tạo đơn.
- **Hậu điều kiện:** Đơn và dòng chi tiết tồn tại; phiếu hẹn được tạo để hiển thị/in. Không coi DTO biên nhận ở Presenter là bằng chứng lưu hóa đơn cọc riêng.
- **Quy tắc:** Cọc không âm; ít nhất một dòng; request nhận trực tiếp 1 sẽ xóa địa chỉ, nhưng nhánh đặt trước Presenter hiện cố định 2 và bắt địa chỉ. Custom cần từ 09:00 ngày hôm sau, không phải tối thiểu đúng 24 giờ.
- **Nghiệm thu:** Tổng 200.000: cọc 99.999 bị chặn và 100.000 qua dialog; custom 08:59 ngày mai bị chặn, 09:00 qua kiểm thời gian; thiếu năng lực không ghi đơn; phiếu hẹn đúng khách và cọc.
- **Nguồn:** [dialog tạo đơn](../../src/main/java/com/bakery/views/controllers/banhang/TaoDonHangViewFXMLController.java), [Presenter đặt trước](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [QuanLyDonHangService](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [procedure tạo](../../database/05_procedures/cud/proc_order_cud.sql).
- **Chưa xác minh:** Đồng nhất giảm giá giữa tổng dùng tính cọc và tiền chốt cuối; chưa thấy truyền phương thức thu cọc vào request ở nhánh này. `items.stream()` chạy trước kiểm null trong service có thể gây lỗi kỹ thuật.

## DH-02 — Theo dõi danh sách và xem chi tiết đơn

- **Tác nhân:** Nhân viên bán hàng/thu ngân; bếp dùng danh sách custom riêng.
- **Tiền điều kiện:** Có kết nối DB; đối với xem chi tiết, mã đơn dương.
- **Dữ liệu:** Mã đơn tìm mờ, tên khách, ngày nhận, từ giờ/đến giờ, trạng thái; mã đơn khi mở.
- **Luồng chính:** (1) Nhập bộ lọc. (2) Service chuyển cho DAO. (3) Hiển thị kết quả. (4) Chọn đơn, tải tóm tắt, chi tiết thường và tùy chỉnh. (5) Sau thao tác đơn, nạp lại bộ lọc trước.
- **Thay thế/lỗi:** Facade chuẩn hóa danh sách null thành rỗng; đơn không tồn tại báo lỗi; mã không dương bị chặn; SQL lỗi thành thông báo không tải được. Overload cũ mặc định `NOT_COMPLETED`.
- **Hậu điều kiện:** Chỉ hiển thị, không đổi dữ liệu đơn.
- **Quy tắc:** Danh sách bếp chỉ đơn có custom chưa hoàn thành/hủy.
- **Nghiệm thu:** Lọc ngày/khách/trạng thái đúng tập; mở mã không tồn tại có lỗi; bếp không nhận đơn bán sẵn thuần túy; refresh giữ bộ lọc.
- **Nguồn:** [TheoDoiDonService](../../src/main/java/com/bakery/services/banhang/TheoDoiDonService.java), [DAO đơn](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java), [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java).
- **Chưa xác minh:** Ngữ nghĩa tổ hợp biên giờ và các chuỗi trạng thái phải thử với truy vấn DAO/Oracle thực tế.

## DH-03 — Chuyển trạng thái và ghi lịch sử

- **Tác nhân:** Nhân viên xử lý đơn/bếp.
- **Tiền điều kiện:** Đơn tồn tại chưa Hoàn thành; mã nhân viên và trạng thái hợp lệ.
- **Dữ liệu:** Đơn, trạng thái hiện tại/mới, nhân viên cập nhật, hình thức nhận.
- **Luồng chính:** (1) Chọn trạng thái. (2) Service chặn giá trị thiếu/trùng và đơn hoàn thành. (3) Procedure khóa dòng. (4) Chuẩn hóa đích Hoàn thành khi có hình thức nhận thành Chờ giao (2)/Chờ khách lấy (1). (5) Cập nhật đơn, lịch sử, log nhân viên và commit.
- **Thay thế/lỗi:** DB chặn trùng sau chuẩn hóa; lỗi SQL rollback giao dịch procedure; facade có thể gọi chốt hóa đơn theo tên trạng thái yêu cầu, xem DH-04.
- **Hậu điều kiện:** Trạng thái được lưu và có lịch sử/người cập nhật nếu procedure thành công.
- **Quy tắc:** Không sửa đơn hoàn thành; mã trạng thái tra theo tên trong DB, không cố định số.
- **Nghiệm thu:** Bếp hoàn tất đơn giao dẫn Chờ giao, nhận tại quầy dẫn Chờ khách lấy; trùng bị chặn; lịch sử ghi cả cũ/mới/người/thời điểm.
- **Nguồn:** [vòng đời đơn](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [procedure chuyển](../../database/05_procedures/proc_change_status.sql).
- **Chưa xác minh:** Chưa thấy đồ thị chuyển hợp lệ đầy đủ. Presenter truyền hình thức nhận cả khi yêu cầu Hoàn thành; tương tác với façade tự chốt cần kiểm thử, không khẳng định bước bếp và thu ngân tách đúng.

## DH-04 — Xác nhận hoàn thành và thu phần còn lại

- **Tác nhân:** Thu ngân.
- **Tiền điều kiện:** Đơn đặt hàng tồn tại; ca mở khi chốt hóa đơn.
- **Dữ liệu:** Tổng hàng lưu DB, cọc, mã khách, trạng thái đích Hoàn thành.
- **Luồng chính:** (1) Tải đơn. (2) Tính tổng hàng ×1,085 và phần còn lại trừ cọc, sàn 0. (3) Nếu còn thu >0, hỏi xác nhận thu. (4) Chuyển trạng thái qua façade. (5) Nhánh chốt tạo hóa đơn DAT_HANG, gọi chốt/cộng điểm trên tổng có thuế. (6) Tạo phiếu thu tiền mặt cho phần còn lại. (7) Gộp dòng thường/custom để in hóa đơn.
- **Thay thế/lỗi:** Không xác nhận thì không cập nhật; còn thu 0 không hỏi xác nhận tiền; chưa mở ca hoặc SQL lỗi báo thất bại; tải chi tiết in lỗi có thông báo riêng.
- **Hậu điều kiện:** Thành công có hóa đơn, điểm và phiếu thu tương ứng. Lỗi sau chuyển trạng thái có thể để lại thay đổi trước đó vì nhiều transaction.
- **Quy tắc:** `R=max(0,S×1,085−cọc)`; nhánh này không áp lại giảm hạng và mặc định phương thức tiền mặt.
- **Nghiệm thu:** Hàng 100.000, cọc 50.000 cho còn thu 58.500; từ chối xác nhận không chốt; cọc vượt tổng cho còn 0; thử lặp để phát hiện hóa đơn/điểm trùng.
- **Nguồn:** [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java), [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java), [DonHangService](../../src/main/java/com/bakery/services/banhang/DonHangService.java).
- **Chưa xác minh:** Khác biệt giảm hạng với bán ngay; chống gọi lặp/idempotency và tương tác map trạng thái DH-03 chưa được chứng minh.

## DH-05 — Hủy đơn và hoàn cọc

- **Tác nhân:** Nhân viên xử lý đơn; quyền cụ thể cần xác minh.
- **Tiền điều kiện:** Chỉ Mới đặt/Đã cọc/Chờ xử lý được service cho hủy; mã đơn/người hợp lệ.
- **Dữ liệu:** Lý do bắt buộc, số tiền hoàn, mã ca, cọc hiện có.
- **Luồng chính:** (1) Tải đơn/cọc. (2) Mở dialog lý do và số hoàn. (3) Xác nhận. (4) Service kiểm trạng thái, trim lý do. (5) DAO gọi hủy/hoàn kho/hoàn cọc.
- **Thay thế/lỗi:** Bỏ dialog không đổi; đang sản xuất bị façade chặn riêng; trạng thái ngoài tập cho phép bị chặn; lý do trống báo lỗi; lỗi procedure báo hủy thất bại.
- **Hậu điều kiện:** Ý định triển khai là đơn Hủy, hoàn tồn bánh sẵn, ghi lịch sử, có phiếu chi nếu hoàn >0; không thể xác nhận hậu điều kiện này chạy được từ tập SQL hiện có.
- **Quy tắc:** Custom không hoàn kho thành phẩm như bánh sẵn. Số hoàn do dialog cung cấp; cần kiểm giới hạn không vượt cọc.
- **Nghiệm thu:** Chặn đang sản xuất; hủy trước sản xuất hoàn đúng tồn; hoàn 0 không phiếu chi; hoàn dương gắn ca và lý do; lỗi không để trạng thái/kho/tiền lệch.
- **Nguồn:** [QuanLyDonHangService](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [DAO](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java), [SQL hoàn cọc](../../database/05_procedures/proc_cancel_refund.sql).
- **Chưa xác minh:** Bất nhất cụ thể: DAO gọi 5 tham số, SQL khai báo 4; SQL dùng `TONKHO` trong khi schema dùng `SOLUONGTON`. Cần sửa/đối chiếu DB triển khai trước nghiệm thu.

## DH-06 — Hủy hóa đơn bán lẻ đã hoàn thành

- **Tác nhân:** Nhân viên/quản lý có quyền thực tế cần đối chiếu.
- **Tiền điều kiện:** Đơn bán lẻ hoàn thành, mã đơn/người dương.
- **Dữ liệu:** Mã đơn, người thực hiện, lý do bắt buộc.
- **Luồng chính:** (1) Chọn hủy hóa đơn bán lẻ. (2) Nhập lý do/xác nhận. (3) Service validate. (4) DAO gọi `PROC_HUYHOADONBANLE`.
- **Thay thế/lỗi:** Lý do trống/mã sai bị chặn; DB chặn đơn không Hoàn thành theo mô tả service; lỗi báo riêng hủy bán lẻ.
- **Hậu điều kiện:** Theo ý định mã, hủy giao dịch và hoàn kho; tiền trả khách được quản lý xử lý ngoài hệ thống.
- **Quy tắc:** Đây là thao tác riêng với hủy đơn trước sản xuất; không mặc nhiên tạo hoàn tiền mặt trong luồng này.
- **Nghiệm thu:** Đơn chưa hoàn thành bị từ chối; hoàn thành hủy đúng tồn; kiểm hóa đơn/sổ quỹ/báo cáo sau hủy; gọi lặp không hoàn tồn hai lần.
- **Nguồn:** [service](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java), [procedure hủy bán lẻ](../../database/05_procedures/proc_cancel_invoice.sql), [Presenter](../../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java).
- **Chưa xác minh:** Cơ chế thu hồi điểm và xử lý báo cáo tài chính cần đối chiếu procedure và DB chạy thực tế, không suy ra từ chú thích service.

## KH-01 — Tìm và xem khách hàng/lịch sử mua

- **Tác nhân:** Nhân viên quản lý khách hàng/bán hàng.
- **Tiền điều kiện:** Kết nối dữ liệu sẵn sàng.
- **Dữ liệu:** Từ khóa, điện thoại, mã khách; năm/tháng nếu thống kê.
- **Luồng chính:** (1) Tải khách hoạt động. (2) Tìm theo từ khóa hoặc điện thoại. (3) Mở theo mã. (4) Xem lịch sử đơn của khách. (5) Có thể xem số khách hoạt động/khách mới tháng.
- **Thay thế/lỗi:** Từ khóa trống trả danh sách hoạt động; điện thoại không đúng 10 số bị chặn; tìm điện thoại không thấy trả null; tìm mã không thấy ném lỗi; mã lịch sử <=0 bị chặn.
- **Hậu điều kiện:** Không thay đổi hồ sơ hoặc đơn.
- **Quy tắc:** Tra cứu thông thường chỉ bản ghi hoạt động; hàm tìm chuẩn bị tạo có thể trả bản ghi đã xóa (KH-02).
- **Nghiệm thu:** Tìm từ khóa trống, số sai, số không tồn tại; khách A chỉ hiện lịch sử A; khách đã xóa không vào danh sách hoạt động.
- **Nguồn:** [KhachHangService](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java), [DAO khách](../../src/main/java/com/bakery/model/dao/khachhang/KhachHangDAO.java).
- **Chưa xác minh:** Trường nào được SQL tìm từ khóa và có bao gồm đơn hủy trong lịch sử cần đối chiếu kết quả DB.

## KH-02 — Tạo khách hàng

- **Tác nhân:** Nhân viên quản lý khách/bán hàng từ dialog.
- **Tiền điều kiện:** Chưa có hồ sơ hoạt động hoặc đã xóa mang cùng điện thoại.
- **Dữ liệu:** Họ tên, điện thoại, địa chỉ, điểm có thể null, ngày đăng ký.
- **Luồng chính:** (1) Có thể tra điện thoại cả hoạt động/đã xóa. (2) Nhập hồ sơ. (3) Trim tên/số/địa chỉ. (4) Validate. (5) Kiểm trùng. (6) Điểm null về 0 và chọn hạng theo điểm. (7) DAO tạo, trả mã.
- **Thay thế/lỗi:** Tên rỗng/>100, số không đúng 10 chữ số, địa chỉ >255 bị từ chối; trùng hoạt động báo tồn tại; trùng thùng rác hướng phục hồi thay tạo. `themKhachHangMoi` điền ngày hiện tại nếu thiếu.
- **Hậu điều kiện:** Có hồ sơ và hạng phù hợp nếu DAO thành công.
- **Quy tắc:** Service không ép mọi đầu vào điểm phải 0; không suy diễn người dùng được tự sửa điểm vì DTO có trường này.
- **Nghiệm thu:** Biên tên 100/101, địa chỉ 255/256; số đủ 10 nhưng có chữ bị chặn; số đã xóa yêu cầu khôi phục; điểm null tạo 0.
- **Nguồn:** [KhachHangService](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java).
- **Chưa xác minh:** Chống hai phiên tạo cùng số cần ràng buộc DB; các giới hạn UI có thể chặt hơn service.

## KH-03 — Sửa khách hàng

- **Tác nhân:** Nhân viên quản lý khách hàng.
- **Tiền điều kiện:** Mã dương và hồ sơ hoạt động tồn tại.
- **Dữ liệu:** Mã khách, họ tên, số điện thoại, địa chỉ trong DTO.
- **Luồng chính:** (1) Nạp hồ sơ. (2) Sửa thông tin. (3) Validate như KH-02. (4) Tra số điện thoại hoạt động. (5) Cho phép giữ số của chính khách; chặn nếu thuộc khách khác. (6) DAO cập nhật.
- **Thay thế/lỗi:** Hồ sơ không có, mã sai hoặc dữ liệu sai thì không cập nhật; lỗi DB được bọc thông báo dịch vụ.
- **Hậu điều kiện:** Thông tin hồ sơ thay đổi nếu thành công.
- **Quy tắc:** Service sửa chỉ kiểm trùng điện thoại khách hoạt động; khác tạo mới có kiểm cả thùng rác.
- **Nghiệm thu:** Giữ số hiện tại thành công; đổi sang số khách khác bị chặn; sửa khách đã xóa báo không tồn tại.
- **Nguồn:** [service khách](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java), [DAO khách](../../src/main/java/com/bakery/model/dao/khachhang/KhachHangDAO.java).
- **Chưa xác minh:** Xung đột số thuộc khách đã xóa và bảo vệ cập nhật đồng thời phải thử ràng buộc DB.

## KH-04 — Xóa mềm và phục hồi khách

- **Tác nhân:** Nhân viên quản lý khách có quyền tương ứng.
- **Tiền điều kiện:** Xóa cần khách hoạt động, mã khách và mã người xóa dương; phục hồi cần mã khách dương.
- **Dữ liệu:** Mã khách, người xóa; danh sách đã xóa.
- **Luồng chính:** (1) Chọn hồ sơ hoạt động và xóa mềm. (2) DAO lưu dấu xóa. (3) Xem thùng rác. (4) Chọn khôi phục; DAO bỏ dấu xóa.
- **Thay thế/lỗi:** Xóa mã không tồn tại bị service chặn; phục hồi không tìm thấy được DAO quyết định; mã sai báo lỗi.
- **Hậu điều kiện:** Khách chuyển giữa tập hoạt động và đã xóa; không có lời gọi xóa vật lý trong service này.
- **Quy tắc:** Tạo mới dùng lại điện thoại đã xóa bị chặn, phải phục hồi.
- **Nghiệm thu:** Xóa làm mất khỏi tra cứu hoạt động nhưng có trong thùng rác; phục hồi dùng lại đúng mã và giữ lịch sử đơn/điểm.
- **Nguồn:** [KhachHangService](../../src/main/java/com/bakery/services/khachhang/KhachHangService.java), [KhachHangDAO](../../src/main/java/com/bakery/model/dao/khachhang/KhachHangDAO.java).
- **Chưa xác minh:** Chặn xóa khách đang có đơn mở và xung đột điện thoại khi phục hồi chưa xác nhận.

## HV-01 — Tra cứu hạng thành viên

- **Tác nhân:** Nhân viên quản lý hội viên; service khách/thanh toán là tác nhân hệ thống.
- **Tiền điều kiện:** Có dữ liệu hạng.
- **Dữ liệu:** Mã hạng, tên, số điểm; tập hoạt động/đã xóa.
- **Luồng chính:** (1) Tải danh sách hoặc tra mã/tên. (2) Khi cần gán khách, tra hạng theo điểm. (3) Trả hạng phù hợp và phần trăm giảm.
- **Thay thế/lỗi:** Mã <=0 hoặc không tồn tại báo lỗi; điểm âm trả null; tìm tên không thấy tùy DAO trả null.
- **Hậu điều kiện:** Không thay đổi dữ liệu.
- **Quy tắc:** Procedure thanh toán chọn ngưỡng cao nhất <= điểm và chưa xóa; không được xem tên Đồng/Bạc/Vàng là hằng chính sách.
- **Nghiệm thu:** Điểm ngay dưới/đúng ngưỡng chọn đúng hạng; hạng đã xóa không được chọn; điểm âm trả null tại service.
- **Nguồn:** [HangThanhVienService](../../src/main/java/com/bakery/services/khachhang/HangThanhVienService.java), [DAO hạng](../../src/main/java/com/bakery/model/dao/khachhang/HangThanhVienDAO.java), [SQL chốt](../../database/05_procedures/proc_payment_uprannk.sql).
- **Chưa xác minh:** Khi có hai hạng cùng ngưỡng, thứ tự chọn không được quy định rõ trong procedure chỉ sắp theo điểm.

## HV-02 — Tạo và sửa chính sách hạng

- **Tác nhân:** Nhân viên quản lý hội viên/chính sách.
- **Tiền điều kiện:** Sửa cần mã hạng dương và tồn tại.
- **Dữ liệu:** Tên, điểm tối thiểu, phần trăm giảm.
- **Luồng chính:** (1) Nhập/chỉnh. (2) Trim tên. (3) Validate tên bắt buộc <=50, điểm >=0, giảm khác null trong 0–100. (4) Kiểm tên hoạt động trùng; tạo mới còn kiểm tên trong thùng rác. (5) Lưu hạng. (6) Đồng bộ hạng tất cả khách theo điểm.
- **Thay thế/lỗi:** Trùng tên chính bản ghi sửa được phép; trùng khách thể khác bị chặn; trùng thùng rác khi tạo hướng phục hồi; đồng bộ lỗi báo SQL exception sau thao tác lưu.
- **Hậu điều kiện:** Thành công chính sách và hạng khách được đồng bộ; lỗi đồng bộ có thể xuất hiện sau khi bản ghi hạng đã đổi.
- **Quy tắc:** Phần trăm lưu 0–100, lúc tính tiền đổi sang 0–1. Không thấy yêu cầu giảm phải tăng theo ngưỡng.
- **Nghiệm thu:** Giảm -1/101 bị chặn; 0/100 hợp lệ tại service; đổi ngưỡng làm khách chuyển đúng hạng; mô phỏng lỗi đồng bộ để xác định rollback thực tế.
- **Nguồn:** [HangThanhVienService](../../src/main/java/com/bakery/services/khachhang/HangThanhVienService.java), [DAO hạng](../../src/main/java/com/bakery/model/dao/khachhang/HangThanhVienDAO.java), [DAO đồng bộ khách](../../src/main/java/com/bakery/model/dao/khachhang/KhachHangDAO.java).
- **Chưa xác minh:** Tính nguyên tử của lưu hạng và đồng bộ; quy tắc tên trùng không phân biệt hoa/dấu và ngưỡng trùng cần kiểm DB.

## HV-03 — Xóa mềm và khôi phục hạng

- **Tác nhân:** Nhân viên quản lý hội viên.
- **Tiền điều kiện:** Mã hạng dương; xóa cần người xóa dương.
- **Dữ liệu:** Mã hạng, người xóa.
- **Luồng chính:** (1) Xóa mềm hạng hoặc chọn hạng trong thùng rác để phục hồi. (2) DAO thực hiện. (3) Đồng bộ toàn bộ hạng khách.
- **Thay thế/lỗi:** Mã sai bị chặn; lỗi đồng bộ báo lỗi; service không tự kiểm tồn tại trước xóa/khôi phục mà giao DAO.
- **Hậu điều kiện:** Hạng đổi trạng thái hoạt động và khách được phân hạng lại nếu toàn bộ thành công.
- **Quy tắc:** Hạng đã xóa không được procedure thanh toán chọn.
- **Nghiệm thu:** Xóa hạng hiện dùng làm khách về hạng còn phù hợp; phục hồi trả lại khách đủ điểm; lịch sử mua không biến mất.
- **Nguồn:** [HangThanhVienService](../../src/main/java/com/bakery/services/khachhang/HangThanhVienService.java), [HangThanhVienDAO](../../src/main/java/com/bakery/model/dao/khachhang/HangThanhVienDAO.java).
- **Chưa xác minh:** Khi không còn hạng nào phù hợp, giá trị hạng khách sau đồng bộ cần đối chiếu DAO/DB; không bảo đảm rollback chung.

## HV-04 — Cộng điểm và tự động thăng hạng khi chốt

- **Tác nhân:** Hệ thống thanh toán, kích hoạt bởi thu ngân.
- **Tiền điều kiện:** Hóa đơn liên kết đơn tồn tại; có mã khách nếu muốn cộng điểm.
- **Dữ liệu:** Mã hóa đơn, mã khách có thể null, số tiền cơ sở cộng điểm.
- **Luồng chính:** (1) Tìm đơn qua hóa đơn. (2) Khóa dòng đơn và đặt Hoàn thành. (3) Nếu có khách, tính `floor(tiền/10.000)`. (4) Khóa dòng khách, cộng dồn. (5) Chọn hạng hoạt động cao nhất đủ điểm. (6) Cập nhật hạng và commit.
- **Thay thế/lỗi:** Khách null bỏ cộng điểm; không có hạng phù hợp đặt mã hạng null; mọi lỗi procedure rollback và trả lỗi thanh toán.
- **Hậu điều kiện:** Điểm/hạng khách và trạng thái đơn trong procedure được lưu cùng transaction; không bao trùm việc tạo hóa đơn trước đó.
- **Quy tắc:** Bán ngay truyền tiền có thuế sau giảm; chốt đơn đặt trước truyền toàn bộ tiền có thuế trước trừ cọc và chưa giảm hạng.
- **Nghiệm thu:** 9.999 đồng cộng 0 điểm, 10.000 cộng 1; vượt ngưỡng lên hạng; hai thu ngân cộng điểm cùng khách không mất cập nhật; thử gọi lại cùng hóa đơn để kiểm nguy cơ cộng lặp.
- **Nguồn:** [PROC_THANHTOANVATHANGHANG](../../database/05_procedures/proc_payment_uprannk.sql), [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java).
- **Chưa xác minh:** Không thấy dấu đã cộng điểm/idempotency trong procedure; phải thử gọi lặp. Việc hoàn/hủy có trừ điểm không cần xác minh riêng.
