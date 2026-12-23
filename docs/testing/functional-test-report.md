# Kết quả kiểm thử chức năng

## Thông tin chung

- Ngày kiểm thử: 24/12/2026
- Môi trường: Windows, Java 21, JavaFX 21, Oracle Database Free chạy trên Docker
- Tài khoản: vai trò Quản lý
- Dữ liệu: dữ liệu khởi tạo của dự án, đã chạy tập lệnh nâng cấp `order_checkout_upgrade.sql`. File nhập kho dùng khi kiểm thử nằm trong thư mục `data`.

## Tổng hợp TC_CN13 đến TC_CN24

| Số test case | Đạt | Không đạt |
|---|---|---|
| 12 | 10 | 2 |

Hai test case không đạt là TC_CN19 và TC_CN20. Nội dung TC_CN01 đến TC_CN12 do Huỳnh Châu Anh Khoa bổ sung.

## Bảng kết quả

| Mã | Dữ liệu nhập | Kết quả mong đợi | Kết quả thực tế | Đánh giá |
|---|---|---|---|---|
| TC_CN13 | Đầu ca 1.000.000 đ, một hóa đơn tiền mặt 3.255 đ, tiền đếm 1.003.255 đ | Chênh lệch bằng 0, cho đóng ca | Hệ thống tính 1.003.255 đ, chênh lệch 0 đ, đóng ca thành công | Đạt |
| TC_CN14 | Đầu ca 1.000.000 đ, tiền đếm 900.000 đ, để trống lý do | Nút Khóa sổ bị khóa | Hiện cảnh báo số tiền không khớp, nút Khóa sổ bị khóa | Đạt |
| TC_CN15 | Tiền lý tưởng 1.006.510 đ, tiền đếm 10.006.510 đ, không nhập lý do | Cho đóng ca, không lưu lý do | Đóng ca thành công với chênh lệch 9.000.000 đ, không yêu cầu lý do | Đạt |
| TC_CN16 | File JSON có một dòng số lượng 0 | Báo lỗi tại dòng, không cho lưu | Báo Dòng 1: Số lượng phải lớn hơn 0, không có nút lưu | Đạt |
| TC_CN17 | File CSV có lô hạn sử dụng 01/12/2026 | Báo lỗi quá hạn, không cho lưu | Báo Dòng 1: Hạn sử dụng 2026-12-01 đã quá hạn, không có nút lưu | Đạt |
| TC_CN18 | File JSON 3 lô: bột mì 10 kg, đường 8 kg, bơ lạt 5 kg | Tạo phiếu nhập 3 lô, cập nhật tồn và giá vốn, có phiếu chi Nhập hàng | Tồn thành 110, 88, 55 kg. Giá vốn 15.909,09 đ, 20.181,82 đ, 111.818,18 đ. Phiếu chi 576.000 đ | Đạt |
| TC_CN19 | Chọn Waffle Mật Ong là sản phẩm chưa có công thức | Báo cần thiết lập công thức | Chỉ báo Không đủ nguyên liệu, nút OK bị khóa | Không đạt |
| TC_CN20 | Cupcake Dâu Tây, số lượng 100.000, tối đa 2.200 | Từ chối, nêu nguyên liệu thiếu, lượng cần và lượng còn | Từ chối, chỉ báo số lượng tối đa 2.200 cái, không nêu nguyên liệu | Không đạt |
| TC_CN21 | Bột mì có lô hạn 01/06/2027 nhập trước và lô hạn 01/03/2027 nhập sau, làm 5 cupcake | Lô hết hạn trước được trừ trước | Lô hạn 01/03/2027 còn 0,75 kg, lô hạn 01/06/2027 giữ nguyên 9,75 kg | Đạt |
| TC_CN22 | Chưa mở ca, lập phiếu chi | Báo phải mở ca trước | Báo Chưa mở ca làm việc, không tạo phiếu | Đạt |
| TC_CN23 | Ca đang mở, số tiền 0 | Từ chối số tiền bằng 0 | Báo Số tiền không hợp lệ. Nhập số nguyên dương. Nội dung thông báo khác câu dự kiến | Đạt |
| TC_CN24 | Đơn đặt trước số 3 ở trạng thái Đang sản xuất | Không cho hủy | Không có nút Hủy đơn, hiện dòng Đơn đang SX, không thể hủy | Đạt |

## Lỗi ghi nhận

| Mã | Nguyên nhân theo mã nguồn | Hướng xử lý |
|---|---|---|
| TC_CN19 | `XuatKhoViewFXMLController` gọi thẳng DAO, không qua bước kiểm tra công thức trong `XuatSanXuatService`. Hàm `FUNC_SOLUONGKHADUNG` trả về 0 khi sản phẩm chưa có công thức. | Gọi qua Service và hiển thị thông báo chưa có công thức |
| TC_CN20 | Giao diện so số lượng với mức tối đa rồi dừng, nên thông báo chi tiết của thủ tục xuất kho không được hiển thị. | Liệt kê nguyên liệu thiếu kèm lượng cần và lượng còn |

## Điểm cần cải thiện

- Màn hình xem trước khi nhập kho từ file để trống tên nguyên liệu nếu file chỉ ghi mã.
- Giá bán được tính lại bằng hai lần giá vốn mỗi khi giá vốn nguyên liệu thay đổi, ghi đè giá bán đã đặt.
- Dữ liệu khởi tạo có tồn kho tổng nhưng không có lô tương ứng, nên lượng xuất theo lô có thể thiếu so với tồn hiển thị.
- TC_CN13 cho thấy hóa đơn tiền mặt chỉ được tính một lần. Rủi ro cộng trùng nêu trong báo cáo không còn xảy ra.

## Minh chứng

### TC_CN13

![TC_CN13_ketqua](images/TC_CN13_ketqua.png)

![TC_CN13_kiemtra](images/TC_CN13_kiemtra.png)

### TC_CN14

![TC_CN14](images/TC_CN14.png)

### TC_CN15

![TC_CN15_hoadon](images/TC_CN15_hoadon.png)

![TC_CN15_ketqua](images/TC_CN15_ketqua.png)

![TC_CN15_kiemtra](images/TC_CN15_kiemtra.png)

### TC_CN16

![TC_CN16](images/TC_CN16.png)

### TC_CN17

![TC_CN17](images/TC_CN17.png)

### TC_CN18

![TC_CN18_giavon](images/TC_CN18_giavon.png)

![TC_CN18_phieuchi](images/TC_CN18_phieuchi.png)

![TC_CN18_sau](images/TC_CN18_sau.png)

![TC_CN18_truoc](images/TC_CN18_truoc.png)

![TC_CN18_xemtruoc](images/TC_CN18_xemtruoc.png)

### TC_CN19

![TC_CN19](images/TC_CN19.png)

### TC_CN20

![TC_CN20](images/TC_CN20.png)

### TC_CN21

![TC_CN21](images/TC_CN21.png)

### TC_CN22

![TC_CN22](images/TC_CN22.png)

### TC_CN23

![TC_CN23](images/TC_CN23.png)

### TC_CN24

![TC_CN24](images/TC_CN24.png)

