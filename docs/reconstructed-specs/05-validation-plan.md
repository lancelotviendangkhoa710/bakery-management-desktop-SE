# Kế hoạch đối chiếu đặc tả với hệ thống

Tài liệu này đề xuất các phép kiểm tra tiếp theo, **không báo cáo các phép kiểm tra đã được chạy**. Dùng Oracle và dữ liệu thử nghiệm riêng; không áp dụng thao tác hủy, thanh toán hay thay đổi nhân sự trên dữ liệu thật.

| ID | Tình huống | Kết quả cần đối chiếu | Bằng chứng ban đầu |
|---|---|---|---|
| VT-01 | Khởi động ứng dụng | Màn hình đăng nhập được mở | [App](../../src/main/java/com/bakery/main/App.java) |
| VT-02 | Đóng cửa sổ rồi từ chối xác nhận | Cửa sổ tiếp tục mở | [App](../../src/main/java/com/bakery/main/App.java) |
| VT-03 | Thanh toán trực tiếp khi chưa mở ca | Service từ chối thao tác và hiển thị thông báo phù hợp tại giao diện | [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java) |
| VT-04 | Thanh toán trực tiếp với tiền khách đưa thấp hơn số phải trả vượt ngưỡng cho phép | Từ chối trước khi tạo đơn | [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java) |
| VT-05 | Tạo đơn không truyền trạng thái nhưng có hoặc không có tiền cọc | Đối chiếu trạng thái được chọn và trạng thái lưu thực tế | [QuanLyDonHangService](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java) |
| VT-06 | Chuyển đơn đã hoàn thành sang trạng thái khác | Từ chối; không thay đổi dữ liệu | [QuanLyDonHangService](../../src/main/java/com/bakery/services/banhang/QuanLyDonHangService.java) |
| VT-07 | Hai thao tác đồng thời trên cùng một đơn | Kiểm tra khóa, kết quả cuối và thông báo ở cơ sở dữ liệu triển khai thực tế | [DonHangDAO](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java), [proc_change_status.sql](../../database/05_procedures/proc_change_status.sql) |
| VT-08 | Mô phỏng lỗi sau khi tạo đơn nhưng trước hoặc trong lúc tạo/chốt hóa đơn | Xác định chính xác dữ liệu còn lại; đánh giá khả năng xử lý dở dang | [ThanhToanService](../../src/main/java/com/bakery/services/banhang/ThanhToanService.java), [DonHangDAO](../../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java) |

## Các điểm cần xác nhận với nhóm / người dùng nghiệp vụ

1. Thuế 8,5% được đặt trong code có phải quy tắc được thống nhất cho mọi giao dịch hay chỉ phục vụ đồ án/demo?
2. Với đơn thanh toán trực tiếp, hành vi mong muốn khi tạo đơn thành công nhưng tạo hoặc chốt hóa đơn thất bại là gì? Luồng gọi hiện tại gồm nhiều bước DAO; không nên khẳng định toàn bộ luôn atomic khi chưa kiểm chứng transaction của SQL và môi trường thực tế.
3. Danh sách quyền thực tế, trường hợp ngoại lệ và cách cài mới schema Oracle có đúng với tài liệu nhóm đang sử dụng không?
4. Những màn hình, báo cáo và dữ liệu demo nào nằm trong phạm vi bảo vệ đồ án? Những phần nào từng thành viên trực tiếp thực hiện?
