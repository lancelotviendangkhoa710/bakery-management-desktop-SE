# Sơ đồ lớp thực thể

Tên lớp, thuộc tính và khóa lấy theo 40 lệnh `CREATE TABLE` trong `database/01_tables`. Khi đổi bảng, sửa tệp `.puml` tương ứng rồi xuất lại ảnh.

| Sơ đồ | Số lớp | Mã nguồn | Ảnh |
|---|---|---|---|
| Tổng quan, đủ quan hệ | 40 | [puml](class/thuc-the-tong-quan.puml) | [png](class/thuc-the-tong-quan.png) |
| Nhân sự và phân quyền | 9 | [puml](class/thuc-the-nhan-su.puml) | [png](class/thuc-the-nhan-su.png) |
| Sản phẩm và công thức | 9 | [puml](class/thuc-the-san-pham.puml) | [png](class/thuc-the-san-pham.png) |
| Kho và sản xuất | 8 | [puml](class/thuc-the-kho.puml) | [png](class/thuc-the-kho.png) |
| Khách hàng và đơn hàng | 8 | [puml](class/thuc-the-ban-hang.puml) | [png](class/thuc-the-ban-hang.png) |
| Tài chính và đối soát | 6 | [puml](class/thuc-the-tai-chinh.puml) | [png](class/thuc-the-tai-chinh.png) |

Sơ đồ nhóm chỉ vẽ quan hệ giữa các lớp trong nhóm; quan hệ liên nhóm xem ở sơ đồ tổng quan. Khóa ngoại `MANX` (người xóa mềm) tới `NHANVIEN` có trong thuộc tính nhưng không vẽ thành đường nối.

Xuất lại ảnh bằng PlantUML 1.2024.7, cần Graphviz:

```bash
java -DPLANTUML_LIMIT_SIZE=16384 -jar plantuml.jar -charset UTF-8 -tpng docs/diagrams/class/*.puml
```
