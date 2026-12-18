# Đặc tả hiện trạng: kiến trúc và phạm vi

> Tái dựng từ mã tại commit được ghi trong [README](README.md); chưa phải tài liệu yêu cầu được phê duyệt trước khi phát triển.

## SYS-01 — Mục tiêu và phạm vi

Ứng dụng desktop hỗ trợ vận hành tiệm bánh, bao gồm bán hàng, đơn đặt, khách hàng, nguyên liệu và kho, sản xuất, nhân sự, ca làm việc và báo cáo. Màn hình và thao tác có liên quan đến phân quyền nhân viên. Danh sách module trong mã gồm bán hàng, kho, nhân sự, báo cáo, khách hàng, nhà bếp, nhật ký và hệ thống.

**Bằng chứng:** [README](../../README.md), [SystemModule](../../src/main/java/com/bakery/model/enums/SystemModule.java). Danh sách module không tự chứng minh mọi thao tác của từng module đã hoàn chỉnh.

## SYS-02 — Công nghệ và cấu trúc

| Thành phần | Đặc tả hiện trạng | Bằng chứng |
|---|---|---|
| Runtime và giao diện | Java 21, JavaFX 21.0.7, FXML; ứng dụng desktop | [pom.xml](../../pom.xml), [App.java](../../src/main/java/com/bakery/main/App.java) |
| Tổ chức mã | Presenter, view/controller, service, DTO, DAO; thực tế từng tính năng có thể sử dụng các lớp khác nhau | [cấu trúc nguồn](../../src/main/java/com/bakery/) |
| Lưu trữ | Oracle qua JDBC; mã SQL còn chứa bảng, ràng buộc, thủ tục, trigger và hàm | [DBConnect](../../src/main/java/com/bakery/utils/DBConnect.java), [database](../../database/) |
| Báo cáo và trao đổi dữ liệu | Phụ thuộc JasperReports, Apache POI, Gson | [pom.xml](../../pom.xml) |

## SYS-03 — Luồng khởi động

**Tác nhân:** người dùng máy desktop. **Tiền điều kiện:** môi trường Java và cấu hình cần thiết đã sẵn sàng.

1. `App.main` gọi JavaFX `launch`; `App.start` tải `DangNhapView.fxml`.
2. Ứng dụng gắn stylesheet khi tìm thấy, thiết lập cửa sổ và hiển thị màn hình đăng nhập.
3. Khi yêu cầu đóng cửa sổ chính, ứng dụng hiển thị hộp thoại xác nhận; nếu không đồng ý thì ngăn đóng.

**Bằng chứng:** [App.java](../../src/main/java/com/bakery/main/App.java). Kết nối Oracle và khả năng vào các màn hình nghiệp vụ phụ thuộc cấu hình và trạng thái môi trường; chưa chạy kiểm chứng ở đây.

## SYS-04 — Luồng nghiệp vụ qua các lớp

```text
Người dùng → FXML / JavaFX controller ↔ Presenter (nếu chức năng sử dụng)
           → Service → DAO / JDBC → Oracle SQL, thủ tục hoặc trigger
           → kết quả được chuyển về giao diện
```

Luồng là mô hình tổng quát, không khẳng định mọi thao tác đều đi qua đủ tất cả lớp. Ví dụ tạo đơn trong [DonHangDAO](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java) gọi `PROC_TAODONHANG`; một số quy tắc và transaction nằm trong SQL thay vì toàn bộ trong Java. Vì vậy khi đối chiếu một nghiệp vụ cần đọc cả các lớp Java lẫn mã SQL tương ứng.

## SYS-05 — Cấu hình kết nối và vận hành

- `DBConnect` đọc `application.properties` trong resources và sử dụng JDBC; khi gặp lỗi kết nối, phương thức ghi lỗi và trả `null`. [Nguồn](../../src/main/java/com/bakery/utils/DBConnect.java).
- README lưu ý file cấu hình đang được Git theo dõi; không đưa thông tin đăng nhập thực vào commit. Code cũng có giá trị mặc định cho thông tin kết nối, cần đánh giá lại trước triển khai thật.
- Script demo được README mô tả là dành cho môi trường Oracle container **đã được khôi phục**, không phải bộ cài mới. README cũng ghi `database/install.sql` chưa được xác nhận là quy trình cài mới đầy đủ.

## SYS-06 — Giới hạn và câu hỏi mở

1. Chưa xác minh ứng dụng chạy thành công trên môi trường Oracle cụ thể hay toàn bộ script SQL tương ứng với cơ sở dữ liệu đang dùng.
2. Chưa xác minh toàn bộ màn hình, quyền, luồng ngoại lệ và hiệu năng bằng kiểm thử tương tác.
3. Thông số mặc định và quy tắc nghiệp vụ trong code mô tả hiện trạng, không chứng minh đã được chủ tiệm phê duyệt hoặc phù hợp mọi bối cảnh.
4. Các test hiện có chỉ chứng minh điều chúng kiểm tra nếu được chạy thành công trong môi trường đúng; việc tồn tại file test không tương đương test đã pass.

## SYS-07 — Tiêu chí đối chiếu kiến trúc

- **AC-SYS-01:** Khi khởi động bằng cấu hình hợp lệ, ứng dụng mở màn hình đăng nhập. *Cần kiểm chứng runtime.*
- **AC-SYS-02:** Yêu cầu đóng cửa sổ chính hiển thị xác nhận và có thể bị hủy. *Quan sát từ mã; cần kiểm chứng UI.*
- **AC-SYS-03:** Nếu kết nối Oracle thất bại, `DBConnect.getConnection()` xử lý `SQLException` hoặc `IOException` bằng cách ghi lỗi và trả `null`. *Quan sát từ mã; cần kiểm chứng ảnh hưởng tới từng màn hình.*
- **AC-SYS-04:** Với thay đổi nghiệp vụ, đối chiếu đường đi UI → service → DAO → SQL liên quan và viết kiểm thử cho hành vi mong đợi. *Đề xuất quy trình, không phải bằng chứng của quy trình đã có.*
