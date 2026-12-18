# Use case quản trị, nhân sự, xác thực, tài chính và báo cáo — tái dựng

Tài liệu tái dựng từ mã nguồn hiện tại; không phải đặc tả gốc. Mọi tiêu chí nghiệm thu dưới đây là đề xuất đối chiếu hành vi quan sát trong code, chưa phải kết quả chạy thử. Chưa kiểm thử Oracle, SMTP, JavaFX và file xuất. Đường dẫn nguồn tính từ gốc dự án. Quyền truy cập ghi theo tính năng/module, không mặc định toàn bộ người có tên vai trò được quyền thực hiện mọi CRUD.

## UC-A01 — Đăng nhập

- **Tác nhân:** Nhân viên có tài khoản.
- **Tiền điều kiện:** Ứng dụng ở màn hình đăng nhập; DB truy cập được.
- **Dữ liệu:** Tên đăng nhập, mật khẩu; trạng thái nhân viên/tài khoản; danh sách vai trò và quyền.
- **Luồng chính:** (1) Nhập thông tin, nhấn đăng nhập. (2) UI chặn rỗng và khóa form khi chạy tác vụ nền. (3) Service tìm nhân viên, kiểm tra trạng thái làm việc và tài khoản đều 1, so mật khẩu. (4) Đọc quyền hợp nhất, kiểm tra có vai trò hợp lệ. (5) Tạo AuthSession, thu hồi token cũ, lưu token mới. (6) Nếu cần đổi mật khẩu seed thì chuyển UC-A03; nếu nhiều vai trò thì UC-A02; cuối cùng điều hướng trang chủ.
- **Thay thế/lỗi:** Không có user hoặc sai mật khẩu dùng thông báo chung; ngừng làm/khóa tài khoản báo nguyên nhân; không có vai trò hợp lệ chặn; lưu token lỗi báo thử lại. UI mở lại form sau lỗi.
- **Hậu điều kiện:** Thành công có UserSession, SessionContext và token DB; lỗi không được xem như đã vào ứng dụng.
- **Quy tắc:** Quyền chức năng rỗng không tự chặn đăng nhập. Mật khẩu chưa BCrypt đánh dấu phải đổi. Chưa chứng minh rollback phiên bộ nhớ nếu lưu token thất bại.
- **Nghiệm thu:** Đối chiếu tài khoản đúng/sai/khóa/thôi việc; seed; không vai trò; mất DB khi lưu token; không được bỏ qua màn đổi mật khẩu bắt buộc.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/XacThucService.java` (`dangNhap`); `src/main/java/com/bakery/views/controllers/nhansu/DangNhapViewFXMLController.java` (`onDangNhap`).

## UC-A02 — Chọn vai trò và nhận quyền hoạt động

- **Tác nhân:** Nhân viên đa vai trò.
- **Tiền điều kiện:** Xác thực thành công, đã qua yêu cầu đổi mật khẩu đầu tiên nếu có.
- **Dữ liệu:** Danh sách mã/tên vai trò, mã vai trò hoạt động, CHUCNANG.MODULE, CAN_VIEW và quyền chi tiết.
- **Luồng chính:** (1) UI hiển thị chọn vai trò nếu có nhiều vai trò. (2) Lưu vai trò hoạt động vào SessionContext. (3) PhanQuyenService đọc quyền theo vai trò hiệu lực. (4) Tính tập tính năng và điều hướng trang chủ theo vai trò.
- **Thay thế/lỗi:** Một vai trò được chọn tự động; chưa có active role thì helper có thể dùng toàn bộ vai trò. Lỗi đọc module trả tập module rỗng và ghi stderr.
- **Hậu điều kiện:** Menu/tính năng và trang chủ được xác định theo context hiện tại.
- **Quy tắc:** Tổng quan/tài khoản cá nhân mặc định; module NHAN_SU cấp tính năng nhân sự và phân quyền; BAO_CAO cấp báo cáo. Tên chức năng POS được xét thêm để phân biệt theo dõi đơn với bán hàng. Quản lý/Admin có nhật ký, giới hạn đơn, khôi phục.
- **Nghiệm thu:** Một người có Thu ngân + Quản lý chọn từng vai trò; xác minh menu tương ứng. CAN_VIEW=0 không cấp module. Chưa xác minh mọi handler CRUD đều kiểm quyền độc lập.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/PhanQuyenService.java`; `src/main/java/com/bakery/utils/SessionContext.java`; controller đăng nhập ở UC-A01.

## UC-A03 — Đổi mật khẩu

- **Tác nhân:** Nhân viên đang đăng nhập hoặc được yêu cầu đổi mật khẩu seed.
- **Tiền điều kiện:** Có AuthSession; nhân viên vẫn đang làm việc.
- **Dữ liệu:** Mật khẩu hiện tại, mới, xác nhận; cờ doDangXuat.
- **Luồng chính:** (1) Nhập ba mật khẩu. (2) Service kiểm tra phiên, tính hợp lệ, mới trùng xác nhận. (3) Đọc nhân viên hiện tại; kiểm mật khẩu cũ và mới khác cũ. (4) Hash BCrypt, cập nhật DB. (5) Đổi thông thường đăng xuất; đổi bắt buộc có thể giữ phiên để tiếp tục điều hướng.
- **Thay thế/lỗi:** Sai cũ, xác nhận lệch, mới trùng cũ, nhân viên không còn làm hoặc cập nhật DB thất bại đều báo lỗi; nhân viên vô hiệu bị đăng xuất.
- **Hậu điều kiện:** DB lưu hash mới; phiên xử lý theo cờ truyền vào.
- **Quy tắc:** validatePassword trong service chỉ cấm rỗng/ký tự điều khiển, chưa có độ dài/phức tạp tối thiểu; không suy diễn chính sách mạnh hơn.
- **Nghiệm thu:** Tất cả nhánh trên; đăng nhập lại bằng mật khẩu mới; kiểm tra hash lưu và phiên sau đổi bắt buộc/thông thường.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/XacThucService.java` (`doiMatKhau`); `src/main/java/com/bakery/utils/PasswordUtils.java`.

## UC-A04 — Đăng ký nhân viên từ màn hình xác thực

- **Tác nhân:** Người thực hiện đăng ký nhân viên.
- **Tiền điều kiện:** Mở panel đăng ký; có danh sách vai trò đang hoạt động.
- **Dữ liệu:** Họ tên, điện thoại, username, mật khẩu, mã xác nhận quản lý, mã vai trò.
- **Luồng chính:** (1) Chọn vai trò và nhập dữ liệu. (2) Service kiểm tra họ tên/điện thoại/mã xác nhận không trống, điện thoại 9–15 ký tự, mã vai trò >0. (3) Chuẩn hóa username, kiểm mật khẩu và hash. (4) Thêm nhân viên trạng thái làm việc 1. (5) UI xóa form, về đăng nhập, báo mã nhân viên mới.
- **Thay thế/lỗi:** Chưa chọn vai trò, thiếu dữ liệu, vi phạm DB hoặc lỗi service hiển thị trên panel; mở lại nút thao tác.
- **Hậu điều kiện:** Thành công có bản ghi nhân viên/tài khoản qua DAO; không tự đăng nhập.
- **Quy tắc:** Code `dangKy` chỉ kiểm mã xác nhận không trống, không so với mã quản lý thật. Đây là thiếu sót cần xác nhận, không mô tả như phê duyệt đã thực thi.
- **Nghiệm thu:** Điện thoại 8/9/15/16 ký tự; mã xác nhận rỗng và bất kỳ không rỗng; username trùng; dữ liệu thành công được hash.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/XacThucService.java` (`dangKy`); controller đăng nhập (`onTaoTaiKhoan`).

## UC-A05 — Quên mật khẩu bằng OTP email

- **Tác nhân:** Người có tài khoản và email đăng ký.
- **Tiền điều kiện:** Chưa cần đăng nhập; DB và SMTP hoạt động.
- **Dữ liệu:** Username, email tra từ tài khoản, mã OTP, mật khẩu mới/xác nhận.
- **Luồng chính:** (1) Nhập username, yêu cầu OTP. (2) Service tìm tài khoản và email, thu hồi OTP cũ. (3) Sinh mã, lưu ACCOUNT_TOKEN với tiền tố OTP_, gửi email. (4) UI chuyển bước nhập OTP; kiểm tra dài 6 ký tự. (5) Service kiểm mã thuộc đúng tài khoản, chưa thu hồi và còn hạn. (6) Nhập mật khẩu mới/xác nhận. (7) Xác minh OTP lại, cập nhật hash, thu hồi OTP vừa dùng. (8) Trở lại đăng nhập, điền username.
- **Thay thế/lỗi:** Tài khoản không có/khóa, thiếu email, mã sai, sai tài khoản, hết hạn, xác nhận lệch, SMTP/DB lỗi; gửi lại quay về bước đầu và tạo OTP mới.
- **Hậu điều kiện:** Thành công đổi mật khẩu và OTP không dùng lại được; chưa tự tạo phiên đăng nhập.
- **Quy tắc:** UI nói 10 phút nhưng AccountTokenDTO kiểm theo LocalDate và expiresAt=ngày mai; chưa thấy logic phút trong conHieuLuc. Không coi 10 phút là bảo đảm. Chưa thấy giới hạn số lần thử OTP trong service đã đọc.
- **Nghiệm thu:** Mã đúng/sai/tài khoản khác, gửi lại, dùng lại, sau 10 phút, sang ngày hết hạn; SMTP lỗi sau lưu token; ghi nhận rõ kết quả thực tế thay vì mặc định thời hạn UI đúng.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/XacThucService.java` (`taoVaGuiOtp`, `xacMinhOtp`, `xacMinhOtpVaDoiMatKhau`); `src/main/java/com/bakery/model/dto/AccountTokenDTO.java`; controller đăng nhập.

## UC-A06 — Đăng xuất và thu hồi phiên

- **Tác nhân:** Nhân viên; watchdog tự động.
- **Tiền điều kiện:** Có token hoặc phiên bộ nhớ.
- **Dữ liệu:** tokenValue, isRevoked, expiresAt.
- **Luồng chính:** (1) Đăng xuất gọi revoke token DB. (2) Xóa UserSession và SessionContext. (3) Watchdog ở phiên khác kiểm token định kỳ 30 giây; token không hợp lệ thì xóa phiên, gọi callback UI và dừng watchdog.
- **Thay thế/lỗi:** Revoke lỗi được ghi stderr nhưng vẫn xóa bộ nhớ. Watchdog mất DB tự khởi động lại, không coi lỗi kết nối là kết quả token hợp lệ/không hợp lệ.
- **Hậu điều kiện:** Phiên hiện tại bị xóa; phiên cũ có token thu hồi được phát hiện ở lần kiểm tra tiếp theo nếu watchdog đang chạy.
- **Quy tắc:** Login thu hồi mọi token tài khoản trước tạo token mới. Hằng chú thích 12h khác code dùng ngày mai và còn hiệu lực hết expiresAt. SessionValidator riêng chỉ kiểm phiên != null.
- **Nghiệm thu:** Hai phiên cùng tài khoản; logout khi DB hoạt động/mất kết nối; hết hạn theo ngày; kiểm callback thực được khởi động trên từng dashboard (chưa xác minh toàn bộ).
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/XacThucService.java` (`dangXuat`); `src/main/java/com/bakery/services/SessionWatchdogService.java`; `src/main/java/com/bakery/utils/SessionValidator.java`.

## UC-H01 — Tra cứu nhân viên

- **Tác nhân:** Người có tính năng NHAN_SU.
- **Tiền điều kiện:** Đã đăng nhập và vào màn quản lý nhân viên.
- **Dữ liệu:** Từ khóa, trạng thái Tất cả/Đang làm việc/Đã thôi việc.
- **Luồng chính:** (1) Tải toàn bộ danh sách, sắp tăng mã. (2) Nhập từ khóa để lọc tên/điện thoại/username. (3) Áp bộ lọc trạng thái kết hợp từ khóa. (4) Làm mới xóa chọn và tải lại DB.
- **Thay thế/lỗi:** Rỗng xóa bảng và báo chưa có nhân viên; lỗi tải xóa bảng và hiển thị lỗi.
- **Hậu điều kiện:** Chỉ thay đổi dữ liệu trình bày.
- **Quy tắc:** Tên và username so chữ thường contains; không thấy chuẩn hóa bỏ dấu trong bộ lọc này. Trạng thái làm việc 1/0 tương ứng đang làm/thôi việc.
- **Nghiệm thu:** Từ khóa tên, username khác hoa thường, điện thoại, kết hợp trạng thái, rỗng, lỗi DB.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/nhansu/QuanLyNhanVienViewFXMLController.java` (`loadData`, `applyFilter`).

## UC-H02 — Thêm hoặc sửa nhân viên

- **Tác nhân:** Người được phép quản lý nhân viên.
- **Tiền điều kiện:** Mở danh sách; sửa cần có nhân viên được chọn.
- **Dữ liệu:** Họ tên, điện thoại, username, mật khẩu và thông tin/vai trò trên dialog.
- **Luồng chính:** (1) Mở dialog thêm hoặc sửa modal. (2) Điền thông tin; bắt buộc họ tên/điện thoại/username. (3) Thêm: hash mật khẩu nhập hoặc dùng seed 1 nếu trống. Sửa: trống giữ cũ, nhập mới thì hash. (4) Gọi service/DAO lưu. (5) Callback tải lại danh sách và thông báo.
- **Thay thế/lỗi:** Bỏ trống trường bắt buộc chặn tại dialog; hủy đóng dialog; DB lỗi báo lỗi. Chưa xác minh rollback mọi thay đổi hồ sơ/tài khoản/vai trò khi lỗi giữa chừng.
- **Hậu điều kiện:** Thành công có hồ sơ mới/đã cập nhật; hủy không yêu cầu lưu.
- **Quy tắc:** Seed chưa hash dẫn tới đổi mật khẩu khi đăng nhập. Không mặc định quy tắc điện thoại 9–15 của màn đăng ký được áp y hệt tại dialog quản trị.
- **Nghiệm thu:** Thêm mật khẩu trống/nhập mới; sửa mật khẩu trống/nhập mới; thiếu ba trường; username trùng; đóng hủy.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/nhansu/ThemNhanVienDialogController.java` (`onXacNhan`); `src/main/java/com/bakery/services/nhansu/NhanVienService.java`; `src/main/java/com/bakery/model/dao/nhansu/NhanVienDAO.java`.

## UC-H03 — Cho thôi việc hoặc khôi phục nhân viên

- **Tác nhân:** Người được quyền thao tác trạng thái nhân viên.
- **Tiền điều kiện:** Có nhân viên mục tiêu; cho thôi việc bắt đầu từ nhân viên đang làm; khôi phục dùng nhân viên đã thôi việc.
- **Dữ liệu:** Mã nhân viên mục tiêu và mã người thao tác từ UserSession.
- **Luồng chính:** (1) Chọn nhân viên và hành động trạng thái. (2) Xác nhận thôi việc tại luồng UI. (3) Service chuyển DAO: thôi việc đặt làm việc/tài khoản =0; khôi phục đặt cả hai =1. (4) Ghi audit theo DAO, cập nhật danh sách.
- **Thay thế/lỗi:** Không chọn không gọi thao tác; hủy xác nhận dừng; DB lỗi hiển thị lỗi. Vị trí UI khôi phục cần đối chiếu màn khôi phục, service có method không chứng minh nút nằm trên danh sách.
- **Hậu điều kiện:** Lịch sử giữ nguyên, trạng thái thay đổi; đăng nhập mới bị chặn khi thôi việc.
- **Quy tắc:** Đây là vô hiệu hóa mềm; service còn có xóa cứng nhưng không đồng nhất với thôi việc. Chưa xác minh bảo vệ tự khóa, quản trị cuối cùng và revoke token tức thời.
- **Nghiệm thu:** Thôi việc → không đăng nhập mới được → khôi phục → đăng nhập lại; lịch sử còn; audit có người thao tác; kiểm phiên đang chạy riêng.
- **Nguồn:** `src/main/java/com/bakery/services/nhansu/NhanVienService.java` (`thoiViec`, `khoiPhucNhanVien`); controller danh sách; `database/05_procedures/cud/proc_employee_cud.sql`.

## UC-P01 — Gán vai trò cho nhân viên

- **Tác nhân:** Người có tính năng PHAN_QUYEN_TAI_KHOAN.
- **Tiền điều kiện:** Ma trận đã tải danh sách nhân viên và vai trò.
- **Dữ liệu:** Các checkbox nhân viên × vai trò; tập mã vai trò được chọn cho từng nhân viên.
- **Luồng chính:** (1) Xem/tìm nhân viên trong ma trận. (2) Đánh dấu vai trò. (3) Nhấn lưu. (4) Tác vụ nền duyệt cachedNhanVien có dòng trong matrixMap, gom mã checkbox được chọn, gọi capNhatVaiTro. (5) Báo số nhân viên đã lưu.
- **Thay thế/lỗi:** Dòng không có trong ma trận bị bỏ qua; lỗi dừng vòng lặp và báo lỗi; refresh tải lại dữ liệu nền tảng.
- **Hậu điều kiện:** Các lần DAO thành công đã cập nhật quan hệ vai trò. Chưa chứng minh toàn bộ ma trận có một transaction chung.
- **Quy tắc:** Service chuyển danh sách vai trò thẳng DAO. Cần xác minh DAO có chặn danh sách rỗng, tự gỡ quyền quản trị và thu hồi phiên hay không.
- **Nghiệm thu:** Gán 1/nhiều/0 vai trò; tìm kiếm rồi lưu để xác nhận chỉ dòng còn trong ma trận được lưu; lỗi ở nhân viên thứ hai; đăng nhập lại kiểm quyền mới.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/nhansu/MaTranPhanQuyenViewFXMLController.java` (`onLuuPhanVaiTro`); `src/main/java/com/bakery/services/nhansu/NhanVienService.java` (`capNhatVaiTro`).

## UC-P02 — Cấu hình quyền chi tiết cho vai trò

- **Tác nhân:** Người có tính năng PHAN_QUYEN_VAI_TRO.
- **Tiền điều kiện:** Vai trò và danh sách chức năng đã tải.
- **Dữ liệu:** Vai trò; mỗi chức năng có canView/canAdd/canEdit/canDelete/canDownload.
- **Luồng chính:** (1) Chọn vai trò. (2) Chỉnh checkbox từng quyền hoặc cấp/thu hồi tất cả. (3) Lưu: khóa nút, snapshot danh sách, tác vụ nền gọi DAO cập nhật từng chức năng. (4) Báo thành công và mở nút.
- **Thay thế/lỗi:** Chưa chọn vai trò hoặc không có chức năng thì chặn; lỗi DB báo lỗi và mở lại nút; làm mới tải lại quyền vai trò.
- **Hậu điều kiện:** Các bản ghi quyền đã được ghi theo các lời gọi DAO thành công.
- **Quy tắc:** Cấp/thu hồi tất cả chỉnh cả năm cờ trên dữ liệu UI; cần nhấn lưu để ghi. Chưa chứng minh lưu nhiều chức năng nguyên tử hoặc quyền thay đổi áp ngay cho mọi phiên.
- **Nghiệm thu:** Lưu từng cờ; cấp tất cả/thu hồi tất cả rồi tải lại; lỗi ở giữa vòng lặp; CAN_VIEW=0 không được cấp module khi tính quyền.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/nhansu/PhanQuyenVaiTroViewFXMLController.java` (`onLuuPhanQuyen`); `src/main/java/com/bakery/model/dao/nhansu/PhanQuyenDAO.java`.

## UC-S01 — Mở ca thu ngân

- **Tác nhân:** Nhân viên có quyền POS/quản lý ca.
- **Tiền điều kiện:** Đăng nhập; đủ điều kiện mở ca tại DB.
- **Dữ liệu:** Mã nhân viên, máy POS, tiền đầu ca BigDecimal.
- **Luồng chính:** (1) Mở form ca. (2) Chọn POS, nhập tiền đầu ca. (3) Service kiểm POS không trống, tiền không null/âm. (4) DAO mở ca, trả mã ca. (5) Luồng trình bày cập nhật context ca.
- **Thay thế/lỗi:** POS thiếu, tiền âm/null chặn; xung đột ca/POS và lỗi DB cần theo procedure trả về, chưa chạy xác nhận.
- **Hậu điều kiện:** Ca được tạo khi DAO thành công; tiền đầu ca làm cơ sở đối soát.
- **Quy tắc:** Tiền bằng 0 hợp lệ ở service. Không suy diễn chính sách một ca mỗi người/mỗi POS nếu chưa kiểm tra procedure.
- **Nghiệm thu:** Tiền 0/dương/âm, thiếu POS, mở trùng; đối chiếu bản ghi ca và DOISOAT.
- **Nguồn:** `src/main/java/com/bakery/services/hethong/CaLamViecService.java` (`moCa`); `src/main/java/com/bakery/presenters/hethong/MoCaPresenter.java`; `database/05_procedures/proc_open_shift.sql`.

## UC-S02 — Đếm tiền và đóng ca đối soát

- **Tác nhân:** Thu ngân/người có quyền đóng ca.
- **Tiền điều kiện:** Có ca mục tiêu; service đã tải thông tin/tính cache lý tưởng trước tính chênh lệch.
- **Dữ liệu:** Mã ca/nhân viên, tiền đầu ca, thực đếm, lý do thiếu, lý tưởng nội bộ.
- **Luồng chính:** (1) Tải ca, POS và tiền đầu ca. (2) Tính lý tưởng từ DB. (3) Người dùng nhập thực đếm. (4) Chênh lệch = thực đếm − lý tưởng. (5) Nếu thiếu yêu cầu lý do. (6) Ghi đối soát, đóng ca DB, xóa ca context, reset cache.
- **Thay thế/lỗi:** Chưa tính cache ném RuntimeException; thiếu không lý do chặn; thừa không lý do vẫn được phép, service truyền lý do null; lỗi DAO cần kiểm tra trạng thái dở dang.
- **Hậu điều kiện:** Khi mọi lời gọi thành công có kết quả đối soát và ca đóng; không còn ca trong context.
- **Quy tắc:** Lý tưởng = đầu ca + hóa đơn tiền mặt chưa hủy + Thu chưa hủy − Chi chưa hủy. SQL tự đọc đầu ca, bỏ qua tham số deprecated. Nhận tiền mặt qua tên PTTT chứa TIỀN MẶT. Hàm SQL gặp lỗi trả 0. DTO doanhThu = lý tưởng − đầu ca, gồm ảnh hưởng thu/chi. Chú thích mọi chênh lệch phải có lý do khác logic chỉ thiếu; chưa chứng minh giao diện đối soát mù không lộ số trước lúc nhập.
- **Nghiệm thu:** Ca tổng hợp tiền mặt/chuyển khoản/hủy/thu/chi; thực đếm bằng/thiếu/thừa; thiếu trống lý do; lỗi sau ghi đối soát trước đóng ca.
- **Nguồn:** `src/main/java/com/bakery/services/hethong/DoiSoatService.java`; `database/03_functions/func_idealcash.sql`; `src/main/java/com/bakery/presenters/hethong/DoiSoatDongCaPresenter.java`.

## UC-S03 — Giám sát lịch sử ca

- **Tác nhân:** Người có quyền truy cập tab giám sát ca.
- **Tiền điều kiện:** Đăng nhập, truy cập được báo cáo/giám sát tương ứng.
- **Dữ liệu:** Danh sách ca và dữ liệu đối soát từ GiamSatCaDTO.
- **Luồng chính:** (1) Mở tab. (2) Service yêu cầu DAO lịch sử tối đa 200 ca gần nhất. (3) Presenter/controller trình bày danh sách để giám sát tiền mặt đóng ca.
- **Thay thế/lỗi:** Không dữ liệu hiển thị rỗng; lỗi DB theo luồng thông báo của view, chưa chạy UI xác minh.
- **Hậu điều kiện:** Không sửa dữ liệu.
- **Quy tắc:** Service chỉ đọc, không CUD. Không coi danh sách 200 là toàn bộ lịch sử hoặc chứng minh có phân trang.
- **Nghiệm thu:** Có 0/1/>200 ca; đối chiếu số dòng và thứ tự DAO; xác minh tiền thực đếm/chênh lệch khớp DOISOAT.
- **Nguồn:** `src/main/java/com/bakery/services/hethong/GiamSatCaService.java`; `src/main/java/com/bakery/model/dao/hethong/GiamSatCaDAO.java`; `src/main/java/com/bakery/presenters/hethong/GiamSatCaPresenter.java`.

## UC-F01 — Xem sổ quỹ và tổng thu chi

- **Tác nhân:** Người có quyền Thu chi/báo cáo tương ứng.
- **Tiền điều kiện:** Đăng nhập; biết phạm vi ca hoặc toàn bộ.
- **Dữ liệu:** Mã ca; giao dịch, loại, số tiền, trạng thái.
- **Luồng chính:** (1) Chọn/mở phạm vi sổ quỹ. (2) Service hethong tải theo ca hoặc tất cả. (3) Hiển thị giao dịch. (4) Cộng tổng Thu/Chi không hủy hoặc gọi aggregate DB theo ca.
- **Thay thế/lỗi:** DAO trả null được đổi thành danh sách rỗng trong hethong service; DB lỗi trả ngoại lệ cho giao diện.
- **Hậu điều kiện:** Chỉ đọc.
- **Quy tắc:** `hethong.SoQuyService` so trạng thái cancelled không phân biệt hoa thường; `baocao.SoQuyService` có biến thể so chính xác chuỗi. Aggregate DB dùng UPPER, ca 0 biểu thị tất cả. Phân loại Java vẫn so đúng Thu/Chi. Không trộn kết luận giữa các service cùng tên.
- **Nghiệm thu:** Phiếu active/cancelled/CANCELLED, ca riêng/toàn bộ, không dữ liệu; so tổng Java với aggregate DB.
- **Nguồn:** `src/main/java/com/bakery/services/hethong/SoQuyService.java`; `src/main/java/com/bakery/services/baocao/SoQuyService.java`; `src/main/java/com/bakery/model/dao/hethong/PhieuThuChiDAO.java`.

## UC-F02 — Lập phiếu thu hoặc chi

- **Tác nhân:** Nhân viên có quyền lập phiếu.
- **Tiền điều kiện:** Có nhân viên, loại thu chi đang hoạt động, ca theo ngữ cảnh UI.
- **Dữ liệu:** Mã loại, số tiền, nhân viên, ca, ghi chú; schema còn hỗ trợ liên kết hóa đơn/phiếu nhập tùy chọn.
- **Luồng chính:** (1) Tải loại hoạt động. (2) Chọn loại và nhập tiền/ghi chú. (3) Service dựng DTO, chuyển DAO tạo phiếu. (4) Tải lại sổ quỹ và số tổng.
- **Thay thế/lỗi:** Số tiền <=0 vi phạm CK_TC_SOTIEN; FK không hợp lệ hoặc trường bắt buộc thiếu gây lỗi DB. Chưa xác minh toàn bộ validation trước DAO ở từng controller.
- **Hậu điều kiện:** Phiếu active, ngày tạo mặc định timestamp hiện tại khi insert theo schema/DAO.
- **Quy tắc:** Số tiền NUMBER(15,2)>0; ghi chú tối đa 500; MANV/MALOAITHUCHI bắt buộc, MACA nullable ở schema. Không suy diễn schema bắt buộc ca dù UI có thể yêu cầu.
- **Nghiệm thu:** Thu/Chi hợp lệ, 0/âm, ghi chú quá dài, loại đã khóa, ca không tồn tại; đối chiếu ảnh hưởng đối soát.
- **Nguồn:** `src/main/java/com/bakery/services/hethong/SoQuyService.java` (`themGiaoDich`); `src/main/java/com/bakery/model/dao/hethong/PhieuThuChiDAO.java`; `database/01_tables/05_finance.sql`; `database/02_constraints/05_ck_finance.sql`.

## UC-F03 — Hủy phiếu thu chi

- **Tác nhân:** Người có quyền hủy phiếu.
- **Tiền điều kiện:** Có mã phiếu mục tiêu.
- **Dữ liệu:** Mã phiếu, lý do.
- **Luồng chính:** (1) Chọn phiếu và thao tác hủy. (2) Cung cấp lý do qua view. (3) Service gọi DAO huyPhieu. (4) DAO cập nhật TRANGTHAI=cancelled và ghi chú theo SQL. (5) Tải lại tổng, loại phiếu khỏi tính tiền.
- **Thay thế/lỗi:** DB lỗi báo ngoại lệ. Chưa xác minh bắt buộc lý do, chặn hủy lặp hoặc chặn phiếu tự sinh ở mọi controller; không mặc định các điều kiện này đã có.
- **Hậu điều kiện:** Phiếu vẫn tồn tại, đánh dấu hủy; tổng hợp SQL và đối soát không tính phiếu hủy.
- **Quy tắc:** Hủy không xóa vật lý. Phải phân biệt biến thể so trạng thái trong UC-F01.
- **Nghiệm thu:** Phiếu Thu/Chi, hủy lặp, mã không tồn tại, lý do trống; tổng trước/sau và lịch sử còn nguyên.
- **Nguồn:** `src/main/java/com/bakery/model/dao/hethong/PhieuThuChiDAO.java` (`huyPhieu`); service sổ quỹ; `database/03_functions/func_idealcash.sql`.

## UC-F04 — Cấu hình và khóa/mở loại thu chi

- **Tác nhân:** Người có quyền cấu hình loại thu chi.
- **Tiền điều kiện:** Truy cập tab cấu hình; sửa/khóa/mở khóa cần loại mục tiêu.
- **Dữ liệu:** Mã, tên, phân loại Thu/Chi; người xóa.
- **Luồng chính:** (1) Tải tất cả loại kể cả bị khóa. (2) Thêm hoặc sửa tên/phân loại và lưu; hoặc khóa bằng xóa mềm; hoặc mở khóa. (3) Refresh danh sách. (4) Khi lập phiếu mới chỉ tải loại đang hoạt động.
- **Thay thế/lỗi:** Không có bản ghi hoặc đã xóa khi khóa trả lỗi procedure; xung đột SERIALIZABLE ORA-08177 thông báo tải lại; lỗi khác rollback trong procedure.
- **Hậu điều kiện:** Thêm/sửa dữ liệu hoặc dấu THOIDIEMXOA/MANX được cập nhật; phiếu lịch sử vẫn tham chiếu loại.
- **Quy tắc:** Procedure sửa/xóa khóa hàng FOR UPDATE và commit riêng; xóa là soft delete. Chưa xác minh đổi phân loại có làm đổi ý nghĩa lịch sử phiếu hay bị chặn tại tầng khác.
- **Nghiệm thu:** Thêm/sửa/khóa/mở, loại bị khóa không hiện khi lập mới; lịch sử vẫn hiển thị; hai người sửa đồng thời; đổi phân loại đã có phiếu cần đối chiếu.
- **Nguồn:** `database/05_procedures/cud/proc_finance_cud.sql`; `src/main/java/com/bakery/model/dao/hethong/LoaiThuChiDAO.java`; `src/main/java/com/bakery/views/controllers/taichinh/QuanLyLoaiThuChiViewFXMLController.java`.

## UC-R01 — Xem thống kê kinh doanh theo kỳ

- **Tác nhân:** Người có tính năng BAO_CAO_KINH_DOANH.
- **Tiền điều kiện:** Mở màn báo cáo; DB có dữ liệu hoặc trả tập rỗng.
- **Dữ liệu:** Loại kỳ Ngày/Tuần/Tháng/Quý/Năm, ngày tham chiếu, năm biểu đồ.
- **Luồng chính:** (1) Mặc định kỳ Ngày. (2) Chọn loại kỳ/ngày. (3) Controller ánh xạ DAY/WEEK/MONTH/QUARTER/YEAR và giá trị tương ứng. (4) Tải doanh thu, giá vốn, tổng hóa đơn/khách, xu hướng/danh mục/top sản phẩm và giao dịch. (5) Chọn năm để xem biểu đồ 12 tháng.
- **Thay thế/lỗi:** Ngày tương lai bị cảnh báo; lỗi truy vấn hiển thị theo controller. Service chuẩn hóa một số map/list null thành rỗng, không bảo đảm mọi KPI lỗi trả 0.
- **Hậu điều kiện:** Dữ liệu hiển thị theo bộ lọc; không ghi doanh thu.
- **Quy tắc:** getDoanhThu cộng hóa đơn và đặt cọc; nhiều biểu đồ chỉ dùng hóa đơn. Một số truy vấn chưa lọc cancelled. Top5 toàn cục chỉ đơn Hoàn thành, có hàm Top5TheoKy riêng. Cần xác định method từng widget trước coi tất cả cùng kỳ/cùng định nghĩa.
- **Nghiệm thu:** Từng loại kỳ và biên tuần/tháng/quý/năm; ngày tương lai; hóa đơn hủy/đặt cọc; đối chiếu KPI và biểu đồ với SQL, giải thích mọi chênh lệch.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/baocao/BaoCaoViewFXMLController.java` (`setupFilters`, `refreshData`); `src/main/java/com/bakery/services/baocao/ThongKeService.java`; `src/main/java/com/bakery/model/dao/baocao/ThongKeDAO.java`.

## UC-R02 — Phân tích giá vốn và lợi nhuận sản phẩm

- **Tác nhân:** Người xem báo cáo kinh doanh.
- **Tiền điều kiện:** Chọn kỳ báo cáo; dữ liệu dòng đơn có giá vốn snapshot.
- **Dữ liệu:** Sản phẩm/danh mục, lượng bán, giá bán, giảm giá, DONGIAVON, kỳ.
- **Luồng chính:** (1) Vào tab lợi nhuận sản phẩm. (2) Tải theo kỳ. (3) DAO hợp nhất dòng thường và tùy chỉnh. (4) Tính doanh thu sau giảm giá, giá vốn, lợi nhuận và trình bày bảng; biểu đồ năm tải lợi nhuận theo tháng.
- **Thay thế/lỗi:** DONGIAVON null được NVL thành 0; thiếu dữ liệu trả bảng rỗng; lỗi tải báo theo controller.
- **Hậu điều kiện:** Báo cáo chỉ đọc.
- **Quy tắc:** Giá vốn = lượng × snapshot tại bán; lợi nhuận sản phẩm = lượng × (giá sau giảm − snapshot). Không phải lợi nhuận ròng. Truy vấn tháng join hóa đơn nhiều dòng có nguy cơ nhân bản SUM tiền hóa đơn; cần kiểm chứng trước tin con số.
- **Nghiệm thu:** Một sản phẩm nhiều dòng, nhiều sản phẩm một hóa đơn, thường/tùy chỉnh, giảm giá, snapshot null; thay giá vốn sản phẩm hiện tại không đổi báo cáo kỳ cũ nếu snapshot đủ.
- **Nguồn:** `src/main/java/com/bakery/model/dao/baocao/ThongKeDAO.java` (`getGiaVon`, `getLoiNhuanSanPham`, `getLoiNhuan12ThangTrongNam`); controller báo cáo.

## UC-R03 — Xem báo cáo tồn và cảnh báo nguyên liệu

- **Tác nhân:** Người xem báo cáo/kho có quyền tương ứng.
- **Tiền điều kiện:** Dữ liệu nhập/xuất/tồn nguyên liệu và mức an toàn; method service tồn tại nhưng đường vào UI từng báo cáo cần xác minh.
- **Dữ liệu:** Từ ngày, đến ngày; nhập/xuất, tồn tổng, mức an toàn.
- **Luồng chính:** (1) Yêu cầu kỳ tồn. (2) Tải tồn đầu, nhập kỳ, xuất kỳ, cuối theo nguyên liệu. (3) Tải tổng HET_HANG/SAP_HET/DU_HANG và tối đa 10 nguyên liệu dưới mức an toàn.
- **Thay thế/lỗi:** Danh sách rỗng/map mặc định 0 khi DAO trả null theo service; lỗi DB ném ngoại lệ.
- **Hậu điều kiện:** Không cập nhật tồn.
- **Quy tắc:** Hết khi tồn<=0; sắp hết khi >0 và <an toàn; đủ khi >=an toàn. Tồn=an toàn=0 có thể bị hai nhóm. SQL join nhiều dòng nhập/xuất và BETWEEN ngày cần kiểm chứng nhân bản tổng và biên cuối ngày.
- **Nghiệm thu:** Tồn âm/0/bằng ngưỡng/dưới ngưỡng; nhiều dòng nhập và xuất; giao dịch cuối ngày đến; kiểm tồn đầu+nhập−xuất=cuối.
- **Nguồn:** `src/main/java/com/bakery/services/baocao/ThongKeService.java` (`getBaoCaoTonKho`, `getTonKhoTongHop`, `getNguyenLieuSapHet`); DAO thống kê.

## UC-R04 — Xuất PDF/Excel báo cáo và lịch sử mua

- **Tác nhân:** Người được quyền xuất báo cáo; việc enforce CAN_DOWNLOAD từng nút chưa xác minh.
- **Tiền điều kiện:** Có kỳ báo cáo hợp lệ; JasperReports chạy được; thư mục đầu ra ghi được.
- **Dữ liệu:** Loại kỳ/ngày, dữ liệu doanh thu/giá vốn/giao dịch, mẫu Jasper; ảnh biểu đồ tùy PDF.
- **Luồng chính:** (1) Nhấn xuất PDF hoặc Excel kinh doanh. (2) Xác định kỳ và đường dẫn qua ReportPathUtils. (3) PDF chụp biểu đồ trên FX thread nếu có. (4) Tác vụ nền gọi JasperReportUtils fill/xuất .pdf hoặc .xlsx. (5) Thông báo vị trí file. Luồng riêng xuất PDF lịch sử mua lấy dữ liệu giao dịch và gọi hàm tương ứng.
- **Thay thế/lỗi:** Không ghi được file, thiếu mẫu, truy vấn hoặc Jasper lỗi hiển thị thông báo lỗi; chart stream nullable nên PDF có thể không có biểu đồ.
- **Hậu điều kiện:** Thành công tạo file ở đường dẫn báo; không thay dữ liệu kinh doanh.
- **Quy tắc:** Cần đối chiếu riêng mapping Tuần ở luồng lịch sử mua, không mặc định đồng nhất mọi export. Số xuất chịu cùng bất nhất công thức từ DAO ở UC-R01/R02.
- **Nghiệm thu:** PDF mở được, XLSX mở được; ký tự Việt, số tiền/kỳ/giao dịch khớp nguồn; có/không ảnh; thư mục không ghi được; mọi kỳ gồm Tuần; xác minh nút xuất với CAN_DOWNLOAD=0.
- **Nguồn:** `src/main/java/com/bakery/views/controllers/baocao/BaoCaoViewFXMLController.java` (`xuatBaoCaoJasper`, `onXuatLichSuMuaHang`); `src/main/java/com/bakery/utils/JasperReportUtils.java`; `src/main/java/com/bakery/utils/ReportPathUtils.java`; `src/main/resources/reports/bao_cao/bao_cao_kinh_doanh.jrxml`.

## Phạm vi chưa kết luận

Các package `hethong`, `taichinh`, `baocao` có lớp sổ quỹ/DAO trùng tên với hành vi khác nhau; cần giữ quan hệ import và FXML-controller khi triển khai lại. Tính nguyên tử transaction xuyên nhiều DAO, enforcement quyền ở từng thao tác, đồng bộ quyền phiên đang hoạt động, chống tự khóa quản trị, TTL OTP và độ chính xác tổng hợp báo cáo chưa được kiểm thử thực thi. Các mục nghiệm thu là backlog xác minh, không phải tuyên bố phần mềm đã đáp ứng.
