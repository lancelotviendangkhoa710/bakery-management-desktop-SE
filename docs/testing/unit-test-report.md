# Kết quả kiểm thử đơn vị

| Thông tin | Giá trị |
|---|---|
| Ngày chạy | 24/12/2026 |
| Phiên bản mã nguồn | `ff67b2d` trên nhánh `main` |
| JDK | 21.0.12.1 Temurin |
| Maven | 3.9.16 |
| Lệnh chạy | `mvn -B clean test` |

## Tổng hợp

Chạy 97 test: 88 đạt, 0 không đạt, 9 bỏ qua.

| Lớp test | Số lượt chạy | Đạt | Không đạt | Bỏ qua |
|---|---|---|---|---|
| `DonHangDAOBindingTest` | 1 | 1 | 0 | 0 |
| `ThongKeDAOOracleTest` | 1 | 0 | 0 | 1 |
| `AccountTokenDTOTest` | 2 | 2 | 0 | 0 |
| `DonHangCheckoutOracleTest` | 8 | 0 | 0 | 8 |
| `QuanLyDonHangServiceTest` | 3 | 3 | 0 | 0 |
| `QuanLyDonHangValidationTest` | 1 | 1 | 0 | 0 |
| `ThanhToanServiceTest` | 4 | 4 | 0 | 0 |
| `TinhTienHoaDonTest` | 3 | 3 | 0 | 0 |
| `CongThucServiceTest` | 1 | 1 | 0 | 0 |
| `NhapKhoServiceTest` | 2 | 2 | 0 | 0 |
| `XacThucServiceValidationTest` | 16 | 16 | 0 | 0 |
| `CurrencyFormatterTest` | 19 | 19 | 0 | 0 |
| `OtpUtilsTest` | 14 | 14 | 0 | 0 |
| `PasswordUtilsTest` | 14 | 14 | 0 | 0 |
| `StringUtilTest` | 8 | 8 | 0 | 0 |
| Cộng | 97 | 88 | 0 | 9 |

## Đối chiếu với chương 5 của báo cáo

66 test đơn vị trong báo cáo thuộc 6 lớp dưới đây, tất cả đều đạt. `OtpUtilsTest` có 5 phương thức nhưng chạy 14 lượt do có một phương thức lặp lại 10 lần.

| Lớp test | Phương thức | Lượt chạy |
|---|---|---|
| `CurrencyFormatterTest` | 19 | 19 |
| `XacThucServiceValidationTest` | 16 | 16 |
| `PasswordUtilsTest` | 14 | 14 |
| `StringUtilTest` | 8 | 8 |
| `OtpUtilsTest` | 5 | 14 |
| `ThanhToanServiceTest` | 4 | 4 |
| Cộng | 66 | 75 |

## Test cần Oracle

9 test bị bỏ qua gồm 8 test trong `DonHangCheckoutOracleTest` và 1 test trong `ThongKeDAOOracleTest`. Các test này chỉ chạy khi có cấu hình cơ sở dữ liệu thử nghiệm riêng.

`DbQueryTest` được tách khỏi lượt chạy mặc định. Lớp này đã chạy riêng với Oracle ngày 23/12/2026 và đạt 1 trên 1 test.

## Ảnh chụp kết quả

![Kết quả chạy mvn test](unit-test.png)
