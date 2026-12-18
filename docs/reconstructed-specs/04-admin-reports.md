# Đặc tả tái dựng: xác thực, nhân sự, báo cáo và tài chính

Tài liệu này được suy ra từ mã Java/JavaFX và SQL hiện có, không phải đặc tả gốc hay bằng chứng mọi luồng đã chạy thành công. Đường dẫn tính từ thư mục dự án. Quy tắc quan sát được và các điểm cần xác nhận được ghi riêng; chưa kiểm thử với Oracle hay gửi email.

## 1. Tác nhân và phân quyền

Nhân viên có thể có nhiều vai trò; các tên vai trò được xử lý gồm Admin/Quản trị, Quản lý, Thu ngân, Thợ bếp, Thủ kho. Khi đăng nhập nhiều vai trò, giao diện yêu cầu chọn vai trò hoạt động. Thông tin xác thực ban đầu hợp nhất các vai trò, nhưng `PhanQuyenService` ưu tiên danh sách chỉ gồm vai trò hoạt động khi đọc quyền chức năng.

Nguồn quyền module là `CHUCNANG.MODULE` và `CAN_VIEW`; quyền module chuyển thành tập tính năng. Mọi người có Tổng quan và Tài khoản cá nhân. Module nhân sự mở Nhân sự, Phân quyền tài khoản, Phân quyền vai trò; module báo cáo mở Báo cáo kinh doanh. POS thực sự (kiểm tra tên chức năng chứa POS/Bán hàng/Lập hóa đơn/Bill/Cashier) mở thêm Quản lý ca và Thu chi. Quản lý/Admin có nhật ký, cấu hình giới hạn đơn và khôi phục dữ liệu. Không suy diễn rằng chỉ việc có tên vai trò đã cấp mọi quyền CRUD.

Trang chủ: quản lý/admin → `MainView.fxml`; thu ngân → `ThuNganDashboardView.fxml`; thợ bếp → `ThoBepDashboardView.fxml`; thủ kho → `ThuKhoDashboardView.fxml`; mặc định MainView. Việc chọn vai trò có ảnh hưởng các phép nhận diện vai trò này.

Nguồn: `src/main/java/com/bakery/services/nhansu/PhanQuyenService.java`, `src/main/java/com/bakery/services/nhansu/XacThucService.java`, `src/main/java/com/bakery/utils/SessionContext.java`.

## 2. Xác thực và vòng đời phiên

### Đăng nhập

1. Nhập tên đăng nhập và mật khẩu; giao diện chặn trường rỗng, cho bật/tắt hiển thị mật khẩu, khóa nút trong lúc tác vụ nền đang chạy.
2. Service chuẩn hóa/kiểm tra tên đăng nhập và mật khẩu, tìm nhân viên. Không tồn tại hoặc mật khẩu sai trả cùng thông báo thông tin đăng nhập không chính xác.
3. Chặn nhân viên ngừng làm việc (`TRANGTHAILAMVIEC != 1`), tài khoản khóa (`TRANGTHAITK != 1`) hoặc không có vai trò hợp lệ đang hoạt động.
4. So mật khẩu bằng `PasswordUtils.matches`. Mật khẩu lưu chưa có định dạng BCrypt được đánh dấu cần đổi mật khẩu lần đầu. Controller hiển thị dialog đổi bắt buộc trước điều hướng.
5. Tạo `AuthSession`, thu hồi toàn bộ token trước của tài khoản, tạo token mới trong `ACCOUNT_TOKEN`; thất bại lưu token báo lỗi. Lưu nhân viên/token trong bộ nhớ `UserSession`.
6. Chọn vai trò nếu cần rồi điều hướng trang chủ. Quyền rỗng không tự chặn đăng nhập; truy cập module được đánh giá riêng.

Đăng xuất thu hồi token (lỗi thu hồi được ghi stderr), xóa `UserSession` và `SessionContext`. Watchdog kiểm tra token sau 30 giây và mỗi 30 giây; token mất/thu hồi/hết hạn dẫn đến xóa phiên và callback giao diện. Lỗi DB làm scheduled service thử lại. `SessionValidator.isSessionValid` riêng chỉ xét phiên bộ nhớ khác null, không tự đọc DB.

Nguồn: `src/main/java/com/bakery/views/controllers/nhansu/DangNhapViewFXMLController.java`, `src/main/java/com/bakery/services/nhansu/XacThucService.java`, `src/main/java/com/bakery/services/SessionWatchdogService.java`, `src/main/java/com/bakery/utils/SessionValidator.java`.

### Đăng ký, đổi mật khẩu, khôi phục

Đăng ký nhập họ tên, điện thoại, username, mật khẩu, vai trò, mã xác nhận quản lý. Service yêu cầu họ tên/điện thoại/mã xác nhận không trống, điện thoại dài 9–15 ký tự, mã vai trò > 0; hash mật khẩu trước thêm nhân viên. Trong phương thức `dangKy` đã đọc, mã quản lý chỉ được kiểm tra không trống, không có phép đối chiếu giá trị: đây là hành vi hiện tại cần xác nhận, không phải cơ chế phê duyệt đáng tin cậy.

Đổi mật khẩu yêu cầu phiên, kiểm tra mật khẩu hiện tại đúng, mới và xác nhận trùng, mật khẩu mới khác cũ; lưu BCrypt. Luồng thông thường đăng xuất sau đổi, luồng đổi bắt buộc lần đầu có thể giữ phiên. Bộ kiểm tra mật khẩu service hiện chỉ cấm rỗng và ký tự điều khiển; không thấy yêu cầu độ dài/phức tạp trong hàm này.

Quên mật khẩu: username → tìm tài khoản/email → thu hồi OTP cũ → sinh mã, lưu token có tiền tố `OTP_` → gửi email → nhập OTP 6 ký tự → xác minh → nhập và xác nhận mật khẩu mới → xác minh OTP lần nữa, lưu hash, thu hồi OTP vừa dùng. Thiếu email yêu cầu liên hệ quản lý. Cập nhật email cá nhân đòi phiên và regex email hợp lệ, sau đó đồng bộ UserSession.

**Sai khác cần xác nhận:** chú thích session ghi 12h nhưng code dùng `LocalDate.now().plusDays(1)`; DTO hợp lệ đến hết ngày expiresAt. UI nói OTP 10 phút nhưng `AccountTokenDTO.conHieuLuc()` chỉ kiểm tra ngày và cờ thu hồi, không kiểm tra phút/issuedAt. Không được mô tả chính xác TTL 12 giờ hoặc OTP 10 phút như bảo đảm đã thực thi.

Nguồn bổ sung: `src/main/java/com/bakery/model/dto/AccountTokenDTO.java`, `src/main/java/com/bakery/utils/PasswordUtils.java`.

## 3. Quản lý nhân viên

Danh sách tải toàn bộ nhân viên, sắp theo mã, tìm kiếm tức thời theo họ tên, điện thoại hoặc username; lọc Tất cả/Đang làm việc/Đã thôi việc. Làm mới xóa chọn và tải lại. Không có dữ liệu hiển thị thông báo; lỗi tải xóa bảng và hiển thị lỗi.

Thêm/sửa dùng dialog modal `ThemNhanVienDialog.fxml`. Bắt buộc họ tên, điện thoại, username. Khi thêm, mật khẩu nhập được hash; để trống sử dụng giá trị seed `1` và vì vậy luồng đăng nhập sẽ yêu cầu đổi. Khi sửa, mật khẩu trống giữ mật khẩu cũ; nhập mới thì hash. Lưu thành công gọi callback tải lại danh sách.

Cho thôi việc là soft state: đặt trạng thái làm việc = 0 và tài khoản = 0, giữ lịch sử và truyền mã người thao tác cho DAO ghi audit. Khôi phục bật cả hai về 1, có audit. Service còn cung cấp xóa cứng và cập nhật danh sách vai trò; sự tồn tại method không chứng minh nút xóa cứng nằm ngay màn hình danh sách. Chưa xác minh đầy đủ điều kiện chống tự khóa, khóa quản trị viên cuối cùng hoặc thu hồi token ngay khi thôi việc.

Nguồn: `src/main/java/com/bakery/views/controllers/nhansu/QuanLyNhanVienViewFXMLController.java`, `src/main/java/com/bakery/views/controllers/nhansu/ThemNhanVienDialogController.java`, `src/main/java/com/bakery/services/nhansu/NhanVienService.java`, `src/main/java/com/bakery/model/dao/nhansu/NhanVienDAO.java`, `database/05_procedures/cud/proc_employee_cud.sql`, `database/01_tables/01_employee_customer.sql`.

## 4. Ca làm việc và đối soát

Mở ca nhận nhân viên, máy POS, tiền đầu ca. Service chặn POS rỗng và tiền null/âm; chuyển DAO mở ca. Đối soát đọc ca hiện tại và tiền khai báo đầu ca, cache tiền mặt lý tưởng trước khi tính chênh lệch. Công thức SQL:

`Tiền lý tưởng = tiền đầu ca + tổng hóa đơn tiền mặt chưa hủy + phiếu Thu chưa hủy − phiếu Chi chưa hủy`.

Hóa đơn tiền mặt được nhận diện bằng tên phương thức thanh toán chứa “TIỀN MẶT”; tham số tiền đầu ca truyền vào hàm được giữ tương thích nhưng SQL tự đọc `DOISOAT`. Hàm bắt mọi lỗi và trả 0, có nguy cơ che lỗi tính toán.

Chênh lệch = thực đếm − lý tưởng. Service chỉ bắt buộc lý do khi thiếu tiền, thừa tiền không yêu cầu và lý do được truyền null. Chú thích cũ nói mọi chênh lệch cần lý do nhưng không khớp code chạy. Đóng ca gọi DAO ghi đối soát, DAO đóng ca, xóa ca trong session rồi reset cache. Chưa chứng minh các bước này nằm cùng transaction. Trường “doanh thu” trong DTO đối soát được tính lý tưởng trừ tiền đầu ca, do đó bao gồm ảnh hưởng thu/chi, không thuần doanh số bán.

Nguồn: `src/main/java/com/bakery/services/hethong/CaLamViecService.java`, `src/main/java/com/bakery/services/hethong/DoiSoatService.java`, `database/03_functions/func_idealcash.sql`, `src/main/java/com/bakery/presenters/hethong/DoiSoatDongCaPresenter.java`.

## 5. Sổ quỹ và loại thu chi

`SoQuyService` lấy giao dịch theo mã ca, tạo phiếu với ca/nhân viên/loại/số tiền/ghi chú, hủy phiếu với lý do. Tổng thu/chi phía Java cộng số tiền theo `phanLoai` chính xác “Thu”/“Chi”, loại bản ghi trạng thái chính xác `cancelled`. Danh sách loại đang hoạt động dùng lập phiếu; danh sách tất cả gồm đã khóa dùng cấu hình; có thêm, sửa, khóa/xóa mềm, mở khóa.

Mô hình `PHIEUTHUCHI`: mã, ngày tạo mặc định hiện tại, loại bắt buộc, số tiền bắt buộc > 0, nhân viên bắt buộc, liên kết hóa đơn/phiếu nhập/ca tùy chọn ở schema, ghi chú tối đa 500 ký tự, trạng thái mặc định active. `LOAITHUCHI` có tên/phân loại và dấu xóa `THOIDIEMXOA`, người xóa `MANX`. Procedure thêm/sửa/xóa có commit/rollback riêng; sửa/xóa dùng SERIALIZABLE và khóa hàng, thông báo tải lại nếu xung đột ORA-08177. Xóa loại là cập nhật dấu xóa, không xóa vật lý.

Có hai bộ DAO/DTO cùng tên ở package `hethong` và `taichinh`; SoQuyService dùng bộ `hethong`. Cần lần theo controller tương ứng trước khi hợp nhất hành vi của hai bộ. Không suy diễn mọi phiếu đều phản ánh tiền mặt từ schema; hàm đối soát hiện cộng tất cả phiếu trong ca.

Nguồn: `src/main/java/com/bakery/services/baocao/SoQuyService.java`, `src/main/java/com/bakery/model/dao/hethong/PhieuThuChiDAO.java`, `src/main/java/com/bakery/model/dao/hethong/LoaiThuChiDAO.java`, `database/01_tables/05_finance.sql`, `database/02_constraints/05_ck_finance.sql`, `database/05_procedures/cud/proc_finance_cud.sql`.

## 6. Báo cáo kinh doanh

Màn hình có các tab thống kê kinh doanh, sổ quỹ thu chi, giám sát ca, quản lý loại và lợi nhuận sản phẩm. Bộ lọc kỳ Ngày/Tuần/Tháng/Quý/Năm, mặc định Ngày; ngày tương lai bị cảnh báo. Định dạng truy vấn ngày dd/MM/yyyy, tháng MM/yyyy, quý Q/yyyy và năm yyyy. Có biểu đồ doanh thu tháng theo năm, lợi nhuận tháng theo năm, phân bổ doanh thu danh mục, xu hướng, top bán chạy; bảng giao dịch và lợi nhuận sản phẩm.

Service cung cấp doanh thu, giá vốn, tổng hóa đơn, khách tích điểm, chi tiết giao dịch; báo cáo tồn nguyên liệu đầu/nhập/xuất/cuối kỳ; tổng hợp hết hàng/sắp hết/đủ hàng; tối đa 10 nguyên liệu dưới mức an toàn. Ngưỡng SQL: tồn <= 0 hết hàng; tồn > 0 và < an toàn sắp hết; tồn >= an toàn đủ hàng. Với mức an toàn 0 cần kiểm tra khả năng phân loại chồng lấn tại tồn 0.

Giá vốn dùng snapshot `CTDONHANG.DONGIAVON`, không dùng giá vốn sản phẩm hiện tại. Báo cáo lợi nhuận theo sản phẩm hợp nhất dòng thường và tùy chỉnh, tính doanh thu sau phần trăm giảm giá, giá vốn = lượng × snapshot và lợi nhuận = doanh thu − giá vốn. Không gọi đây là lợi nhuận ròng vì chưa thấy trừ mọi chi phí vận hành.

Xuất báo cáo kinh doanh PDF hoặc Excel .xlsx qua JasperReports, dùng đường dẫn `ReportPathUtils`, chạy tác vụ nền và báo vị trí file khi thành công/lỗi khi thất bại. PDF có thể nhúng ảnh snapshot biểu đồ; có xuất PDF lịch sử mua hàng. Mẫu chính: `src/main/resources/reports/bao_cao/bao_cao_kinh_doanh.jrxml`.

### Khác biệt công thức cần đối chiếu trước nghiệm thu

- `getDoanhThuHomNay`, `getTongSoDonHomNay` và nhiều truy vấn xu hướng tổng trực tiếp HOADON, chưa lọc cancelled trong SQL đã đọc. Không khẳng định các KPI đều đã loại hủy.
- `getDoanhThu` cộng tiền hóa đơn và tiền đặt cọc đơn; trong khi các biểu đồ khác chỉ cộng hóa đơn. Cần xác nhận định nghĩa doanh thu và xử lý đặt cọc để tránh so sánh các số không cùng cơ sở.
- Top 5 toàn cục lọc đơn Hoàn thành, không nhận tham số kỳ; DAO cũng có hàm Top5TheoKy. Cần đối chiếu từng biểu đồ với method thực gọi khi đổi bộ lọc.
- Báo cáo lợi nhuận tháng join hóa đơn với dòng đơn rồi SUM tiền hóa đơn; cần kiểm tra dữ liệu hóa đơn có nhiều dòng để phát hiện nhân bản tổng doanh thu.
- Báo cáo tồn join dòng nhập và xuất: cần dữ liệu nhiều dòng hai phía để xác nhận không nhân bản SUM. Các biên BETWEEN dùng ngày cần kiểm tra với timestamp trong ngày cuối kỳ.

Nguồn: `src/main/java/com/bakery/views/controllers/baocao/BaoCaoViewFXMLController.java`, `src/main/java/com/bakery/services/baocao/ThongKeService.java`, `src/main/java/com/bakery/model/dao/baocao/ThongKeDAO.java`, `src/main/java/com/bakery/utils/JasperReportUtils.java`, `src/main/java/com/bakery/utils/ReportPathUtils.java`.

## 7. Ca kiểm chứng đề xuất

1. Đăng nhập sai, tài khoản khóa/thôi việc, không vai trò hợp lệ; đăng nhập mật khẩu seed và đổi bắt buộc; người nhiều vai trò đổi vai trò và kiểm tra menu.
2. Đăng nhập cùng tài khoản trên hai phiên, kiểm tra thu hồi phiên cũ trong chu kỳ watchdog; kiểm tra qua ngày hết hạn.
3. OTP sai, dùng lại, gửi lại, sau 10 phút và sang ngày mới; xác minh rõ sai khác TTL.
4. Thêm nhân viên mật khẩu trống/nhập mới; sửa mật khẩu trống; thôi việc và khôi phục bảo toàn lịch sử.
5. Ca có tiền đầu ca, hóa đơn tiền mặt/chuyển khoản/hủy, thu/chi/hủy; kiểm công thức; thiếu không lý do bị chặn, thừa không lý do được phép theo code.
6. Kỳ có hóa đơn nhiều dòng, đặt cọc, đơn hủy, sản phẩm tùy chỉnh và giá vốn thay đổi; đối chiếu KPI, biểu đồ, PDF/Excel với SQL chi tiết.
7. Kho có nhiều dòng nhập/xuất và giao dịch cuối ngày; đối chiếu tồn đầu + nhập − xuất = cuối.

Đây là danh sách kiểm chứng cần thực hiện, không phải kết quả test đã chạy.
