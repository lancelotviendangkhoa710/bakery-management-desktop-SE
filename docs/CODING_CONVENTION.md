# 3K Bakery | Quy ước lập trình

Áp dụng cho mã mới và phần mã được chỉnh sửa trong ứng dụng desktop 3K Bakery. Tài liệu được biên soạn từ mã nguồn tại commit `a3fbcc9`, sử dụng Java 21, JavaFX, Maven, JDBC và Oracle. Xem [cấu hình build](../pom.xml) và [khai báo module](../src/main/java/module-info.java).

Các mục **Quy ước** nêu cách viết thống nhất cho thay đổi tiếp theo. Các mục **Đối chiếu** mô tả hành vi đã đọc trong mã. Khi hai cách viết đang cùng tồn tại, ưu tiên giữ tương thích với giao diện công khai, FXML và SQL. Chỉ đổi tên trong phạm vi có thể cập nhật và kiểm tra đủ nơi gọi.

## 1. Tổ chức mã và trách nhiệm

Trong [com.bakery](../src/main/java/com/bakery/), chia package theo tầng rồi theo nghiệp vụ. Ví dụ, tính năng công thức nằm trong các package có đuôi `kho`. Màn hình mới có nhiều trạng thái hoặc phối hợp nhiều thao tác nên dùng Model–View–Presenter (MVP).

| Thành phần | Trách nhiệm | Giới hạn |
|---|---|---|
| FXML và CSS | Khai báo bố cục, điều khiển, sự kiện và kiểu hiển thị | Không đặt quy tắc tính tiền hay truy vấn dữ liệu ở đây |
| `views.controllers` | Nhận sự kiện JavaFX, đọc dữ liệu nhập, mở hộp thoại và cập nhật giao diện | Chuyển kiểm tra nghiệp vụ dùng chung xuống Service |
| `views.interfaces` | Khai báo dữ liệu và thao tác mà Presenter cần ở View | Ưu tiên tham số dữ liệu thay cho truyền cả cửa sổ hay bảng JavaFX |
| `presenters` | Điều phối thao tác, lưu lựa chọn hiện tại, gọi Service và phản hồi qua View | Không viết SQL hoặc giữ kết nối JDBC |
| `services` | Kiểm tra quy tắc nghiệp vụ, tính toán và điều phối các bước ghi | Không phụ thuộc vào nút, ô nhập hay hộp thoại JavaFX |
| `model.dao` | Thực thi SQL, gọi PL/SQL, ánh xạ kết quả và quản lý tài nguyên JDBC | Không hiển thị thông báo cho người dùng |
| `model.dto` | Mang dữ liệu giữa các tầng, thể hiện kiểu và giá trị có thể thiếu | Không truy vấn database hoặc điều phối nghiệp vụ |
| `utils` | Chứa tiện ích dùng chung có phạm vi rõ, như định dạng tiền | Giữ logic đặc thù của một nghiệp vụ trong Service tương ứng |

### Đối chiếu A — Lưu định mức nguyên liệu

1. [CongThucViewFXMLController](../src/main/java/com/bakery/views/controllers/kho/CongThucViewFXMLController.java) nhận mã nguyên liệu và định mức, gọi `presenter.luuCongThuc(maNL, dinhMuc)`.
2. [CongThucPresenter](../src/main/java/com/bakery/presenters/kho/CongThucPresenter.java) bổ sung `maSPDangChon` rồi gọi Service.
3. [CongThucService](../src/main/java/com/bakery/services/kho/CongThucService.java) kiểm tra hai mã và định mức đều dương trước khi gọi DAO.
4. [CongThucDAO](../src/main/java/com/bakery/model/dao/kho/CongThucDAO.java) liên kết ba tham số với [PROC_UPSERT_CONGTHUC](../database/05_procedures/cud/proc_product_cud.sql). Procedure dùng `MERGE` theo cặp `MASP`, `MANL`.
5. Khi ghi thành công, Presenter thông báo, làm mới biểu mẫu và tải lại công thức. Nếu Service ném lỗi, Presenter gọi `hienThiLoi`.

Luồng ghi này truyền ba giá trị đơn giản. Không cần tạo DTO chỉ để lấp đầy một tầng trên sơ đồ.

### Đối chiếu B — Thêm khách hàng từ màn hình quản lý

[KhachHangView.fxml](../src/main/resources/fxml/khachhang/KhachHangView.fxml) gắn nút thêm với `onAddCustomerClicked`. [View chính](../src/main/java/com/bakery/views/controllers/khachhang/KhachHangViewFXMLController.java) mở [KhachHangDialog.fxml](../src/main/resources/fxml/khachhang/KhachHangDialog.fxml). Trong [controller của hộp thoại](../src/main/java/com/bakery/views/controllers/banhang/KhachHangDialogViewFXMLController.java), `onLuu` gọi trực tiếp `khachHangService.themKhachHangMoi(khMoi)`. Service chuyển tiếp sang `createCustomer`.

Sau `showAndWait()`, View chính chỉ gọi `presenter.taiDuLieu()` khi `getKetQua() != null`. Việc [KhachHangPresenter](../src/main/java/com/bakery/presenters/khachhang/KhachHangPresenter.java) có phương thức `themKhachHang` chưa đủ để kết luận nút Lưu gọi phương thức đó. Khi sửa chức năng hoặc vẽ sequence, bắt đầu từ sự kiện thật trong FXML.

## 2. Đặt tên

**Quy ước** Dùng tiếng Việt không dấu cho định danh nghiệp vụ mới. Giữ thuật ngữ kỹ thuật quen thuộc như `Service`, `DAO`, `DTO`, `Task`. Trong nhóm API tiếng Anh có sẵn như `createCustomer` và `updateCustomer`, tiếp tục cùng cách đặt tên. Không tạo thêm phương thức đồng nghĩa chỉ để dịch tên.

| Đối tượng | Cách viết | Ví dụ |
|---|---|---|
| Package | Chữ thường, theo nghiệp vụ | `com.bakery.services.banhang` |
| Lớp, enum, interface | PascalCase, hậu tố thể hiện vai trò | `DonHangPresenter`, `KhachHangView`, `SystemModule` |
| Lớp dữ liệu | Giữ chữ viết tắt DAO, DTO viết hoa | `HoaDonDAO`, `KhachHangDTO` |
| Phương thức | lowerCamelCase, bắt đầu bằng động từ | `layHoaDonTheoMa`, `luuCongThuc` |
| Tham số, biến, thuộc tính | lowerCamelCase, nêu ý nghĩa và đơn vị khi cần | `maKH`, `maSPDangChon`, `soTienKhachDua` |
| Boolean | Đọc được như một điều kiện | `coTuyChinh`, `laThemMoi` |
| Hằng số, giá trị enum | UPPER_SNAKE_CASE | `THUE_VAT`, `BAN_HANG` |
| Tệp giao diện | PascalCase, phân biệt màn hình và hộp thoại | `KhachHangView.fxml`, `KhachHangDialog.fxml` |
| Sự kiện FXML | `on` + hành động | `onLuu`, `onThanhToan` |
| Lớp kiểm thử | Tên lớp được kiểm tra + `Test` | `ThanhToanServiceTest` |

Với trường JavaFX mới, dùng `btn` cho Button, `txt` cho TextField, `lbl` cho Label, `cb` cho ComboBox, `tbl` cho TableView và `col` cho TableColumn. Giữ các tên đang liên kết như `customerTable` nếu chưa đổi đồng bộ cả Java và FXML.

## 3. Trình bày Java

- Lưu tệp UTF-8. Thụt lề bằng 4 dấu cách trong mã Java mới. Khi sửa tệp dùng tab, giữ định dạng hiện hữu trong phần không liên quan.
- Đặt dấu mở khối cùng dòng khai báo. Dùng ngoặc nhọn cho cả nhánh một câu lệnh. Ngắt dòng dài tại ranh giới tham số hoặc toán tử, ưu tiên dưới 120 ký tự.
- Sắp xếp thành phần theo thứ tự hằng số, thuộc tính, constructor, phương thức công khai, hàm hỗ trợ riêng. Với JavaFX, nhóm các trường `@FXML` theo vùng giao diện.
- Đặt thuộc tính là `private`. Dùng `final` cho tham chiếu không được gán lại. Ưu tiên truyền phụ thuộc qua constructor khi cần thay DAO trong kiểm thử.
- Import lớp theo tên cụ thể. Khi hai lớp trùng tên như `SoQuyService`, kiểm tra package mà màn hình đang sử dụng trước khi sửa.
- Ghi chú lý do, đơn vị, ý nghĩa của `null` và ranh giới giao dịch. Javadoc cho API có điều kiện đặc biệt cần mô tả đầu vào, kết quả và lỗi. Tránh ghi lại từng câu lệnh bằng lời.

Ví dụ chuẩn hóa cách trình bày từ `CongThucService`, giữ nguyên điều kiện nghiệp vụ hiện có.

```java
public void luuCongThuc(int maSP, int maNL, double soLuong) throws Exception {
    if (maSP <= 0) {
        throw new Exception("Chưa chọn sản phẩm.");
    }
    if (maNL <= 0) {
        throw new Exception("Vui lòng chọn nguyên liệu.");
    }
    if (soLuong <= 0) {
        throw new Exception("Định mức phải lớn hơn 0.");
    }
    congThucDAO.upsertCongThuc(maSP, maNL, soLuong);
}
```

## 4. JavaFX, FXML và tác vụ nền

- Đặt FXML dưới `src/main/resources/fxml/<nghiepvu>/`. Đối chiếu `fx:controller` với tên lớp đầy đủ, `fx:id` với trường và `onAction="#onLuu"` với phương thức. Dùng `@FXML` cho thành phần riêng được FXMLLoader truy cập.
- Khởi tạo binding và listener trong `initialize()` sau khi FXMLLoader đã gán các trường. Không đăng ký lại listener mỗi lần tải dữ liệu.
- Đặt kiểu dùng chung trong [bakery.css](../src/main/resources/css/bakery.css). Ưu tiên `styleClass` cho thành phần lặp lại.
- Với truy vấn chậm, xuất báo cáo hoặc gửi email, đọc dữ liệu nhập trên luồng giao diện trước khi chạy `Task`. Thực hiện công việc nền trong `call()`. Cập nhật View trong `setOnSucceeded`, `setOnFailed` và `setOnCancelled` nếu cho phép hủy.
- Trong lúc lưu, chặn gửi lặp rồi khôi phục điều khiển ở mọi nhánh kết thúc. Khi tìm kiếm liên tục, chỉ hiển thị kết quả của yêu cầu còn hiệu lực.
- Kiểm tra cả trường hợp đóng hộp thoại bằng nút X. Không coi đóng cửa sổ là đã lưu thành công. Dừng bộ đếm hoặc tác vụ làm mới định kỳ khi màn hình không còn dùng.

## 5. Dữ liệu và kiểm tra nghiệp vụ

| Dữ liệu | Quy ước áp dụng |
|---|---|
| Số điện thoại | Dùng `String` để giữ số 0 đầu. Với khách hàng, trim rồi kiểm tra đúng 10 chữ số |
| Ngày và thời điểm | Dùng `LocalDate` cho ngày đăng ký và `LocalDateTime` cho giờ nhận bánh. Chỉ định dạng chuỗi ở biên hiển thị |
| Giá trị tùy chọn | Dùng kiểu bao như `Integer` khi cột có thể NULL. Với JDBC, kiểm tra `wasNull()` ngay sau getter kiểu nguyên thủy nếu cần phân biệt NULL với 0 |
| Tiền | Ưu tiên `BigDecimal` cho phép tính và API mới. Xác định độ chính xác và thời điểm làm tròn theo nghiệp vụ. Không thay đổi ngầm kết quả hiện có |
| Giảm giá | Ghi rõ thang đo. `5` trên thang 0–100 tương ứng `0.05` trên thang 0–1. Chuyển đổi một lần tại biên đã chọn |

**Đối chiếu** [KhachHangDTO](../src/main/java/com/bakery/model/dto/khachhang/KhachHangDTO.java) lưu phần trăm theo thang 0–100. [DonHangPresenter](../src/main/java/com/bakery/presenters/banhang/DonHangPresenter.java) chia cho 100 trước khi truyền tỷ lệ. [ThanhToanService](../src/main/java/com/bakery/services/banhang/ThanhToanService.java) hiện tính bằng `double`, trong khi [schema đơn hàng](../database/01_tables/04_order.sql) lưu tiền bằng `NUMBER(15,2)`. Khi đổi kiểu, đối chiếu tiền phải trả, tiền thừa và giá trị ghi hóa đơn ở các ca sát ngưỡng.

View kiểm tra lỗi nhập để phản hồi sớm. Service kiểm tra lại điều kiện nghiệp vụ cho mọi nơi gọi. Database giữ các ràng buộc toàn vẹn. Ví dụ, [KhachHangService](../src/main/java/com/bakery/services/khachhang/KhachHangService.java) giới hạn tên 100 ký tự, địa chỉ 255 ký tự và phân biệt số điện thoại đang dùng với số thuộc khách đã xóa mềm.

## 6. JDBC, Oracle và giao dịch

- Giữ tên bảng và cột theo DDL, ví dụ `KHACHHANG`, `MAKH`, `THOIDIEMXOA`. Dùng tiền tố `PROC_`, `FUNC_`, `TRG_` cho đối tượng mới và `P_` cho tham số PL/SQL. Không đổi tên đối tượng cũ chỉ để chuẩn hóa.
- Dùng `PreparedStatement` cho truy vấn tham số và `CallableStatement` cho procedure hoặc function. Liên kết giá trị bằng setter đúng kiểu. Với tên cột sắp xếp động, ánh xạ từ danh sách cho phép.
- Dùng try-with-resources cho tài nguyên do phương thức mở. DAO nhận `Connection` từ bên gọi chỉ đóng statement và result set do nó tạo. Bên sở hữu kết nối chịu trách nhiệm kết thúc giao dịch và đóng kết nối.
- Khi thay procedure, đối chiếu thứ tự, kiểu, tham số OUT và giá trị mặc định với Java. Kiểm tra cả trigger, function và bảng bị ghi gián tiếp.
- Tách rõ xóa mềm, xóa vật lý và khôi phục. Xác định điều kiện lọc bản ghi đã xóa trong từng truy vấn. Kiểm tra số dòng bị tác động trước khi thông báo thành công.

**Quy ước giao dịch** Trước khi viết luồng nhiều bước, xác định thao tác nào phải cùng thành công và thành phần nào có quyền commit. Nếu Java quản lý giao dịch, truyền cùng kết nối cho các DAO, xử lý rollback khi lỗi và khôi phục trạng thái kết nối khi cần. Procedure có `COMMIT` nội bộ sẽ kết thúc giao dịch hiện tại trên kết nối đó.

**Đối chiếu** [PROC_UPSERT_CONGTHUC](../database/05_procedures/cud/proc_product_cud.sql) tự commit hoặc rollback. [Trigger tính lại giá](../database/04_triggers/03_trg_stock_recipe/trg_recalc_product_cost.sql) đọc `CONGTHUC` và `NGUYENLIEU` để cập nhật `SANPHAM`. Với [DonHangDAO](../src/main/java/com/bakery/model/dao/banhang/DonHangDAO.java), có cả phương thức tự mở kết nối và phương thức nhận kết nối. Cần xác định đúng overload và thân PL/SQL trước khi kết luận các bước cùng một giao dịch.

## 7. Lỗi, phân quyền và bảo mật

- Phân biệt không tìm thấy, dữ liệu không hợp lệ và lỗi truy vấn. Với API mới, dùng danh sách rỗng khi truy vấn thành công nhưng không có dòng. Khi truy vấn lỗi, truyền lỗi lên tầng có thể xử lý.
- Ưu tiên ngoại lệ cụ thể. Khi chuyển đổi ngoại lệ, giữ nguyên nguyên nhân. Kiểm tra cách [BaseDAO](../src/main/java/com/bakery/model/dao/BaseDAO.java) xử lý lỗi Oracle trước khi bổ sung ánh xạ. Không dựa vào chuỗi thông báo giao diện để xác định loại lỗi mới.
- Thông báo tiếng Việt có dấu, nêu hành động có thể thực hiện. Không báo đã rollback toàn bộ nếu một bước trước đó đã commit. Với lỗi ghi phiếu thu sau thanh toán thành công, cần đối soát hóa đơn trước khi thử thu lại.
- Dùng [PhanQuyenService](../src/main/java/com/bakery/services/nhansu/PhanQuyenService.java) và thông tin phiên cho thao tác có giới hạn quyền. Kiểm tra quyền tại điểm thực thi bên cạnh việc ẩn hoặc khóa nút.
- Dùng [PasswordUtils](../src/main/java/com/bakery/utils/PasswordUtils.java) để băm và xác minh mật khẩu. Không ghi mật khẩu, OTP, token hay thông tin kết nối nhạy cảm vào log, ảnh minh họa hoặc Git.
- Kiểm tra [DBConnect](../src/main/java/com/bakery/utils/DBConnect.java) và cấu hình cục bộ khi triển khai. Mã hiện có giá trị kết nối mặc định. Không sao chép các giá trị này vào mã mới.

## 8. Kiểm thử và rà soát thay đổi

Đặt test dưới `src/test/java` với package tương ứng lớp cần kiểm tra. Dùng JUnit 5, `@Test` và `@DisplayName` tiếng Việt. Đặt tên theo mẫu `phuongThuc_dieuKien_ketQua`. Xem [ThanhToanServiceTest](../src/test/java/com/bakery/services/banhang/ThanhToanServiceTest.java) để tham khảo bố cục.

| Thay đổi | Ca kiểm tra tối thiểu đề xuất |
|---|---|
| Khách hàng | SĐT đủ 10 chữ số có số 0 đầu, số bị trùng, số thuộc khách đã xóa mềm |
| Công thức | Định mức 0 bị chặn, lưu lại cùng cặp sản phẩm và nguyên liệu cập nhật đúng một dòng, kiểm tra giá sau trigger |
| Thanh toán | Chưa mở ca, tiền thiếu sát ngưỡng, giảm giá 5%, ghi phiếu thu thất bại sau khi chốt hóa đơn |
| JavaFX | Mở FXML, hủy, lưu thành công, lỗi khi tải và thao tác lặp lúc đang lưu |

Chạy từ thư mục có `pom.xml` với JDK 21 và Maven. Chọn lệnh phù hợp với phạm vi thay đổi.

```powershell
mvn "-Dtest=ThanhToanServiceTest" test
mvn test
mvn javafx:run
```

Với kiểm thử ghi dữ liệu, dùng schema Oracle thử nghiệm và ghi rõ phiên bản procedure, trigger đang dùng. Tách kết quả unit test khỏi kết quả chạy giao diện và kiểm thử tích hợp.

### Checklist trước khi gửi thay đổi

- [ ] Đã lần từ sự kiện FXML đến đúng lớp, phương thức và câu SQL được gọi.
- [ ] Đã kiểm tra đơn vị, giá trị NULL, dữ liệu biên và quyền của người thao tác.
- [ ] Đã kiểm tra nhánh hủy, lỗi, trạng thái sau khi ghi một phần và khả năng gửi lặp.
- [ ] Đã cập nhật spec và sequence nếu luồng thay đổi. Sơ đồ ghi đúng Presenter nếu có, DTO truyền đi, bảng tham gia và nhánh điều kiện.
- [ ] Đã ghi rõ kiểm thử đã chạy, kết quả và phần chưa xác minh. Diff không chứa thông tin đăng nhập hoặc thay đổi định dạng ngoài phạm vi.

## 9. Quy trình Git và Pull Request

Nhóm dùng `main` làm nhánh tích hợp. Mỗi thay đổi đi từ nhánh công việc qua Pull Request (PR) vào `main`. Người viết tự kiểm tra trước khi mời ít nhất một thành viên khác review. Quy trình này là thỏa thuận của nhóm. Việc chặn push hoặc merge trên GitHub phụ thuộc cấu hình riêng của repository.

### 9.1. Phạm vi và giới hạn 300 dòng

**Một PR giải quyết một mục tiêu và nên có tối đa 300 dòng thay đổi.** Tính tổng số dòng thêm và xóa trên toàn bộ diff của PR so với điểm phân nhánh từ `main`. Không cộng số dòng từng commit vì cùng một dòng có thể được sửa nhiều lần.

| Diff cuối cùng | Cách xử lý |
|---|---|
| +210 / −90 = 300 | Đạt ngưỡng. Mời review nếu thay đổi có cùng mục tiêu |
| +180 / −150 = 330 | Vượt 30 dòng. Tách phần độc lập hoặc giải thích ngoại lệ |
| Thay nội dung 160 dòng, số dòng của tệp giữ nguyên | Nếu diff ghi +160 / −160 thì tổng là 320 |

- Tính cả Java, FXML, CSS, SQL, test, tài liệu và mã nguồn Mermaid. Ảnh PNG và tệp nhị phân không có số dòng trong Git. Liệt kê riêng các ảnh cần xem.
- Nếu vượt 300 dòng, ưu tiên tách theo hành vi có thể kiểm tra và merge độc lập. Giữ bản sửa lỗi cùng test hồi quy. Tránh tách chỉ để đạt số dòng nếu làm một PR trung gian không build được.
- Ví dụ, khi sửa giảm giá tại quầy, giữ logic tính tiền và test trong PR đầu. Tách việc đổi bố cục hóa đơn in thành PR sau nếu giao diện cũ vẫn dùng được. Để việc định dạng lại cả tệp ngoài hai PR này.
- Nếu bắt buộc sửa đồng thời chữ ký procedure và lời gọi DAO để giữ tương thích, tác giả ghi tổng số dòng, lý do không tách và thứ tự đọc. Reviewer xác nhận đồng ý ngoại lệ trước khi merge.

### 9.2. Tạo nhánh và commit

Chọn tiền tố `feat/`, `fix/`, `refactor/`, `test/` hoặc `docs/`. Phần còn lại viết thường, không dấu, phân cách bằng dấu gạch ngang. Ví dụ dưới đây minh họa một bản sửa thanh toán. Thay tên nhánh và đường dẫn bằng công việc thực tế.

```powershell
git status --short
git switch main
git pull --ff-only origin main
git switch -c fix/ban-hang-giam-gia
```

Nếu đang có thay đổi của việc khác, lưu chúng trên nhánh phù hợp trước khi chuyển nhánh. Khi đã sửa xong, chạy kiểm thử liên quan và chỉ đưa các tệp thuộc phạm vi PR vào commit.

```powershell
mvn "-Dtest=ThanhToanServiceTest" test
git add -- src/main/java/com/bakery/services/banhang/ThanhToanService.java src/test/java/com/bakery/services/banhang/ThanhToanServiceTest.java
git diff --cached
git diff --cached --check
git commit -m "fix(banhang): áp dụng giảm giá thành viên khi thanh toán tại quầy"
```

Thông điệp commit dùng mẫu `loai(phanhe): thay đổi cụ thể`. Mỗi commit nên có một mục đích rõ ràng. Một PR có thể gồm nhiều commit cùng mục tiêu.

### 9.3. Đo diff và mở PR

Sau khi commit, chạy các lệnh sau trên nhánh công việc. Dùng ba dấu chấm để so sánh từ tổ tiên chung với `origin/main`. Những thay đổi chưa commit chưa nằm trong phép đếm này.

```powershell
git fetch origin
git status --short
git diff --stat origin/main...HEAD
git diff --shortstat origin/main...HEAD
git diff --check origin/main...HEAD
```

Cộng hai số `insertions` và `deletions` trong kết quả `--shortstat`. Nếu một số không hiện thì tính bằng 0. Dùng `git diff --numstat origin/main...HEAD` để xác định tệp nào làm PR lớn hoặc tệp nhị phân nào cần xem riêng.

```powershell
git push -u origin HEAD
gh pr create --draft --base main --title "fix(banhang): áp dụng giảm giá thành viên tại quầy" --template pull_request_template.md
```

Nếu dùng giao diện GitHub, mở **Pull requests → New pull request**, chọn base là `main` và compare là nhánh vừa push. Kiểm tra **Files changed**, điền [mẫu PR](../.github/pull_request_template.md) rồi chọn **Create draft pull request**. Khi tự review xong, chọn **Ready for review** và mời một thành viên khác ở mục **Reviewers**.

### 9.4. Review, sửa góp ý và merge

1. **Tác giả** mô tả cách tái hiện, kết quả trước và sau, liên kết spec hoặc issue nếu có, lệnh kiểm thử và kết quả thực tế. Ghi rõ phần chưa chạy. Nếu sửa FXML, đính kèm ảnh. Nếu sửa SQL, ghi thứ tự triển khai và cách xử lý khi thất bại.
2. **Reviewer** kiểm tra phạm vi và số dòng, đọc luồng từ sự kiện đến dữ liệu, xem các nhánh lỗi và đối chiếu test. Với thanh toán, kiểm tra cả trường hợp hóa đơn đã chốt nhưng ghi sổ quỹ thất bại.
3. **Tác giả** sửa trên chính nhánh PR, commit và `git push`. Nếu có xung đột, chạy `git fetch origin` rồi `git merge origin/main` trên nhánh công việc, giải quyết từng tệp và chạy lại test. Đo lại diff và yêu cầu xem lại phần vừa đổi.
4. **Người merge** kiểm tra đã có ít nhất một thành viên khác đồng ý với bản cuối, các góp ý bắt buộc đã xử lý và các kiểm tra áp dụng đã đạt. Chọn **Squash and merge** để đưa một commit tổng hợp vào `main`. Sau khi xác nhận merge thành công, có thể xóa nhánh trên GitHub.
5. **Thành viên nhóm** đồng bộ bằng `git switch main` và `git pull --ff-only origin main` trước khi bắt đầu thay đổi tiếp theo.
