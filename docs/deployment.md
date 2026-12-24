# Triển khai 3K Bakery từ đầu

Hướng dẫn dựng CSDL Oracle trống và chạy ứng dụng trên một máy mới. Lệnh viết cho PowerShell, chạy tại thư mục gốc của repo.

## 1. Yêu cầu

- JDK 21, Apache Maven 3.8 trở lên
- Docker Desktop đang chạy, cổng 1521 còn trống
- Image Oracle đã kiểm chứng: `gvenzl/oracle-free:23-slim-faststart`

Nếu máy đã có container `bakery-oracle` chứa dữ liệu demo, **không làm lại các bước 2 và 3**; chỉ cần chạy `.\start-demo.ps1`.

## 2. Tạo container Oracle

Tự đặt mật khẩu quản trị, không ghi vào tệp trong repo.

```powershell
$env:ORACLE_PASSWORD = Read-Host 'Mat khau quan tri Oracle'
docker run -d --name bakery-oracle -p 1521:1521 -e ORACLE_PASSWORD `
  -v bakery-oracle-data:/opt/oracle/oradata `
  --health-cmd healthcheck.sh --health-interval 10s --health-timeout 5s --health-retries 30 `
  gvenzl/oracle-free:23-slim-faststart
docker inspect --format '{{.State.Health.Status}}' bakery-oracle
```

Lặp lại lệnh cuối tới khi hiện `healthy`. Phải giữ các tham số `--health-*` vì `start-demo.ps1` chờ trạng thái này.

## 3. Cài CSDL

Chép thư mục `database` vào container rồi chạy lần lượt. `NLS_LANG` giữ đúng tiếng Việt trong dữ liệu mẫu.

```powershell
docker cp database bakery-oracle:/tmp/database
docker exec -it -e NLS_LANG=.AL32UTF8 -w /tmp/database bakery-oracle sqlplus -L system@//localhost:1521/FREEPDB1 '@00_create_user.sql'
docker exec -it -e NLS_LANG=.AL32UTF8 -w /tmp/database bakery-oracle sqlplus -L BAKERY_MANAGER@//localhost:1521/FREEPDB1 '@install.sql'
docker exec -it -e NLS_LANG=.AL32UTF8 -w /tmp/database bakery-oracle sqlplus -L BAKERY_MANAGER@//localhost:1521/FREEPDB1 '@demo_seed.sql'
docker exec -it -e NLS_LANG=.AL32UTF8 -w /tmp/database bakery-oracle sqlplus -L BAKERY_MANAGER@//localhost:1521/FREEPDB1 '@demo_seed_verify.sql'
```

| Tệp | Tài khoản | Việc làm |
|---|---|---|
| `00_create_user.sql` | `system` | Hỏi mật khẩu mới rồi tạo `BAKERY_MANAGER` và cấp quyền |
| `install.sql` | `BAKERY_MANAGER` | Tạo bảng, ràng buộc, hàm, trigger, procedure, view và dữ liệu nền |
| `demo_seed.sql` | `BAKERY_MANAGER` | Thêm dữ liệu mẫu có nhãn `[DEMO]` |
| `demo_seed_verify.sql` | `BAKERY_MANAGER` | Kiểm tra dữ liệu mẫu, phải hiện dòng `PASS` |

Hai tệp `demo_seed` chạy xong vẫn ở trong SQL*Plus. Trước khi gõ `EXIT`, kiểm tra đối tượng lỗi:

```sql
SELECT OBJECT_NAME, OBJECT_TYPE FROM USER_OBJECTS WHERE STATUS = 'INVALID';
SELECT COUNT(*) FROM USER_TABLES;
```

Kết quả đúng: câu đầu `no rows selected`, câu sau trả về 40.

## 4. Cấu hình và chạy ứng dụng

```powershell
Copy-Item src/main/resources/application.properties.example src/main/resources/application.properties
```

Điền `db.url=jdbc:oracle:thin:@localhost:1521/FREEPDB1`, `db.user=BAKERY_MANAGER` và mật khẩu đã đặt ở bước 3, sau đó:

```powershell
.\start-demo.ps1
```

Đăng nhập bằng tài khoản mẫu trong mục `TAIKHOAN` của `database/script_insert_data.sql`, rồi đổi mật khẩu.

## 5. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `Chưa có container bakery-oracle` | Làm bước 2 và 3 |
| `ORA-01017` | Sai tài khoản hoặc mật khẩu; `system` và `BAKERY_MANAGER` có mật khẩu riêng |
| `ORA-01920` khi tạo user | `BAKERY_MANAGER` đã tồn tại, bỏ qua `00_create_user.sql` |
| Tiếng Việt bị lỗi | Thiếu `NLS_LANG`; cần cài lại vào schema trống |
| Báo cáo báo còn đơn cọc chưa đối soát | Dữ liệu nạp bằng `demo_seed.sql` cũ; xem `docs/deposit-reconciliation.md` |

## 6. Kết quả kiểm chứng

Ngày 23/12/2026, trên container trống dùng image ở mục 1 (Linux, chưa thử lại trên Windows):

- Bốn tệp SQL chạy hết không lỗi, 40 bảng, không có đối tượng `INVALID`.
- `mvn -B test` với hai nhóm test Oracle được bật: 90 test, 0 lỗi, 0 bỏ qua.
- Đăng nhập được bằng tài khoản mẫu.
