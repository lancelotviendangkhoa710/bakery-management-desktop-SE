# Bộ đặc tả tái dựng từ mã nguồn — 3K Bakery

**Tính chất:** Tài liệu được tái dựng sau khi có mã nguồn, phục vụ hiểu hệ thống, đối chiếu và chuẩn bị báo cáo. Đây không phải bằng chứng rằng đặc tả đã tồn tại hoặc được phê duyệt trước khi lập trình.

**Mốc khảo sát:** commit `11ce6895fcd45f8f0e65694abae2d32e2bb66068` trên nhánh `main`. Kết luận dựa trên đọc tĩnh mã nguồn; chưa xác nhận toàn bộ hành vi bằng cách chạy ứng dụng hoặc kiểm tra cơ sở dữ liệu Oracle đã triển khai. Mã đã triển khai thực tế có thể khác mốc này.

## Cách đọc

1. [Kiến trúc và phạm vi](01-system.md): công nghệ, lớp xử lý, điểm tích hợp và giới hạn kiểm chứng.
2. [Bán hàng và khách hàng](02-sales.md).
3. [Kho và sản xuất](03-inventory.md).
4. [Quản trị, nhân sự và báo cáo](04-admin-reports.md).
5. [Kế hoạch kiểm chứng và câu hỏi mở](05-validation-plan.md).

## Đặc tả theo use case

- [Bán hàng và khách hàng](use-cases-sales.md)
- [Kho và sản xuất](use-cases-inventory.md)
- [Nhân sự, xác thực, tài chính và báo cáo](use-cases-admin.md)
- [Bếp và hệ thống](use-cases-system.md)

Mỗi mô tả là kết quả quan sát từ mã hoặc là câu hỏi cần xác minh; không mặc định các quy tắc suy luận là yêu cầu đã được khách hàng chấp thuận. Các đường dẫn mã là bằng chứng để truy ngược. Khi có khác biệt giữa tài liệu và hành vi đã được kiểm chứng, cần cập nhật tài liệu và nêu rõ phiên bản.

## Cách trình bày trung thực trong báo cáo

“Nhóm đã rà soát mã nguồn và tái dựng bộ đặc tả, gồm luồng chức năng, quy tắc nghiệp vụ, điều kiện biên và liên kết đến vị trí triển khai. Bộ này mô tả hiện trạng và có thể dùng làm nền cho cách làm spec-driven trong các thay đổi tiếp theo.”

Để thực sự áp dụng spec-driven cho thay đổi mới: mô tả yêu cầu và tiêu chí nghiệm thu trước, review với người liên quan, triển khai, kiểm thử theo tiêu chí và ghi nhận sai lệch.
