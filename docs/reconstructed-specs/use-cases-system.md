# Đặc tả use case: bếp và hệ thống

Tái dựng từ mã tĩnh tại commit nền trong [mục lục](README.md); tiêu chí là đề xuất kiểm chứng, chưa phải kết quả test. Không suy ra quyền backend từ việc ẩn một tab trên giao diện.

## UC-SYS-01 — Xem đơn dành cho bếp

- **Mục tiêu / tác nhân:** nhân viên bếp theo dõi đơn có bánh tùy chỉnh đang xử lý.
- **Tiền điều kiện:** người dùng vào được màn hình bếp; dữ liệu đơn và kết nối database có sẵn.
- **Đầu vào:** lựa chọn tab đơn bếp, thao tác làm mới của người dùng.
- **Luồng chính:** (1) Giao diện bếp khởi tạo các tab; (2) bật `bepMode` cho controller theo dõi đơn; (3) controller sử dụng luồng danh sách đơn tùy chỉnh chưa hoàn thành/hủy; (4) giao diện hiển thị để người dùng xem.
- **Thay thế / lỗi:** danh sách có thể trống; khi tải dữ liệu lỗi cần đối chiếu thông báo thực tế ở controller và DAO. Auto-refresh bị tắt trong controller bếp; người dùng làm mới thủ công.
- **Hậu điều kiện:** xem danh sách không tự thay đổi đơn. **Quy tắc:** mặc định tab xuất kho được chọn khi mở; tab cấu hình giới hạn bị loại khỏi giao diện nếu service nhận diện người dùng là thợ bếp.
- **Nghiệm thu đề xuất:** tạo các đơn tùy chỉnh ở các trạng thái khác nhau trong DB thử nghiệm; đối chiếu danh sách và nút làm mới. Kiểm tra riêng quyền server/DB; ẩn tab không chứng minh chặn ở mọi đường gọi.
- **Nguồn:** [BepViewFXMLController](../../src/main/java/com/bakery/views/controllers/bep/BepViewFXMLController.java), [TheoDoiDonService](../../src/main/java/com/bakery/services/banhang/TheoDoiDonService.java), [controller theo dõi](../../src/main/java/com/bakery/views/controllers/banhang/TheoDoiDonHangViewFXMLController.java).

## UC-SYS-02 — Cấu hình và kiểm tra năng lực nhận đơn

- **Mục tiêu / tác nhân:** người được phép cấu hình số bánh theo ngày; nghiệp vụ đặt đơn kiểm tra số suất còn lại khi đường gọi tương ứng được sử dụng.
- **Tiền điều kiện:** truy cập màn hình cấu hình; dữ liệu Oracle và hàm tính số suất hợp lệ.
- **Đầu vào:** ngày sản xuất, số bánh tối đa; khi kiểm tra là ngày nhận và số bánh muốn thêm.
- **Luồng chính:** (1) Người dùng xem các cấu hình gần đây; (2) nhập ngày và giới hạn; (3) service kiểm tra ngày khác null, giới hạn là số nguyên dương; (4) DAO lưu cấu hình. Khi kiểm tra năng lực, service lấy số suất còn lại từ DAO và so sánh với số bánh muốn thêm.
- **Thay thế / lỗi:** ngày null hoặc giới hạn không dương bị từ chối khi lưu. Không còn suất hoặc số bánh vượt suất còn lại phát sinh lỗi. Ngày kiểm tra null được service bỏ qua để xử lý ở tầng khác. Comment nói ngày lưu không được trong quá khứ, nhưng hàm service được đọc không kiểm tra điều này: cần kiểm tra UI/DB.
- **Hậu điều kiện:** lưu thành công làm thay đổi cấu hình; thao tác kiểm tra đơn thuần không tạo đơn.
- **Nghiệm thu đề xuất:** kiểm tra ngày null, giới hạn 0, giới hạn dương, đủ và thiếu suất; kiểm tra riêng ngày quá khứ và cạnh tranh giữa hai đơn đồng thời. Chưa khẳng định mọi luồng tạo đơn đều gọi kiểm tra này.
- **Nguồn:** [CauHinhGioiHanService](../../src/main/java/com/bakery/services/hethong/CauHinhGioiHanService.java), [DAO](../../src/main/java/com/bakery/model/dao/hethong/CauHinhGioiHanDAO.java), [controller](../../src/main/java/com/bakery/views/controllers/hethong/CauHinhGioiHanDonViewFXMLController.java).

## UC-SYS-03 — Xem lịch sử hệ thống

- **Mục tiêu / tác nhân:** quản lý tìm và xem hoạt động nhân viên.
- **Tiền điều kiện:** controller xác nhận quyền quản lý; database có dữ liệu hoặc trả danh sách trống.
- **Đầu vào:** nhóm chức năng, từ khóa; service còn nhận khoảng ngày.
- **Luồng chính:** (1) Controller kiểm tra quyền quản lý; (2) khởi tạo bộ lọc và bảng; (3) presenter tải dữ liệu; (4) service chuyển bộ lọc tới DAO; (5) giao diện hiển thị thời gian, người dùng, hành động, chi tiết và trạng thái.
- **Thay thế / lỗi:** không có kết quả hiển thị bảng trống. Service bắt exception từ DAO, ghi lỗi và trả danh sách trống, do đó không thể chỉ dựa trên bảng trống để kết luận chắc chắn không có hoạt động.
- **Hậu điều kiện:** không chỉnh sửa log trong luồng xem. **Quy tắc:** quyền quản lý được kiểm tra trong controller; cần xác minh thêm ở các lớp và DB nếu có yêu cầu bảo mật mạnh hơn.
- **Nghiệm thu đề xuất:** tài khoản quản lý lọc dữ liệu hiện có; tài khoản khác bị chặn trên giao diện; mô phỏng lỗi DB để quan sát khả năng phân biệt lỗi và không có dữ liệu.
- **Nguồn:** [controller](../../src/main/java/com/bakery/views/controllers/hethong/LichSuHeThongViewFXMLController.java), [service](../../src/main/java/com/bakery/services/hethong/HoatDongNhanVienService.java).

## UC-SYS-04 — Khôi phục / xóa vĩnh viễn dữ liệu đã xóa mềm

- **Mục tiêu / tác nhân:** người vận hành có quyền xử lý bản ghi đã xóa; ma trận quyền thực tế cần kiểm tra ở giao diện và DB.
- **Tiền điều kiện:** có bản ghi đã xóa mềm; dữ liệu được sao lưu thích hợp trước khi thử xóa vĩnh viễn.
- **Đầu vào:** loại đối tượng, bản ghi được chọn; hoặc yêu cầu xóa các bản ghi quá hạn.
- **Luồng chính khôi phục:** (1) Lọc và xem danh sách đã xóa; (2) chọn bản ghi; (3) service kiểm tra DTO, mã và tên bảng; (4) nếu là nhân viên, chuyển sang `NhanVienService`; các loại khác gọi DAO khôi phục và truyền mã người dùng hiện tại; (5) thông báo kết quả.
- **Luồng xóa:** service hỗ trợ xóa quá hạn với ngưỡng 120 ngày hoặc xóa trực tiếp bản ghi được chọn. Xóa trực tiếp từ chối loại `NHANVIEN`.
- **Thay thế / lỗi:** DTO thiếu thông tin bị từ chối; phục hồi nhân viên không thành công phát sinh lỗi; xóa trực tiếp không tìm thấy hoặc bản ghi chưa xóa mềm trả thông báo tương ứng. Khi không có user trong session, helper trả mã 0: cần kiểm tra DB và controller xử lý trường hợp này.
- **Hậu điều kiện:** khôi phục hoặc xóa tùy thao tác; xóa vĩnh viễn là thao tác không thể giả định có thể hoàn tác. Lưu ý ngưỡng 120 ngày chỉ áp dụng cho nhánh xóa quá hạn, không phải mọi cách xóa.
- **Nghiệm thu đề xuất:** dùng DB thử nghiệm để kiểm tra khôi phục từng loại, xóa quá hạn, từ chối xóa trực tiếp nhân viên, xử lý khóa ngoại và audit. Không chạy xóa dữ liệu thật để kiểm tra.
- **Nguồn:** [KhoiPhucDuLieuService](../../src/main/java/com/bakery/services/hethong/KhoiPhucDuLieuService.java), [DAO](../../src/main/java/com/bakery/model/dao/hethong/KhoiPhucDuLieuDAO.java), [controller](../../src/main/java/com/bakery/views/controllers/hethong/KhoiPhucDuLieuViewFXMLController.java).
