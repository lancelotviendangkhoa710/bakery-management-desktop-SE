# Dữ liệu mẫu cho 3K Bakery

`demo_seed.sql` bổ sung dữ liệu mẫu có nhãn `[DEMO]` vào schema đã cài của ứng dụng. Script tạo nhà cung cấp, nguyên liệu, phiếu nhập, công thức, sản phẩm, mẻ sản xuất, phiếu xuất, khách hàng, đơn đã thanh toán, hóa đơn, ca và đối soát. Đơn tùy chỉnh có lịch sản xuất; một sản phẩm hỏng có phiếu xuất tương ứng. Dữ liệu tài khoản và token không được tạo giả để làm đầy bảng.

Script không tạo hoặc thay đổi bảng, trigger hay procedure. Nó yêu cầu các danh mục mặc định và trigger của ứng dụng. Nhân viên, nguyên liệu, sản phẩm và khách hàng mới có hậu tố `[DEMO]`; số điện thoại chỉ là mã dữ liệu mẫu. Nhân viên mẫu không có tài khoản đăng nhập. Các sản phẩm mới sử dụng ảnh đã có trong ứng dụng.

Trong cơ sở dữ liệu mẫu đã khảo sát, tổng tồn của một số nguyên liệu cũ không khớp các lô nhập, và một số sản phẩm cũ chưa có công thức. Theo yêu cầu, script không điều chỉnh các dữ liệu cũ này; `demo_seed_verify.sql` báo cáo riêng chênh lệch tồn kho cũ. Trigger công thức của hệ thống tính lại giá và phiên bản các sản phẩm có công thức, nên script khóa sản phẩm cũ và khôi phục các trường đó trong cùng giao dịch.

## Chạy

Sao lưu cơ sở dữ liệu trước, đóng các giao dịch đang chờ và chạy bằng một phiên SQL*Plus riêng, đăng nhập vào đúng schema ứng dụng. File SQL phải được đọc dưới dạng UTF-8. Ví dụ với SQL*Plus trên Windows:

```powershell
$env:NLS_LANG = 'AMERICAN_AMERICA.AL32UTF8'
sqlplus /nolog
```

Trong SQL*Plus, kết nối vào schema ứng dụng bằng cách phù hợp với môi trường, rồi chạy từ thư mục gốc dự án:

```sql
@database/demo_seed.sql
@database/demo_seed_verify.sql
```

Script seed thực hiện một `COMMIT` sau khi kiểm tra dữ liệu mới và `ROLLBACK` khi gặp lỗi. Không chạy trong phiên có thay đổi khác chưa được commit. Chạy lại sẽ không tạo thêm dữ liệu nếu dấu mốc demo đã tồn tại và các danh mục demo chính đầy đủ; script sẽ dừng nếu phát hiện dấu mốc hoặc dữ liệu demo chính bị xung đột. Không dùng script này để khôi phục dữ liệu đã xóa một phần.

Kiểm tra sau khi chạy bao gồm tồn nguyên liệu theo lô, tồn thành phẩm theo mẻ, định lượng xuất theo công thức, giá vốn, hóa đơn, đối soát và phép so sánh tiếng Việt bằng `UNISTR`. Dữ liệu mẫu là giả lập; ngày và số liệu tài chính không đại diện cho giao dịch thực.
