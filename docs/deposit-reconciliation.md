# Đối soát sổ thu và hoàn cọc

> **Cập nhật chế độ đồ án:** Báo cáo và Dashboard hiện tổng hợp
> `HOADON.TONGTIENTHANHTOAN` theo ngày xuất hóa đơn và ca, bỏ qua hóa đơn
> `CANCELLED`. Không yêu cầu đối soát cọc lịch sử để xem dữ liệu; không cộng
> riêng giao dịch thu/hoàn cọc vào doanh thu. Sổ quỹ tiếp tục hiển thị các phiếu
> thu chi đã có. Không cần chạy migration hay sửa dữ liệu để mở báo cáo.
>
> Phần dưới mô tả quy trình đối soát của phiên bản thu ròng trước đây, chỉ giữ
> để tham khảo khi cần kiểm tra chứng từ; không còn là điều kiện mở báo cáo.

Báo cáo thu ròng ghi nhận tiền theo ngày, giờ và ca thực thu hoặc thực hoàn:
cọc ngày 30/6 là +100.000; hoàn ngày 1/7 là -40.000. Hóa đơn chỉ cộng phần thu
còn lại. Các khoản chi vận hành không nằm trong chỉ tiêu này.

Sao lưu schema bằng Oracle Data Pump trước khi chạy migration. Giữ bản sao và
chứng từ đối soát; thử khôi phục trên schema thử nghiệm trước khi thay dữ liệu thật.
Migration tạo `GIAODICHCOCHOAN` rỗng, không tự dựng ngày hoặc phương thức cho cọc cũ.

## Tìm đơn cần đối soát

```sql
SELECT D.MADON, D.TIENDACOC, D.NGAYLAP
FROM DONDATHANG D
WHERE NVL(D.TIENDACOC, 0) > 0
AND NOT EXISTS (SELECT 1 FROM GIAODICHCOCHOAN G
                WHERE G.MADON = D.MADON AND G.LOAIGD = 'THU_COC');
```

Đối chiếu từng đơn với phiếu thu, phiếu chi, sao kê ngân hàng và người phụ trách.
`NGAYLAP` không chứng minh thời điểm thực thu. `GHICHU` chỉ giúp tìm chứng từ,
không đủ để tự động gán đơn. Đơn đã hủy vẫn cần cả số tiền thu ban đầu và số tiền
hoàn thực tế; giữ nguyên phần cọc không hoàn. Cần rà soát toàn bộ chứng từ hoàn
của các đơn lịch sử, kể cả đơn không còn số dư cọc.

## Ghi nhận đã được xác minh

Dùng bind variables có giá trị đã được người phụ trách xác nhận. Mỗi dòng cần
đúng mã đơn, thời điểm thực tế, ca, phương thức và nhân viên có chứng từ. Không
lấy ca đang mở thay ca lịch sử. Nếu thiếu bằng chứng, giữ đơn trong danh sách
chưa đối soát và chưa dùng báo cáo làm số liệu kết luận.

```sql
INSERT INTO GIAODICHCOCHOAN
    (MADON, THOIDIEM, MACA, MAPTTT, MANV, LOAIGD, SOTIEN)
VALUES (:MA_DON, :THOI_DIEM_THU, :CA_THU, :PTTT_THU, :NHAN_VIEN_THU,
        'THU_COC', :TIEN_THU);

-- Chỉ thêm nếu thực tế đã hoàn tiền; tiền hoàn có thể nhỏ hơn tiền thu.
INSERT INTO GIAODICHCOCHOAN
    (MADON, THOIDIEM, MACA, MAPTTT, MANV, LOAIGD, SOTIEN)
VALUES (:MA_DON, :THOI_DIEM_HOAN, :CA_HOAN, :PTTT_HOAN, :NHAN_VIEN_HOAN,
        'HOAN_COC', :TIEN_HOAN);
```

Kiểm tra số tiền thu trừ hoàn, đối chiếu riêng tiền mặt và ngân hàng rồi mới
`COMMIT`; sai thì `ROLLBACK`. Không tạo thêm phiếu thu/chi cho giao dịch đã có,
tránh cộng trùng két. Sổ hiện hỗ trợ một dòng thu và một dòng hoàn cho mỗi đơn;
nếu lịch sử có nhiều lần giao dịch, cần người quản trị xử lý mô hình dữ liệu
trước, không gộp khác ngày hoặc khác ca thành một dòng giả.

Ở phiên bản thu ròng cũ, báo cáo bị chặn toàn cục khi còn đơn có cọc nhưng thiếu dòng `THU_COC`, bởi chưa
biết giao dịch thiếu thuộc kỳ nào. Kiểm tra này không thay thế việc xác nhận đủ
chứng từ hoàn: người đối soát phải rà soát cả hai chiều trước khi bàn giao.

## Chạy kiểm tra Oracle

Trên schema Oracle thử nghiệm đã cài mới và có seed, đặt `BAKERY_TEST_DB_CONFIG`
trỏ tới file cục bộ chứa `db.url`, `db.user`, `db.password`, rồi chạy:

```powershell
mvn "-Dtest=ThongKeDAOOracleTest" test
```

Test hiện kiểm tra doanh thu theo hóa đơn, loại hóa đơn hủy và vẫn xem được khi
cọc lịch sử chưa đối soát. Test rollback toàn bộ fixture; không chạy trên schema kinh doanh. CI không có
biến này sẽ bỏ qua test Oracle và vẫn chạy unit tests.
