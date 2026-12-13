# SEMINAR 08: MỞ RỘNG ODOO

## Cơ sở kiến thức & Hướng dẫn triển khai

**Môn học:** Hoạch định Nguồn lực Doanh nghiệp – Seminar 08: Quản lý cửa hàng và điểm bán hàng
**Giảng viên:** Huỳnh Đức Huy (<huyhd@uit.edu.vn>)
---

### Bối cảnh kinh doanh

Ngành bán lẻ hiện đại đòi hỏi cửa hàng vật lý phải trở thành điểm chạm khách hàng hiệu quả cao. Trước đây, cửa hàng dùng máy tính tiền độc lập hoặc phần mềm EPOS cũ, tách rời khỏi tồn kho, đơn hàng và kế toán trung tâm. Để cạnh tranh, doanh nghiệp bán lẻ chuyển cửa hàng thành một nút omnichannel, trong đó giao dịch tại quầy lập tức lan sang tồn kho, kế toán tài chính và CRM.

### Mục tiêu ERP

1. **Hợp nhất front-office và back-office:** dữ liệu chảy tự động từ máy thu ngân cảm ứng đến sổ cái và sổ kho.
2. **Loại bỏ độ trễ vận hành:** thấy ngay tồn kho, số dư tiền mặt và doanh thu của cửa hàng theo thời gian thực.
3. **Đảm bảo toàn vẹn tài chính:** kiểm soát tiền mặt theo ca, tự động hạch toán bút toán kép, có dấu vết kiểm toán cho thanh toán, đổi/trả, thu chi tiền mặt.
4. **Chuẩn hóa quy trình:** thay thế cách làm tùy tiện bằng quy trình bắt buộc: mở ca, quét mã vạch, thanh toán, đổi/trả, đóng ca.

### Thách thức của ngành bán lẻ

* **Chênh lệch tiền mặt:** két tiền không kiểm soát, không đếm tiền đầu ca, không kiểm đếm cuối ca dẫn đến thất thoát không giải thích được.
* **Hết hàng & tồn kho ảo:** trừ kho chậm khiến sổ sách cao hơn hàng thực tế trên kệ, gây mất doanh số.
* **Nhập liệu thủ công:** nhập lại tổng POS hằng ngày vào kế toán tốn công, chậm khóa sổ, dễ sai sót.
* **Rủi ro mạng:** giải pháp đám mây truyền thống bị treo khi mất Internet, dừng thanh toán tại quầy.

### Vì sao chọn Odoo POS?

* **Tích hợp native giữa các module:** chạy trên một cơ sở dữ liệu thống nhất, POS đồng bộ trực tiếp với Inventory, Accounting, Sales, CRM, Invoicing, không cần middleware API dễ lỗi.
* **Kiến trúc offline-first:** chạy bằng HTML5 và Local Storage trên trình duyệt, vẫn bán hàng khi mất mạng và tự đồng bộ khi có mạng lại.
* **Linh hoạt phần cứng:** chạy trên PC cảm ứng, máy tính bảng, điện thoại và thiết bị USB/Ethernet (máy quét mã vạch, máy in hóa đơn, ngăn kéo tiền, IoT Box).
* **Giao diện thân thiện:** thu ngân học nhanh, tra cứu sản phẩm bằng lưới danh mục trực quan, quét mã vạch nhanh.

### Lợi ích kỳ vọng

* **Cập nhật tồn kho kịp thời:** đơn POS tạo/cập nhật dịch chuyển kho theo cấu hình POS–Inventory; giảm độ trễ so với nhập Excel thủ công.
* **Giảm bút toán thủ công:** hệ thống có thể hạch toán doanh thu, thuế, giá vốn (COGS) và thu tiền mặt/ngân hàng theo cấu hình journal, định giá tồn kho và quy trình đóng ca.
* **Tăng kiểm soát tiền mặt:** Cash Control hỗ trợ xác nhận tiền đầu ca, đối chiếu cuối ca và nhận diện chênh lệch theo session/thu ngân khi được cấu hình.
* **Giảm 50% thời gian thanh toán:** quét mã vạch EAN-13 tốc độ cao giúp lập giỏ hàng và xác nhận thanh toán nhanh hơn.

---

# Tình huống kinh doanh

### Hồ sơ công ty

* **Tên công ty:** Tiệm bánh Tiffany
* **Ngành:** sản xuất và bán lẻ bánh tươi, bánh kem đặt trước, bánh ngọt và đồ uống
* **Thị trường mục tiêu:** khách lẻ mua tại quầy (B2C), khách đặt bánh sinh nhật/sự kiện và đơn số lượng nhỏ cho văn phòng (B2B)
* **Quy mô:** 1 tiệm chủ lực (`Tiffany Central`), gồm quầy bán hàng, khu bếp sản xuất và kho nguyên liệu (`TF/Stock`)
* **Khối lượng giao dịch:** ~200 hóa đơn/ngày, doanh thu mục tiêu tối thiểu 400.000.000 ₫/tháng, bình quân ~13.400.000 ₫/ngày, do 3 nhân viên quầy bánh xử lý theo ca

### Mô hình kinh doanh

Tiệm bánh Tiffany vận hành mô hình bán lẻ kết hợp:

1. **Bán tại quầy (B2C):** khách chọn bánh tươi, bánh ngọt hoặc đồ uống; nhân viên quét mã tại POS, thu tiền và giao hàng ngay. Tồn thành phẩm được cập nhật theo cấu hình.
2. **Bánh đặt trước (B2C/B2B):** nhân viên tư vấn mẫu, kích thước, thông điệp trên bánh và ngày nhận; đơn được chuyển cho bếp sản xuất, có thể yêu cầu đặt cọc theo chính sách tiệm.

### Vận hành cửa hàng

Vòng đời một ngày làm việc:

```
[Sáng: Thu ngân đăng nhập] ──> [Đếm & xác nhận tiền đầu ca] ──> [Mở POS Session]
                                                                      │
                                                                      ▼
[Cuối ngày: Đóng Session] <── [Đếm tiền & đối chiếu] <── [Vận hành cửa hàng & thanh toán POS]
```

### Các bên liên quan

* **Quản lý cửa hàng:** giám sát vận hành, theo dõi chỉ tiêu ngày, duyệt đổi/trả và các thao tác ngoại lệ, quản lý nhân viên.
* **Nhân viên quầy bánh:** lập giỏ hàng, quét mã vạch, xử lý thanh toán, in hóa đơn, nhập tiền đầu ca.
* **Bếp trưởng/quản lý kho:** theo dõi nguyên liệu, thành phẩm theo mẻ, hạn dùng, bổ sung hàng và kiểm kê định kỳ.
* **Kế toán trưởng/Kiểm soát tài chính:** kiểm tra bút toán theo ca, đối soát tiền mặt/ngân hàng, theo dõi COGS, quản lý khai thuế.
* **Khách hàng:** mong thanh toán nhanh, nhiều hình thức thanh toán (tiền mặt, thẻ, QR), nhận đúng bánh, đúng thời điểm và xử lý khiếu nại minh bạch.

### Vấn đề hiện tại (AS-IS)

1. **Máy tính tiền độc lập:** cửa hàng dùng máy tính tiền offline cũ, doanh số được tổng hợp thủ công vào phiếu tiền mặt giấy cuối ca.
2. **Cập nhật tồn kho chậm:** thành phẩm và nguyên liệu được nhập tay vào Excel cuối ngày. Giờ cao điểm, bánh đã bán hoặc nguyên liệu đã dùng vẫn hiển thị còn, gây bán vượt khả năng phục vụ hoặc thiếu nguyên liệu làm bánh.
3. **Chênh lệch tiền mặt không được kiểm soát:** thu ngân giao túi tiền buổi tối mà không có kiểm đếm bắt buộc trên hệ thống. Thiếu tiền thường chỉ phát hiện nhiều ngày sau khi nộp ngân hàng, không truy được trách nhiệm.
4. **Đối soát kế toán tốn công:** kế toán mất ~10 giờ/tuần để khớp thủ công chứng từ ngân hàng, tiền mặt với nhật ký bán hàng, làm chậm khóa sổ tháng.

### Luồng AS-IS so với TO-BE

#### Quy trình AS-IS (máy tính tiền cũ)

```
[Khách chọn bánh] ──> [Nhân viên nhập tay trên bàn phím] ──> [Thu tiền mặt/thẻ] ──> [Hóa đơn viết tay/máy cũ]
                                                                                        │
                                                                                        ▼
[Nhập tồn kho Excel (hằng tuần)] <── [Bảng tổng hợp tiền giấy] <── [Hạch toán thủ công (hôm sau)]
```

#### Quy trình TO-BE (Odoo POS tích hợp)

```
[Khách chọn bánh] ──> [Quét mã vạch tại Odoo POS] ──> [Xác nhận thanh toán trong Odoo] ──> [In hóa đơn & cập nhật tồn kho theo cấu hình]
                                                                                              │
                                                                                              ▼
[Hạch toán tài chính thời gian thực] <── [Kiểm soát tiền mặt bắt buộc] <── [Đóng Session & tự đối soát]
```

### Ma trận so sánh hiện tại và tương lai

| Khía cạnh vận hành | Hiện tại (AS-IS) | Tương lai với Odoo POS (TO-BE) |
| :---- | :---- | :---- |
| **Tốc độ thanh toán** | Nhập tay (~3–5 phút/khách) | Quét mã vạch & lưới cảm ứng nhanh (<1 phút/khách) |
| **Cập nhật tồn kho** | Nhập theo lô mỗi tuần bằng Excel | Tạo/cập nhật stock move theo cấu hình POS–Inventory |
| **Kiểm soát tiền mặt** | Giao tiền không kiểm chứng; hay thất thoát | Bắt buộc Opening Float & Closing Cash Count |
| **Kế toán tài chính** | Bút toán tổng hợp thủ công hằng ngày | Tự động hạch toán G/L: Doanh thu, Thuế, COGS, Tiền mặt |
| **Kiến trúc hệ thống** | Phần mềm rời rạc | Tích hợp native ERP (POS, MM, FI, CRM) |
| **Xử lý đổi/trả** | Phiếu tín dụng giấy; chi tiền không chứng từ | POS Refund gắn với đơn gốc & tồn kho |
| **Khả năng chạy offline** | Máy tính tiền offline; không đồng bộ master data | POS có cơ chế làm việc offline và đồng bộ lại; kiểm thử trên phiên bản, trình duyệt, thiết bị triển khai |

---

# Yêu cầu nghiệp vụ

### Bảng BR01 – BR12 (theo đề bài của giảng viên)

Đây là các yêu cầu nghiệp vụ cấp cao theo đề PDF. Phần FR/NFR phía dưới là bản chi tiết hóa của các BR này.

| ID | Business Requirement | Odoo Function tương ứng | Nhóm FR liên quan |
| :---- | :---- | :---- | :---- |
| **BR01** | Quản lý sản phẩm và giá bán | Product, Pricelist | FR12, FR14 |
| **BR02** | Quản lý Product Category | Product Category, POS Category | FR02 |
| **BR03** | Thiết lập POS Store/Session | POS Configuration, Session, Cash Control | FR01, FR07 |
| **BR04** | Thiết lập Payment Methods | Payment Methods, Journals | FR04 |
| **BR05** | Tạo và xử lý đơn hàng tại POS | POS Order, Barcode, Customer | FR03, FR11 |
| **BR06** | Tính tiền và thanh toán | Thuế, Pricelist, Tender, Change | FR04, FR14 |
| **BR07** | In/hiển thị hóa đơn hoặc receipt | Receipt, Email Receipt, Invoice | FR06, FR15 |
| **BR08** | Cập nhật tồn kho sau bán hàng | Stock Move `WH/OUT`, Reordering Rule | FR05, FR18 |
| **BR09** | Xử lý đổi/trả hàng | POS Refund, Return Stock Move | FR09, FR10 |
| **BR10** | Theo dõi doanh thu | POS Reporting, Z-Report, Accounting | FR16, FR19 |
| **BR11** | Theo dõi tồn kho | Inventory Report, Stock Valuation | FR05, FR18 |
| **BR12** | Theo dõi hiệu quả cửa hàng/nhân viên | Report/Dashboard theo Cashier, Session | FR19, KPI11–12 |

### 20 yêu cầu chức năng (FR01 – FR20)

| Mã | Tên & mô tả yêu cầu | Ưu tiên | Bộ phận | Giá trị nghiệp vụ |
| :---- | :---- | :---- | :---- | :---- |
| **FR01** | **Kiểm soát tiền mặt đầu ca:** hệ thống bắt buộc thu ngân nhập và xác nhận tiền mặt ban đầu (float) trước khi mở session. | Cao | Vận hành cửa hàng | Ngăn thao túng tiền đầu ca, thiết lập nghĩa vụ tiền mặt ban đầu. |
| **FR02** | **Điều hướng danh mục trên màn hình cảm ứng:** giao diện POS hiển thị sản phẩm theo POS Category trực quan, phân màu. | Cao | Bán hàng / Cửa hàng | Tăng tốc tìm hàng không có mã vạch. |
| **FR03** | **Quét mã vạch USB/Bluetooth:** tự động thêm sản phẩm vào giỏ khi quét EAN-13/UPC. | Cao | Bán hàng / Cửa hàng | Tối đa hóa tốc độ thanh toán, tránh chọn sai hàng. |
| **FR04** | **Đa phương thức thanh toán:** POS hỗ trợ nhiều hình thức (Tiền mặt, Thẻ ngân hàng, QR) trong cùng một giao dịch. | Cao | Vận hành / Tài chính | Đáp ứng sở thích thanh toán, chia nhỏ thanh toán linh hoạt. |
| **FR05** | **Tự động trừ kho thời gian thực:** hệ thống tạo stock move (`WH/OUT`) trừ tồn kho cửa hàng khi xác nhận thanh toán. | Tối quan trọng | Kho / Tồn kho | Loại bỏ hết hàng ảo, tồn kho luôn chính xác. |
| **FR06** | **In receipt & gửi chứng từ qua email:** POS in receipt qua máy in nhiệt; cho phép gửi receipt hoặc invoice qua email khi cấu hình email/chứng từ phù hợp. | Trung bình | Chăm sóc khách hàng | Đáp ứng chứng từ mua hàng, hỗ trợ không giấy. |
| **FR07** | **Kiểm soát tiền mặt cuối ca bắt buộc:** POS yêu cầu thu ngân đếm tiền thực tế khi đóng session và tính chênh lệch. | Tối quan trọng | Kế toán / Kiểm toán | Phát hiện ngay thiếu/thừa tiền theo thu ngân. |
| **FR08** | **Tự động hạch toán chênh lệch tiền mặt:** hệ thống tự ghi nhận chênh lệch vào tài khoản Chi phí/Thu nhập khi đóng session. | Cao | Kế toán tài chính | Toàn vẹn sổ cái, không cần bút toán điều chỉnh thủ công. |
| **FR09** | **Tra cứu đơn & đổi/trả tại POS:** nhân viên tra cứu hóa đơn cũ và xử lý đổi/trả một phần hoặc toàn bộ ngay tại quầy. | Cao | CSKH / Cửa hàng | Thực thi chính sách đổi trả, ngăn gian lận hoàn tiền. |
| **FR10** | **Tự nhập lại kho khi trả hàng:** đổi/trả hợp lệ sinh stock move nhập, đưa hàng tốt về tồn kho cửa hàng. | Cao | Kho / Tồn kho | Khôi phục độ chính xác tồn kho ngay khi xử lý. |
| **FR11** | **Liên kết khách hàng:** thu ngân tìm, chọn hoặc tạo hồ sơ khách ngay trong POS. | Trung bình | CRM / Marketing | Theo dõi lịch sử mua hàng, tích lũy điểm thưởng. |
| **FR12** | **Bảng giá & khuyến mãi theo hạng thành viên:** tự áp dụng pricelist/quy tắc khuyến mãi cho khách thường, thành viên và VIP đã được gán hạng. | Cao | Bán hàng / Marketing | Đảm bảo tuân thủ giá, tự động thực thi ưu đãi thành viên. |
| **FR13** | **Thu/chi tiền mặt trong ca:** thu ngân ghi nhận các khoản tiền không phải bán hàng (nộp két, chi mua văn phòng phẩm) kèm lý do. | Trung bình | Tài chính / Cửa hàng | Theo dõi chính xác số dư két trong ca. |
| **FR14** | **Tính thuế tự động:** POS tự tính thuế bán hàng đã/chưa gồm trong giá theo quy tắc thuế của sản phẩm. | Tối quan trọng | Kế toán tài chính | Hỗ trợ lập chứng từ và báo cáo thuế đúng theo tax/localization đã cấu hình. |
| **FR15** | **Xuất hóa đơn B2B từ POS:** cho phép thu ngân xuất hóa đơn thuế (`Customer Invoice`) trực tiếp từ đơn POS. | Cao | Bán hàng B2B / Tài chính | Đơn giản hóa mua hàng của khách doanh nghiệp tại quầy. |
| **FR16** | **Hạch toán giá vốn (COGS):** ghi Nợ COGS, Có Tài sản tồn kho khi dịch chuyển kho được định giá, nếu Product Category dùng automated valuation và tài khoản được cấu hình. | Tối quan trọng | Kế toán quản trị | Phân tích lợi nhuận gộp theo sản phẩm, cửa hàng. |
| **FR17** | **Ghi đè theo phân quyền:** chỉ người dùng/nhân viên có quyền quản lý được hủy đơn, sửa giá thủ công hoặc hoàn tiền; PIN chỉ dùng khi phiên bản/cấu hình hỗ trợ. | Cao | Kiểm toán nội bộ | Ngăn nhân viên tự giảm giá, gian lận thu ngân. |
| **FR18** | **Kích hoạt Reordering Rule:** khi tồn kho xuống ngưỡng Min, hệ thống đề xuất/tạo bổ sung theo route đã cấu hình: RFQ/PO từ nhà cung cấp hoặc internal transfer từ kho trung tâm. | Cao | Mua hàng / MM | Bổ sung hàng có kiểm soát trước khi kệ trống. |
| **FR19** | **Báo cáo chi tiết doanh số theo session:** quản lý tạo và in Z-Report tổng hợp doanh số, thuế, phương thức thanh toán khi đóng session. | Cao | Quản lý cửa hàng | Có ngay bức tranh vận hành cuối ngày. |
| **FR20** | **Xử lý giao dịch khi mất kết nối:** POS duy trì các tác vụ offline được phiên bản/trình duyệt/thiết bị hỗ trợ và đồng bộ lại khi kết nối phục hồi. | Tối quan trọng | IT / Vận hành | Giảm gián đoạn bán hàng; phải kiểm thử kịch bản offline thực tế. |

### 10 yêu cầu phi chức năng (NFR01 – NFR10)

| Mã | Hạng mục | Chỉ tiêu | Lý do nghiệp vụ |
| :---- | :---- | :---- | :---- |
| **NFR01** | **Thời gian phản hồi thanh toán** | Mục tiêu nghiệm thu: giao diện phản hồi thao tác chạm hoặc quét trong **< 200 ms** tại môi trường tải thử đã xác định. | Tránh trễ cho thu ngân, không nghẽn hàng đợi giờ cao điểm. |
| **NFR02** | **Khả năng chịu offline** | Mục tiêu nghiệm thu: lưu tới **1.000 giao dịch offline** không mất dữ liệu, sau kiểm thử trên trình duyệt/thiết bị được chọn. | Bảo vệ doanh thu khi mất Internet kéo dài. |
| **NFR03** | **Tốc độ đồng bộ dữ liệu** | Mục tiêu nghiệm thu: đồng bộ giao dịch offline trong **< 30 giây** sau khi có mạng, dưới điều kiện mạng/tải thử xác định. | Đưa tồn kho và sổ cái về trạng thái đồng bộ nhanh chóng. |
| **NFR04** | **Tính sẵn sàng hệ thống** | Mục tiêu SLA triển khai: **99,99%** trong giờ bán hàng; phụ thuộc hạ tầng, vận hành và hợp đồng dịch vụ. | Hạn chế quầy ngừng hoạt động giờ mở cửa. |
| **NFR05** | **Tính dễ dùng & dễ học** | Thu ngân mới thành thạo sau **< 30 phút** đào tạo. | Giảm chi phí đào tạo khi nhân sự thay đổi liên tục. |
| **NFR06** | **Tương thích phần cứng** | Tương thích máy in nhiệt, máy quét USB và ngăn kéo tiền qua phương thức kết nối được Odoo/IoT Box/trình duyệt hỗ trợ; xác nhận bằng pilot thiết bị thực tế. | Bảo toàn khoản đầu tư thiết bị ngoại vi hiện có. |
| **NFR07** | **Bảo mật & mã hóa dữ liệu** | Mọi kết nối POS–Server dùng HTTPS với phiên bản TLS do hạ tầng triển khai cho phép, tối thiểu theo chính sách an toàn doanh nghiệp. | Bảo vệ dữ liệu khách hàng và tính toàn vẹn giao dịch. |
| **NFR08** | **Phân quyền theo vai trò** | Thu ngân không được truy cập kế toán, cấu hình hay dữ liệu biên lợi nhuận. | Phân tách nhiệm vụ, bảo mật dữ liệu doanh nghiệp. |
| **NFR09** | **Khả năng mở rộng đồng thời** | Mục tiêu kiểm thử: **50+ POS session** đồng thời với ngưỡng phản hồi đã thống nhất; cần sizing hạ tầng trước triển khai. | Ổn định khi mở rộng chuỗi nhiều cửa hàng. |
| **NFR10** | **Đầy đủ dấu vết kiểm toán** | Lưu log/chứng từ theo chính sách lưu trữ **7 năm** của doanh nghiệp và quy định áp dụng; cơ chế bất biến cần thiết kế, phân quyền, sao lưu riêng. | Đáp ứng thanh tra thuế và kiểm toán nội bộ. |

---

# Ánh xạ yêu cầu với Odoo

| Mã | Tên yêu cầu | Module Odoo | Chức năng Odoo | Cấu hình cần thiết | Kết quả hệ thống kỳ vọng |
| :---- | :---- | :---- | :---- | :---- | :---- |
| **FR01** | Kiểm soát tiền đầu ca | Point of Sale | `Opening Cash Control` | Bật **Cash Control** trong POS Settings; định nghĩa float mặc định. | Thu ngân phải đếm và xác nhận tiền xu/tiền giấy trước khi mở khóa máy. |
| **FR02** | Điều hướng danh mục | Point of Sale | `POS Product Categories` | Ánh xạ danh mục nội bộ sang cây POS; tải biểu tượng. | Giao diện POS có nút danh mục trực quan để lọc một chạm. |
| **FR03** | Thanh toán bằng mã vạch | Point of Sale / Inventory | `Barcode Rules & Scanner Integration` | Gán mã EAN-13 cho sản phẩm; bật **Barcode App**. | Quét mã vạch tự thêm hàng và tăng số lượng trong giỏ. |
| **FR04** | Quản lý phương thức thanh toán | Point of Sale / Accounting | `Payment Methods & Journals` | Cấu hình Cash, Bank, Card gắn với Journal G/L. | Thu ngân bấm nút phương thức, hệ thống tính tiền thối. |
| **FR05** | Trừ kho thời gian thực | Inventory | `Stock Operations (WH/OUT)` | Đặt Product Type là **Storable**; cấu hình location kho cửa hàng. | Xác nhận đơn tạo phiếu xuất (`WH/OUT`) chuyển hàng sang location Khách hàng. |
| **FR06** | Receipt & chứng từ email | Point of Sale / Invoicing | `Receipt Header/Footer, Email Receipt & Invoice` | Cấu hình receipt, email gửi đi, chính sách đổi trả, máy in; bật invoicing nếu khách cần invoice. | In receipt; gửi receipt hoặc invoice qua email theo thao tác/cấu hình. |
| **FR07** | Kiểm soát tiền cuối ca | Point of Sale / Accounting | `Closing Control & Session Audit` | Bật **Closing Cash Control**; bắt buộc đếm theo mệnh giá. | Hệ thống so tiền đếm thực tế với tổng kỳ vọng và ghi chênh lệch. |
| **FR08** | Hạch toán chênh lệch tiền | Accounting | `Cash Difference Expense/Income` | Gắn Journal tiền mặt POS với **Tài khoản Lãi/Lỗ tiền mặt** (`632000` / `732000`). | Thiếu/thừa không giải thích được tự ghi vào tài khoản chênh lệch. |
| **FR09** | Đổi/trả tại POS | Point of Sale | `POS Refund Workflow` | Bật **Refunds** trong POS Settings; cho phép tra đơn theo mã vạch hóa đơn. | Thu ngân tải hóa đơn gốc, chọn hàng trả và hoàn tiền. |
| **FR10** | Nhập lại kho | Inventory | `Incoming Stock Move (Return)` | Cấu hình location trả hàng là kệ cửa hàng hoặc khu cách ly. | Refund hợp lệ sinh stock move nhập, tăng tồn kho cửa hàng. |
| **FR11** | Liên kết khách hàng CRM | Contacts / POS | `Partner Master Integration` | Bật chọn khách trên POS; đồng bộ trường liên hệ. | Thu ngân gắn khách vào giỏ, lịch sử mua cập nhật hồ sơ khách. |
| **FR12** | Giá theo hạng thành viên | Sales / POS | `Pricelists, Loyalty & Discounts` | Kích hoạt **Pricelists** trong POS; gán pricelist/chương trình loyalty cho hạng khách thường, thành viên, VIP. | Giá/ưu đãi trong giỏ tự cập nhật theo hạng khách và chương trình đang hiệu lực. |
| **FR13** | Thu/chi tiền mặt | Point of Sale / Accounting | `Cash In/Out (Put Money In / Take Out)` | Bật nút Cash In/Out trong cài đặt giao diện POS. | Thu/chi ngoài bán hàng cập nhật số dư két mà không làm sai doanh số. |
| **FR14** | Thuế bán hàng tự động | Accounting | `Tax Templates (Sales Tax 10%)` | Gán Customer Taxes cho Product Template; chọn giá đã gồm thuế. | Hệ thống tự tính giá gốc, thuế và tổng trên hóa đơn. |
| **FR15** | Xuất hóa đơn trực tiếp | Invoicing / Accounting | `POS Direct Invoicing` | Tick **Invoicing** trong POS Settings; cấu hình Journal Customer Invoice. | Bấm "Invoice" tạo hóa đơn thuế chính thức và ghi bút toán A/R. |
| **FR16** | Hạch toán COGS | Accounting / Inventory | `Automated Inventory Valuation` | Đặt valuation Product Category là **Automated**; cấu hình tài khoản stock input/output/valuation và quy trình hạch toán. | Stock move được định giá sinh bút toán COGS/tài sản tồn kho theo cấu hình. |
| **FR17** | Phân quyền ghi đè | Point of Sale | `POS Access Rights / Employee PIN` | Giới hạn thao tác theo role; cấu hình PIN nhân viên/quản lý nếu phiên bản hỗ trợ. | Thu ngân không tự thực hiện thao tác bị hạn chế; quản lý có quyền duyệt theo cấu hình. |
| **FR18** | Bổ sung hàng theo ngưỡng | Inventory / Purchase | `Reordering Rules (Min/Max)` | Đặt Min/Max, route và nguồn bổ sung: vendor (**Buy**) hoặc kho trung tâm (**Resupply from**). | Tồn dưới Min tạo đề xuất RFQ/PO hoặc nhu cầu chuyển kho theo route. |
| **FR19** | Báo cáo tổng hợp session | Point of Sale / Reporting | `POS Session Z-Report & Details` | Cấu hình báo cáo PDF Sales Details trong menu POS Reporting. | Quản lý in báo cáo tài chính tổng hợp của session khi đóng. |
| **FR20** | Khả năng chạy offline | Point of Sale | `Offline-capable POS` | Dùng phiên bản/trình duyệt/thiết bị được hỗ trợ; kiểm thử mất-kết-nối và đồng bộ trước go-live. | POS xử lý các tác vụ offline được hỗ trợ, sau đó đồng bộ đơn khi có mạng lại. |

---

# Phân tích giải pháp Odoo

**Câu hỏi bắt buộc của đề: Vì sao POS không chỉ là một màn hình thu ngân mà là một phần của hệ thống ERP?**
Vì mỗi giao dịch POS đồng thời là một sự kiện kho (xuất hàng), một sự kiện kế toán (doanh thu, thuế, tiền, giá vốn) và một sự kiện khách hàng (lịch sử mua, điểm thưởng). POS chỉ là điểm nhập dữ liệu, còn dữ liệu chảy sang Inventory, Accounting, Sales/CRM trên cùng một CSDL, nên không còn nhập liệu lặp hay đối soát thủ công.

```
                              ┌───────────────────────────┐
                              │     Odoo Core Database    │
                              └─────────────┬─────────────┘
                                            │
     ┌────────────────┬─────────────────────┼─────────────────────┬────────────────┐
     ▼                ▼                     ▼                     ▼                ▼
┌──────────────┐┌──────────────┐┌─────────────────┐┌─────────────────┐┌─────────────────┐
│ Point of Sale││ Inventory    ││ Accounting      ││ Sales & CRM     ││ Products Master │
├──────────────┤├──────────────┤├─────────────────┤├─────────────────┤├─────────────────┤
│• Thanh toán  ││• Tồn kho     ││• G/L tự động    ││• CRM khách hàng ││• Barcode (EAN)  │
│• Cash Control││• Stock Pick  ││• COGS & Doanh thu││• Pricelist     ││• POS Category   │
│• Offline     ││• Reordering  ││• Đối soát tiền  ││• Điểm thưởng    ││• Mẫu thuế       │
└──────────────┘└──────────────┘└─────────────────┘└─────────────────┘└─────────────────┘
```

### 1. Point of Sale (module POS)

* **Mục đích:** máy thao tác chính cho bán lẻ, giao diện cảm ứng cực nhanh cho thu ngân.
* **Tính năng chính:** Cash Control (mở/đóng ca), quét mã vạch, chia thanh toán, in receipt, xuất invoice, đổi/trả, khả năng offline theo phiên bản/cấu hình.
* **Dữ liệu sinh ra:** POS Session (`pos.session`), POS Order (`pos.order`), POS Order Line (`pos.order.line`), Payment (`pos.payment`), log Cash In/Out.
* **Điểm tích hợp:**
  * **Sang Inventory:** tạo/cập nhật stock move theo cấu hình operation type, sản phẩm storable và xử lý đơn.
  * **Sang Accounting:** tổng hợp bút toán POS theo session; COGS phụ thuộc automated valuation và cấu hình tài khoản.
  * **Sang CRM/Contacts:** gắn lịch sử mua và điểm thưởng vào hồ sơ khách.
* **Lợi ích ERP:** giảm thao tác tại quầy, tăng khả năng truy vết theo session, giảm gián đoạn khi mất mạng trong phạm vi offline đã kiểm thử.

### 2. Inventory (module Kho)

* **Mục đích:** quản lý tồn kho vật lý, location, dịch chuyển hàng và bổ sung tự động giữa kệ cửa hàng và kho.
* **Tính năng chính:** theo dõi đa location (`Physical Locations/Store1`), định giá tồn kho liên tục tự động, Reordering Rule (Min/Max), chuyển kho bằng mã vạch, điều chỉnh tồn kho.
* **Dữ liệu sinh ra:** Stock Picking (`stock.picking`), Stock Move (`stock.move`), Stock Quant (`stock.quant`), Valuation Layer (`stock.valuation.layer`), Reordering Rule (`stock.warehouse.orderpoint`).
* **Điểm tích hợp:**
  * **Từ POS:** nhận yêu cầu giữ hàng và thực thi xuất kho.
  * **Sang Accounting:** đưa valuation layer vào tài khoản tài sản tồn kho.
  * **Sang Procurement:** theo route cấu hình, Reordering Rule tạo RFQ/PO hoặc nhu cầu bổ sung/chuyển kho.
* **Lợi ích ERP:** cập nhật tồn kho theo stock move, hỗ trợ phát hiện chênh lệch và bổ sung hàng theo ngưỡng.

### 3. Accounting (module Kế toán FI/CO)

* **Mục đích:** ghi nhận, tổng hợp, báo cáo mọi giao dịch tài chính từ cửa hàng theo chuẩn bút toán kép.
* **Tính năng chính:** Sổ cái (G/L), sổ phụ phải thu (A/R), ghi nhận doanh thu & COGS tự động, quản lý thuế, đối soát ngân hàng, kế toán chênh lệch tiền mặt.
* **Dữ liệu sinh ra:** Journal Entry (`account.move`), Journal Item (`account.move.line`), Customer Invoice (`account.move` loại `out_invoice`), Payment (`account.payment`).
* **Điểm tích hợp:**
  * **Từ POS:** tổng hợp doanh số session vào sổ cái cho tiền mặt, ngân hàng, doanh thu, thuế, chênh lệch tiền mặt.
  * **Từ Inventory:** nhận bút toán Nợ COGS, Có Tài sản tồn kho theo từng stock move.
* **Lợi ích ERP:** không còn bút toán tay, báo cáo tài chính (P&L, Bảng cân đối) liên tục, kiểm toán tiền mặt ngay lập tức.

### 4. Sales & CRM

* **Mục đích:** quản lý pipeline khách, cấu trúc giá theo khách, khuyến mãi, tích điểm và đơn hàng B2B.
* **Tính năng chính:** Pricelist theo hạng khách, quy tắc tiền tệ, chương trình khuyến mãi, theo dõi điểm thưởng, chuyển báo giá thành đơn hàng.
* **Dữ liệu sinh ra:** Sales Order (`sale.order`), Sales Order Line (`sale.order.line`), Pricelist (`product.pricelist`), quy tắc Loyalty.
* **Điểm tích hợp:**
  * **Sang POS:** cung cấp giá khuyến mãi, chiết khấu khách hàng, quy tắc tích điểm cho máy thu ngân.
  * **Từ POS:** nhận lịch sử mua hàng, cập nhật giá trị vòng đời khách hàng.
* **Lợi ích ERP:** thực thi chiến lược giá tự động, đúng quy định, tăng giữ chân khách.

### 5. Contacts (Dữ liệu đối tác)

* **Mục đích:** một kho dữ liệu trung tâm duy nhất cho khách hàng, nhà cung cấp, đối tác.
* **Tính năng chính:** kiến trúc Business Partner thống nhất (khách lẻ B2C, doanh nghiệp B2B, nhà cung cấp), quản lý địa chỉ, hạn mức công nợ, phân loại thuế.
* **Dữ liệu sinh ra:** Partner (`res.partner`) gồm thông tin liên hệ, tài khoản đối chiếu A/R, điều khoản thanh toán.
* **Điểm tích hợp:** cấp thuộc tính khách, trạng thái miễn thuế, tài khoản A/R cho POS / Sales / Invoicing.
* **Lợi ích ERP:** không trùng hồ sơ khách giữa các kênh, hợp nhất dữ liệu khách omnichannel.

### 6. Products (Dữ liệu sản phẩm)

* **Mục đích:** kho trung tâm cho thuộc tính, giá vốn, giá bán, mã vạch, danh mục, thông số tồn kho.
* **Tính năng chính:** Product Template (`product.template`) và Variant (`product.product`), mã vạch EAN-13, ánh xạ POS Category, quản lý đơn vị tính (UoM), ánh xạ thuế.
* **Dữ liệu sinh ra:** Product (`product.product`), cây danh mục (`pos.category`, `product.category`), Barcode Rule.
* **Điểm tích hợp:**
  * **Sang POS & Sales:** cung cấp giá, mã vạch, hình ảnh, ánh xạ danh mục giao diện.
  * **Sang Inventory & Accounting:** quyết định phương pháp định giá tồn kho (FIFO/AVCO/Standard) và tài khoản tài sản/thu nhập/chi phí.
* **Lợi ích ERP:** quản trị sản phẩm tập trung, giá bán nhất quán, quét mã vạch không sai sót.

---

# Thiết kế dữ liệu nền

Để demo vận hành thực tế cho **Tiệm bánh Tiffany** (`Tiffany Central`), cần cấu hình bộ dữ liệu chủ sau trong Odoo (đề yêu cầu tối thiểu 5 sản phẩm và 3 khách hàng; bộ dữ liệu dưới đây vượt yêu cầu).

### 10 sản phẩm bán lẻ

| STT | Tên sản phẩm | Mã nội bộ | POS Category | Mã vạch EAN-13 | Giá vốn | Giá bán | Thuế KH | Phương pháp định giá |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| **P01** | Bánh kem sinh nhật chocolate 18 cm | `CAKE-CHOC-18` | Bánh kem đặt trước | `5901234100018` | 300.000 ₫ | 650.000 ₫ | VAT 10% | Automated (AVCO) |
| **P02** | Bánh mì bơ tỏi | `BREAD-GAR-02` | Bánh mì tươi | `5901234100025` | 12.000 ₫ | 35.000 ₫ | VAT 10% | Automated (AVCO) |
| **P03** | Bánh su kem vani | `CHOUX-VAN-03` | Bánh ngọt | `5901234100032` | 25.000 ₫ | 60.000 ₫ | VAT 10% | Automated (AVCO) |
| **P04** | Croissant bơ | `CROI-BUT-04` | Bánh mì tươi | `5901234100049` | 18.000 ₫ | 45.000 ₫ | VAT 10% | Automated (AVCO) |
| **P05** | Tiramisu hũ | `TIRA-CUP-05` | Bánh lạnh | `5901234100056` | 35.000 ₫ | 80.000 ₫ | VAT 10% | Automated (AVCO) |
| **P06** | Cookie hạnh nhân | `COOKIE-ALM-06` | Bánh quy | `5901234100063` | 10.000 ₫ | 25.000 ₫ | VAT 10% | Automated (AVCO) |
| **P07** | Brownie chocolate | `BROWN-CHOC-07` | Bánh ngọt | `5901234100070` | 20.000 ₫ | 50.000 ₫ | VAT 10% | Automated (AVCO) |
| **P08** | Bánh bông lan trứng muối | `SPONGE-SALT-08` | Bánh ngọt | `5901234100087` | 40.000 ₫ | 90.000 ₫ | VAT 10% | Automated (AVCO) |
| **P09** | Cà phê sữa đá | `COFFEE-MILK-09` | Đồ uống | `5901234100094` | 15.000 ₫ | 35.000 ₫ | VAT 10% | Automated (AVCO) |
| **P10** | Trà đào cam sả | `TEA-PEACH-10` | Đồ uống | `5901234100100` | 18.000 ₫ | 40.000 ₫ | VAT 10% | Automated (AVCO) |

> Lưu ý khi demo: đề yêu cầu có Product Type, Product Image (nếu dùng trong POS), Barcode. Nhớ tải ảnh sản phẩm và tick **Available in POS**.

### 5 khách hàng (`res.partner`)

| STT | Tên khách hàng | Loại đối tác | Email | Điện thoại | Tài khoản đối chiếu A/R | Hạn mức công nợ |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| **C01** | Khách lẻ vãng lai | Cá nhân (bán lẻ) | `walkin@tiffanybakery.vn` | N/A | `131100` (A/R Trade) | 0 ₫ |
| **C02** | Công ty Hoa Mai | Doanh nghiệp (đặt tiệc) | `contact@hoamai.vn` | +84 28 3822 0102 | `131100` (A/R Trade) | 25.000.000 ₫ |
| **C03** | Trường Mầm non Mặt Trời | Doanh nghiệp (đặt bánh sự kiện) | `events@mattroikids.vn` | +84 28 3822 0103 | `131100` (A/R Trade) | 15.000.000 ₫ |
| **C04** | Nguyễn Minh Anh (thành viên VIP) | Cá nhân (B2C) | `minhanh@gmail.com` | +84 90 123 4567 | `131100` (A/R Trade) | 3.000.000 ₫ |
| **C05** | Văn phòng BrightWorks | Doanh nghiệp (tea-break) | `admin@brightworks.vn` | +84 28 3822 0105 | `131100` (A/R Trade) | 30.000.000 ₫ |

### Dữ liệu thiết lập POS (`pos.config`)

| **Tên POS:** `Tiffany Central Counter`
| **Kho gán:** `Tiffany Central Warehouse` (`TF`)
| **Operation Type:** `TF POS Orders` (`TF/OUT`)
| **Location tồn kho mặc định:** `Physical Locations/Tiffany Central/Stock`

* **Thu ngân được gán:** Cashier Alice, Cashier Bob
* **Quản lý được gán:** Store Manager Carol
* **Phần cứng kết nối:** máy quét mã vạch USB (giả lập bàn phím), máy in USB ESC/POS, relay ngăn kéo tiền

### Dữ liệu thiết lập kho (`stock.warehouse` & `stock.location`)

* **Tên kho:** Tiffany Central Warehouse (`TF`)
* **Mã kho:** `TF`
* **View Location:** `Physical Locations/TF`
* **Location tồn kho nội bộ:** `Physical Locations/TF/Stock`
* **Location xuất POS:** `Physical Locations/TF/Output`
* **Location khách hàng:** `Physical Locations/Customers`
* **Location phế phẩm/cách ly hàng trả:** `Virtual Locations/Scrap`

### Reordering Rules (`stock.warehouse.orderpoint`)

| Mã | Sản phẩm | Location | Số lượng tối thiểu | Số lượng tối đa | Bội số đặt hàng | Lead time |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| **RR01** | Bánh kem sinh nhật chocolate 18 cm | `TF/Stock` | 3 | 10 | 1 | 1 ngày |
| **RR02** | Bánh su kem vani | `TF/Stock` | 10 | 50 | 10 | 1 ngày |
| **RR03** | Croissant bơ | `TF/Stock` | 15 | 60 | 10 | 1 ngày |
| **RR04** | Cà phê sữa đá | `TF/Stock` | 20 | 80 | 10 | 1 ngày |

---

# Hướng dẫn cấu hình

Để dựng môi trường cửa hàng TO-BE trên Odoo Enterprise/CE, thực hiện các bước sau (tên menu có thể khác đôi chút tùy phiên bản Odoo):

### 1. Cấu hình Sản phẩm & Danh mục

1. Vào **Inventory > Configuration > Product Categories**.
2. Tạo danh mục nội bộ `All / Bakery Products`. Đặt **Inventory Valuation** = `Automated` và **Costing Method** = `Average Cost (AVCO)`.
3. Vào **Point of Sale > Configuration > POS Product Categories**. Tạo các danh mục gốc: `Bánh kem đặt trước`, `Bánh mì tươi`, `Bánh ngọt`, `Đồ uống`.
4. Vào **Point of Sale > Products > Products**. Tạo sản phẩm `Bánh kem sinh nhật chocolate 18 cm`:
   * **Product Type:** `Storable Product`
    * **Sales Price:** `650.000 ₫`, **Cost:** `300.000 ₫`
   * **Customer Tax:** `VAT 10% Sales`
   * **Barcode:** `5901234100018`
   * Tick **Available in POS**
    * Gán **Category**: `Bánh kem đặt trước`

### 2. Cấu hình máy POS

1. Vào **Point of Sale > Configuration > Point of Sale**, bấm **Create**.
2. Đặt **POS Name** = `Tiffany Central Counter`.
3. Mục **Point of Sale Interface**: tick **Barcodes**, chọn Barcode Nomenclature `Default Nomenclature`.
4. Mục **Accounting**:
   * Đặt **Default Sales Journal** = `POS Sales Journal`.
   * Tick **Prefill Cash Payment**, bật **Cash Control**.
5. Mục **Inventory**:
    * Đặt **Operation Type** = `Tiffany Central: POS Orders`.
    * Đặt **Default Outbound Location** = `TF/Stock`.
6. Mục **Payments**: thêm các phương thức `Cash`, `Bank Card`, `Customer Account`.

### 3. Cấu hình Thuế & Bảng giá

1. Vào **Accounting > Configuration > Taxes**. Đảm bảo `VAT 10% Sales` có **Tax Computation** = `Percentage of Price`.
2. Vào **Point of Sale > Products > Pricelists**. Tạo pricelist `Retail Public Pricelist (VND)` và đặt tiền tệ `VND`.
3. Thêm Pricing Rule: chọn **All Products**, **Discount** = `0%`.
4. Tạo pricelist thứ hai `VIP Customer Pricelist`: **Discount** = `10%` cho mọi mặt hàng với khách VIP được gắn thẻ.

### 4. Cấu hình Payment Methods

1. Vào **Point of Sale > Configuration > Payment Methods**, bấm **Create**.
2. **Phương thức 1: Cash**
   * **Name:** `Cash`
    * **Journal:** `Cash (POS TF)`
   * **Identify Customer** = Optional
3. **Phương thức 2: Bank Card**
   * **Name:** `Bank Card / Terminal`
    * **Journal:** `Bank Clearing (POS TF)`
   * **Intermediary Account:** `201100 POS Clearing Account`

### 5. Cấu hình Kho & Location

1. Vào **Inventory > Configuration > Warehouses**. Tạo kho `Tiffany Central Warehouse`, tên viết tắt `TF`.
2. Vào **Inventory > Configuration > Locations**. Bật **Storage Locations** trong Settings.
3. Kiểm tra cấu trúc:
    * `Physical Locations / TF / Stock` (Internal Location)
    * `Physical Locations / TF / Output` (Internal Location)
   * `Physical Locations / Customers` (Customer Location)

### 6. Quyền truy cập & Bảo mật

1. Vào **Settings > Users & Companies > Users**.
2. Sửa người dùng Thu ngân (`Cashier Alice`):
   * **Point of Sale:** `User`
   * **Inventory:** `User`
   * **Accounting:** `None`
3. Sửa người dùng Quản lý (`Manager Carol`):
   * **Point of Sale:** `Administrator`
   * **Inventory:** `Administrator`
   * **Accounting:** `Billing / Accountant`

---

# Quy trình bán hàng tại điểm bán

**Luồng dữ liệu (theo đề):** Customer → POS Order → Payment → Receipt → Inventory ↓ → Accounting/Revenue

### Phân tích từng bước

```
[1. Thu ngân đăng nhập & mở Session] ──> [2. Đếm & nhập tiền đầu ca (5.000.000 ₫)]
                                                      │
                                                      ▼
[4. Thanh toán] <── [3. Quét mã vạch EAN-13 / Chạm lưới sản phẩm]
       │
       ▼
[5. Xác nhận thanh toán] ──> [6. In hóa đơn nhiệt] ──> [7. Tự tạo Stock Move & hạch toán G/L]
```

1. **Mở Session:** thu ngân đăng nhập Odoo POS và bấm **New Session**. Hệ thống buộc hiện màn hình **Opening Cash Control**. Thu ngân đếm tiền trong két (5.000.000 ₫ do kế toán cấp), nhập số lượng từng mệnh giá và bấm **Set Opening Cash**.
2. **Lập giỏ hàng & quét mã vạch:** khách mua 1x `Bánh kem sinh nhật chocolate 18 cm` (650.000 ₫) và 1x `Bánh su kem vani` (60.000 ₫). Thu ngân quét mã EAN-13 bằng máy quét USB. Giao diện POS thêm sản phẩm, áp VAT 10% và tính **Tổng phải trả = 781.000 ₫** (710.000 ₫ chưa thuế + 71.000 ₫ VAT).
3. **Thu tiền:** thu ngân bấm **Payment**. Khách đưa 800.000 ₫ tiền mặt. Thu ngân chọn **Cash**, gõ `800000`, Odoo tự tính **Tiền thối = 19.000 ₫**.
4. **Xác nhận & in hóa đơn:** thu ngân bấm **Validate**. Odoo POS tạo đơn (`POS/00102`), in hóa đơn nhiệt ESC/POS, mở ngăn kéo tiền qua relay và sẵn sàng cho khách tiếp theo.
5. **Các tác động nền của hệ thống:**
   * **Dịch chuyển kho:** Odoo Inventory tạo/cập nhật phiếu xuất theo operation type cấu hình, trừ 1 bánh kem và 1 bánh su kem từ `TF/Stock`.
   * **Bút toán kế toán:** Odoo Accounting tạo bút toán thời gian thực:
     * **Nợ:** `Cash (POS)` 781.000 ₫
     * **Có:** `Sales Revenue` 710.000 ₫
     * **Có:** `Sales Tax Payable (VAT 10%)` 71.000 ₫
     * **Nợ:** `COGS Account` 325.000 ₫ (300.000 ₫ bánh kem + 25.000 ₫ bánh su kem), nếu định giá tự động được cấu hình
     * **Có:** `Stock Valuation Asset` 325.000 ₫

### Rủi ro vận hành & biện pháp kiểm soát

| Rủi ro vận hành | Tác động kinh doanh | Biện pháp hệ thống |
| :---- | :---- | :---- |
| **Thu ngân lấy tiền** | Thất thoát tài chính, thiếu tiền không giải thích được. | Bắt buộc Opening/Closing Cash Control; đếm tiền cuối ca ở chế độ "mù". |
| **Thu ngân tự giảm giá** | Bào mòn biên lợi nhuận. | Giới hạn quyền giảm giá/sửa giá theo role; dùng PIN quản lý nếu phiên bản/cấu hình hỗ trợ. |
| **Bán hàng không quét (thất thoát tồn)** | Chênh lệch tồn kho, mất hàng không ghi nhận. | Bắt buộc quét mã vạch tốc độ cao; kiểm tra hóa đơn chi tiết. |
| **Mất mạng khi thanh toán** | Máy treo, mất đơn, khách phàn nàn. | Kiểm thử offline trên thiết bị/trình duyệt triển khai; xác nhận tác vụ hỗ trợ và quy trình đồng bộ lại. |

### Tình huống ngoại lệ

1. **Mất mạng:** POS tiếp tục các tác vụ offline được phiên bản/trình duyệt/thiết bị hỗ trợ. Đơn lưu cục bộ và in cục bộ chỉ là kịch bản cần kiểm thử trước go-live; khi có mạng, thực hiện đồng bộ và đối chiếu các đơn chờ.
2. **Khách yêu cầu hóa đơn B2B:** thu ngân bấm nút **Invoice** trên màn hình thanh toán POS, chọn/tạo khách B2B (`Công ty Hoa Mai`) và xác nhận. Hệ thống tự tạo `Customer Invoice` trong module Accounting theo cấu hình.

### Sơ đồ Mermaid: Quy trình bán hàng POS

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Khách hàng
    actor Cashier as Thu ngân
    participant POS as Odoo POS
    participant INV as Odoo Inventory
    participant ACC as Odoo Accounting

    Note over Cashier, POS: Bắt đầu ca sáng
    Cashier->>POS: Mở Session mới & đếm tiền đầu ca (5.000.000 ₫)
    Note over POS,ACC: Bút toán phụ thuộc cash-control/journal configuration

    Note over Customer, Cashier: Quy trình thanh toán
    Customer->>Cashier: Mang hàng đến quầy
    Cashier->>POS: Quét mã vạch (EAN-13)
    POS->>POS: Tính tiền chưa thuế, VAT 10% & tổng (781.000 ₫)
    Customer->>Cashier: Đưa tiền mặt (800.000 ₫)
    Cashier->>POS: Chọn 'Cash' & nhập 800.000 ₫
    POS->>POS: Tính tiền thối (19.000 ₫)
    Cashier->>POS: Bấm 'Validate Order'

    Note over POS, ACC: Hệ thống tự thực thi
    POS->>INV: Tạo/cập nhật stock move theo cấu hình POS–Inventory
    INV->>INV: Cập nhật tồn kho theo operation type
    POS->>ACC: Hạch toán POS theo session/journal configuration
    INV->>ACC: Hạch toán COGS nếu automated valuation được cấu hình
    POS-->>Cashier: In hóa đơn nhiệt & mở ngăn kéo tiền
    Cashier->>Customer: Giao bánh, hóa đơn & tiền thối (19.000 ₫)
```

---

# Quy trình đổi trả hàng

**Luồng dữ liệu (theo đề):** Original Order → Refund/Return → Inventory ↑ → Accounting/Revenue Adjustment

### Phân tích từng bước

Đổi/trả là nghiệp vụ rủi ro cao, cần theo dõi kiểm toán chặt và tự nhập lại kho:

```
[1. Khách đưa hóa đơn & hàng] ──> [2. Thu ngân tìm đơn POS gốc]
                                              │
                                              ▼
[4. Chọn hình thức hoàn tiền & Validate] <── [3. Chọn hàng & số lượng trả]
       │
       ▼
[5. In phiếu hoàn & chi tiền mặt] ──> [6. Tự nhập lại kho & ghi giảm doanh thu]
```

1. **Yêu cầu hoàn tiền:** khách báo lỗi chất lượng với 1x `Bánh su kem vani` (hoàn 60.000 ₫ + 6.000 ₫ VAT = 66.000 ₫) kèm hóa đơn gốc `POS/00102`.
2. **Tra cứu đơn:** thu ngân bấm nút **Refund** trên POS, quét mã vạch hóa đơn và tải đơn `POS/00102`.
3. **Chọn hàng & duyệt:** nhân viên chọn `Bánh su kem vani`, đặt số lượng trả `-1`, ghi lý do ("Sản phẩm không đạt chất lượng"). Quản lý duyệt theo quyền; PIN chỉ áp dụng nếu cấu hình hỗ trợ.
4. **Xác nhận & chi trả:** nhân viên chọn hình thức hoàn **Cash**, bấm **Validate**, đưa 66.000 ₫ cho khách và in phiếu hoàn.
5. **Các tác động nền của hệ thống:**
    * **Xử lý hàng hoàn:** bánh tươi đã rời quầy không nhập lại hàng bán. Nhân viên đưa vào location cách ly/phế phẩm, ghi nhận nguyên nhân để bếp và quản lý chất lượng xử lý.
   * **Điều chỉnh kế toán:** Odoo Accounting tạo bút toán đảo:
     * **Nợ:** `Sales Revenue / Returns Account` 60.000 ₫
     * **Nợ:** `Sales Tax Payable (VAT 10%)` 6.000 ₫
     * **Có:** `Cash (POS)` 66.000 ₫
     * Việc đảo giá vốn hoặc xử lý phế phẩm phụ thuộc cấu hình định giá và quy trình kiểm kê của tiệm.

### Rủi ro vận hành & biện pháp kiểm soát

| Rủi ro vận hành | Tác động kinh doanh | Biện pháp hệ thống |
| :---- | :---- | :---- |
| **Trả hàng gian lận (không có đơn gốc)** | Mất tiền trực tiếp do khách/nhân viên gian dối. | Chính sách yêu cầu tra đơn gốc khi có thể; ngoại lệ không có đơn cần quyền quản lý và lý do. |
| **Nhập lại hàng hỏng/lỗi** | Bán hàng lỗi cho khách kế tiếp. | Hệ thống yêu cầu chọn Return Location (`Stock` hoặc `Scrap/Quarantine`). |
| **Thu ngân thông đồng hoàn tiền khống** | Tạo hoàn tiền giả để lấy tiền. | Giới hạn quyền refund, yêu cầu quản lý duyệt theo role/PIN nếu được cấu hình, rà soát log session. |

### Sơ đồ Mermaid: Quy trình đổi/trả

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Khách hàng
    actor Cashier as Thu ngân
    participant POS as Odoo POS
    participant INV as Odoo Inventory
    participant ACC as Odoo Accounting

    Customer->>Cashier: Đưa hàng trả & hóa đơn gốc
    Cashier->>POS: Bấm 'Refund' & quét mã vạch hóa đơn
    POS->>POS: Tải đơn gốc (POS/00102)
    Cashier->>POS: Chọn hàng (Bánh su kem) & đặt SL = -1
    POS->>POS: Kiểm tra quyền duyệt hoàn tiền
    Cashier->>POS: Quản lý duyệt theo role/PIN nếu được cấu hình
    Cashier->>POS: Chọn hình thức hoàn 'Cash' (66.000 ₫)
    Cashier->>POS: Bấm 'Validate Refund'

    Note over POS, ACC: Hệ thống tự đảo bút toán
    POS->>INV: Tạo stock move trả theo cấu hình return location
    INV->>INV: Đưa hàng hoàn vào khu cách ly/phế phẩm theo chính sách
    POS->>ACC: Điều chỉnh doanh thu/thuế theo cấu hình accounting
    INV->>ACC: Điều chỉnh COGS nếu automated valuation được cấu hình
    POS-->>Cashier: In phiếu hoàn & mở ngăn kéo tiền
    Cashier->>Customer: Đưa tiền hoàn (66.000 ₫) & phiếu hoàn
```

---

# Phân tích tích hợp

Sức mạnh cốt lõi của Odoo POS là tích hợp dữ liệu native, thời gian thực giữa front-office và back-office. **Tổng quan tích hợp (theo đề):** Purchase → Inventory → POS → Accounting.

```
┌─────────────────────────────────────────────────────────────────────┐
│                      Module Odoo Point of Sale                      │
└───────┬───────────────┬───────────────┬───────────────┬─────────────┘
        ▼               ▼               ▼               ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│  Inventory  │ │ Accounting  │ │ Sales & CRM │ │Customer Data│
├─────────────┤ ├─────────────┤ ├─────────────┤ ├─────────────┤
│• Stock Move │ │• Doanh thu/ │ │• Pricelist  │ │• Lịch sử CRM│
│• Cập nhật   │ │  Thuế       │ │• Khuyến mãi │ │• Điểm thưởng│
│  Quant      │ │• Ghi COGS   │ │• Hóa đơn B2B│ │• Hạn mức    │
│• Min/Max    │ │• Cash Ctrl  │ │             │ │  công nợ    │
└─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘
```

### Cơ chế tích hợp chi tiết

#### 1. POS ↔ Inventory

* **Kích hoạt:** thu ngân bấm **Validate** giao dịch hoặc đổi/trả trên POS.
* **Luồng dữ liệu:** payload `pos.order` đẩy ID sản phẩm, số lượng, ID kho cửa hàng vào engine `stock.picking`.
* **Tác động:** với sản phẩm storable và operation type phù hợp, hệ thống tạo/cập nhật stock move từ `TF/Stock` theo luồng xuất POS, rồi cập nhật `stock.quant` khi move được xử lý. Điều này giảm độ trễ tồn kho so với nhập tay.

#### 2. POS ↔ Accounting

* **Kích hoạt:** đóng POS Session hoặc xác nhận một đơn có xuất hóa đơn.
* **Luồng dữ liệu:** doanh số tổng hợp theo session, số tiền theo phương thức thanh toán và tổng thuế chuyển thành lô bút toán `account.move`.
* **Tác động:** theo chart of accounts của công ty, session có thể hạch toán Tiền mặt/Ngân hàng clearing, Doanh thu và Thuế. COGS/Tài sản tồn kho phát sinh khi automated valuation và tài khoản stock được cấu hình. Các mã `111100`, `511100`, `333100`, `632000`, `156100` chỉ là ví dụ.

#### 3. POS ↔ Sales & CRM

* **Kích hoạt:** lập giỏ hàng và chọn khách trên giao diện POS.
* **Luồng dữ liệu:** ID `res.partner` gắn với `pos.order`, kéo theo `product.pricelist` và quy tắc loyalty được gán.
* **Tác động:** giỏ hàng áp giá/ưu đãi theo hạng thành viên và chương trình được gán. Điểm thưởng chỉ cập nhật khi Loyalty được kích hoạt, cấu hình và áp dụng cho giao dịch.

#### 4. POS ↔ Customer Master

* **Kích hoạt:** chọn hoặc tạo khách khi thanh toán tại POS.
* **Luồng dữ liệu:** giao diện POS truy vấn và cập nhật bản ghi `res.partner`.
* **Tác động:** hợp nhất giao dịch mua tại cửa hàng vào một hồ sơ CRM, phục vụ marketing cá nhân hóa và hỗ trợ đa kênh.

#### 5. Refund ↔ Inventory

* **Kích hoạt:** xác nhận giao dịch đổi/trả trên POS.
* **Luồng dữ liệu:** dòng đơn âm sinh payload `stock.picking` nhập kho.
* **Tác động:** tạo stock move từ `Customers` về `Scrap/Quarantine` theo tình trạng bánh và chính sách tiệm; không đưa bánh tươi đã rời quầy về hàng bán.

#### 6. Refund ↔ Accounting

* **Kích hoạt:** xác nhận giao dịch đổi/trả trên POS.
* **Luồng dữ liệu:** số tiền hoàn sinh dòng Có trong `account.move`.
* **Tác động:** đảo doanh thu và thuế đã ghi, ghi Có tài khoản Tiền mặt/Ngân hàng, điều chỉnh giá trị tài sản tồn kho/COGS.

#### 7. Purchase → Inventory → POS (bổ sung theo đề)

* **Kích hoạt:** tồn kho cửa hàng chạm Reordering Rule (Min).
* **Luồng:** hệ thống tạo RFQ/PO nháp cho nhà cung cấp, xác nhận PO, nhận hàng (Receipt) vào kho, tồn kho tăng và POS thấy hàng có thể bán.
* **Tác động:** vòng khép kín từ mua hàng đến bán hàng, hạn chế hết hàng.

#### 8. Nhiều Payment Methods & đối soát (bổ sung theo đề)

* Mỗi Payment Method gắn một Journal riêng. Tiền mặt vào Journal Cash, thẻ/QR vào tài khoản Clearing trung gian.
* Khi đóng session, báo cáo tách doanh thu theo từng phương thức. Kế toán đối soát: tiền mặt với số đếm thực tế, thẻ/QR với sao kê ngân hàng/cổng thanh toán.

### Sơ đồ Mermaid: Kiến trúc tích hợp tổng thể

```mermaid
graph TD
    subgraph Front_Office [Front-Office: Máy POS]
        POS[Odoo POS Session / Terminal]
    end

    subgraph Back_Office [Back-Office: Lõi ERP Odoo]
        INV[Module Inventory]
        ACC[Module Accounting]
        CRM[Module Sales / CRM]
        PARTNER[Customer Master Data]
        PURCH[Module Purchase]
    end

    POS -->|1. Xác nhận giỏ / Quét mã vạch| POS
    POS -->|2. Lấy Pricelist & hồ sơ khách| PARTNER
    POS -->|3. Tạo Stock Move WH/OUT| INV
    INV -->|4. Trừ số lượng vật lý| INV
    POS -->|5. Ghi bút toán Doanh thu, Thuế, Tiền| ACC
    INV -->|6. Ghi COGS & Tài sản tồn kho| ACC
    POS -->|7. Cập nhật chi tiêu & điểm thưởng| CRM
    INV -->|8. Tồn thấp kích hoạt Min/Max| PURCH
    PURCH -->|9. Tạo PO nháp gửi nhà cung cấp| PURCH

    style POS fill:#f9f,stroke:#333,stroke-width:2px
    style INV fill:#bbf,stroke:#333,stroke-width:2px
    style ACC fill:#bfb,stroke:#333,stroke-width:2px
```

---

# Bảng sự kiện và chứng từ

| Sự kiện / Chứng từ | Sự kiện nghiệp vụ | Tác động dữ liệu |
| :---- | :---- | :---- |
| POS Order | Khách mua hàng | Tạo giao dịch bán hàng |
| Payment | Khách thanh toán | Cập nhật Cash/Bank/Payment Method |
| Receipt | Hoàn tất giao dịch | Khách nhận chứng từ giao dịch |
| Stock Movement | Hàng được bán | Tồn kho giảm |
| Refund | Đổi/trả hàng | Tồn kho tăng / Điều chỉnh doanh thu |
| POS Session | Ca bán hàng | Tổng hợp session & thanh toán theo phương thức |

---

# Khung KPI

Đề yêu cầu tối thiểu 5 KPI và demo ít nhất 2 Report/Dashboard trực tiếp trên Odoo. Dưới đây là 20 KPI đề xuất (nên chọn 6–8 KPI trọng tâm để trình bày).

**Gợi ý 2 báo cáo để demo trực tiếp:** (1) **Point of Sale > Reporting > Orders** (pivot/graph theo sản phẩm, thu ngân, session); (2) **Inventory > Reporting > Stock** hoặc báo cáo thanh toán theo Payment Method.

### 20 KPI quản trị cửa hàng

| KPI | Nhóm | Tên KPI | Công thức | Mục tiêu | Mục đích / Hành động quản lý |
| :---- | :---- | :---- | :---- | :---- | :---- |
| **KPI01** | Bán hàng | Tổng doanh thu cửa hàng | $\sum \text{Doanh số POS gộp} - \text{Hàng trả}$ | $\ge 400.000.000\ \text{₫} / \text{tháng}$ | Đo thông lượng tài chính tổng của cửa hàng. |
| **KPI02** | Bán hàng | Giá trị đơn hàng trung bình | $\frac{\text{Tổng doanhthu}}{\text{Tổng số đơn}}$ | $\ge 67.000\ \text{₫} / \text{đơn}$ | Tìm cơ hội bán thêm cho thu ngân. |
| **KPI03** | Bán hàng | Số món trên mỗi giao dịch (UPT) | $\frac{\text{Tổng số lượng hàng bán}}{\text{Tổng số đơn}}$ | $\ge 2.5 \text{ món/đơn}$ | Đánh giá độ dày giỏ hàng và combo khuyến mãi. |
| **KPI04** | Bán hàng | Tỷ suất lợi nhuận gộp % | $\frac{\text{Doanh thu} - \text{COGS}}{\text{Doanh thu}} \times 100$ | $\ge 45\%$ | Theo dõi đóng góp biên lợi nhuận của cơ cấu hàng. |
| **KPI05** | Tồn kho | Vòng quay tồn kho | $\frac{\text{COGS quy năm}}{\text{Giá trị tồn kho bình quân}}$ | $\ge 8.0 \times / \text{năm}$ | Đo tốc độ luân chuyển, phát hiện hàng chậm bán. |
| **KPI06** | Tồn kho | Tỷ lệ chính xác tồn kho % | $\frac{\text{Số mục kiểm đếm khớp hệ thống}}{\text{Tổng SKU kiểm đếm}} \times 100$ | $\ge 98.5\%$ | Đánh giá kỷ luật kho và thất thoát. |
| **KPI07** | Tồn kho | Tỷ lệ hết hàng % | $\frac{\text{SKU hết hàng}}{\text{Tổng SKU đang bán}} \times 100$ | $\le 2.0\%$ | Điều chỉnh Reordering Rule để tránh mất doanh số. |
| **KPI08** | Tồn kho | Số ngày tồn kho (DSI) | $\frac{\text{Giá trị tồn kho bình quân}}{\text{COGS mỗi ngày}}$ | $\le 45 \text{ ngày}$ | Tránh chôn vốn lưu động vào hàng tồn. |
| **KPI09** | Khách hàng | Tỷ lệ thu hút khách mới | $\frac{\text{Hồ sơ khách mới tạo}}{\text{Tổng giao dịch POS}}$ | $\ge 15\%$ | Đánh giá mức độ thu thập thông tin khách của thu ngân. |
| **KPI10** | Khách hàng | Tỷ lệ khách quay lại % | $\frac{\text{Giao dịch của khách hiện hữu}}{\text{Tổng giao dịch}} \times 100$ | $\ge 35\%$ | Đo lòng trung thành và giữ chân khách. |
| **KPI11** | Nhân viên | Thông lượng thanh toán của thu ngân | $\frac{\text{Tổng đơn xử lý}}{\text{Tổng giờ làm của thu ngân}}$ | $\ge 20 \text{ đơn/giờ}$ | Đánh giá hiệu suất thu ngân và mức dùng mã vạch. |
| **KPI12** | Nhân viên | Doanh thu trên mỗi thu ngân | $\frac{\text{Doanh thu của thu ngân}}{\text{Số giờ ca}}$ | $\ge 800.000\ \text{₫} / \text{giờ}$ | Căn cứ thưởng hiệu suất và xếp ca. |
| **KPI13** | Thanh toán | Tỷ trọng tiền mặt % | $\frac{\text{Thanh toán tiền mặt}}{\text{Tổng doanh thu}} \times 100$ | Theo dõi xu hướng | Theo dõi chi phí xử lý tiền mặt và tần suất nộp ngân hàng. |
| **KPI14** | Thanh toán | % Chênh lệch tiền mặt | $\frac{\mid \text{Tiền đếm} - \text{Tiền kỳ vọng} \mid}{\text{Tổng tiền mặt thu}} \times 100$ | $\le 0.1\%$ | Phát hiện sai sót đếm tiền hoặc thất thoát khi đóng ca. |
| **KPI15** | Cửa hàng | Doanh thu trên mỗi m² | $\frac{\text{Doanh thu tháng}}{\text{Diện tích bán hàng (m²)}}$ | $\ge 5.000.000\ \text{₫} / \text{m²}$ | Đánh giá hiệu quả sử dụng mặt bằng và trưng bày. |
| **KPI16** | Cửa hàng | Mật độ giỏ hàng giờ cao điểm | $\frac{\text{Doanh thu giờ cao điểm}}{\text{Doanh thu TB giờ thường}}$ | Mục tiêu: $2.5\times$ | Định hướng nhân sự bán thời gian giờ cao điểm. |
| **KPI17** | Chất lượng | Tỷ lệ trả hàng % | $\frac{\text{Tổng giá trị hoàn tiền}}{\text{Tổng doanh thu gộp}} \times 100$ | $\le 3.0\%$ | Phát hiện vấn đề chất lượng hoặc mô tả bán hàng sai. |
| **KPI18** | Chất lượng | Tỷ lệ trả hàng không có đơn gốc % | $\frac{\text{Hàng trả không có đơn gốc}}{\text{Tổng hàng trả}} \times 100$ | **0.0% (bắt buộc)** | Loại bỏ gian lận trả hàng nhờ bắt buộc liên kết hóa đơn. |
| **KPI19** | Hệ thống IT | % Phụ thuộc chế độ offline | $\frac{\text{Đơn xử lý offline}}{\text{Tổng đơn xử lý}} \times 100$ | $\le 1.0\%$ | Cảnh báo mạng cửa hàng kém hoặc sự cố ISP. |
| **KPI20** | Tài chính | Số ngày trung bình đến khi nộp ngân hàng | $\text{Ngày nộp tiền} - \text{Ngày đóng session}$ | $\le 1.0 \text{ ngày}$ | Đẩy nhanh dòng tiền và đối soát ngân quỹ. |

---

# Thách thức mở rộng

### Phân tích kịch bản mở rộng

Sau 12 tháng, Tiệm bánh Tiffany tăng trưởng mạnh:

```
TRẠNG THÁI BAN ĐẦU (1 cửa hàng)           TRẠNG THÁI MỞ RỘNG (chuỗi nhiều cửa hàng)
• 1 cửa hàng (`Store 1`)                  • 5 cửa hàng nhiều khu vực
• 3 nhân viên toàn thời gian              • 30 nhân viên cửa hàng toàn thời gian
• ~200 đơn/ngày                           • ~1.000 đơn/ngày
• 1 location kho cục bộ                   • 5 kho cửa hàng + 1 Trung tâm phân phối (DC)
```

### Thách thức về kiến trúc & vận hành

1. **Đồng thời & độ trễ mạng:** 1.000 giao dịch/ngày trên 5 cửa hàng tạo tải cao điểm có thể làm chậm truy vấn CSDL trung tâm.
2. **Cô lập tồn kho nhiều kho:** hàng bán ở `Store 3` chỉ được trừ từ `Store 3 Warehouse`, không khóa hay đổi quant của `Store 1`.
3. **Giá & thuế theo khu vực:** cửa hàng ngoại ô có thể cần giá thấp hơn hoặc thuế địa phương khác cửa hàng trung tâm.
4. **Chuyển kho giữa các cửa hàng:** mất cân đối tồn cần quy trình chuyển kho (`Internal Transfers`) dùng mã vạch.
5. **Phân quyền chéo cửa hàng:** thu ngân `Store 2` không được mở session hay xem két tiền của `Store 5`.

### Giải pháp Odoo đề xuất (trả lời các câu hỏi của đề)

| Câu hỏi của đề | Giải pháp |
| :---- | :---- |
| Có cần thêm POS Configuration không? | **Có.** Mỗi cửa hàng một POS Configuration riêng (`POS Terminal Store 1` đến `Store 5`), gắn kho và location riêng. |
| Quản lý nhiều cửa hàng, nhiều kho? | Mỗi cửa hàng một Warehouse (`ST1`–`ST5`) và một Trung tâm phân phối (`DC`). |
| Có cần phân quyền theo Store/User? | **Có.** Dùng nhóm quyền và record rule (`ir.rule`) theo POS/kho/công ty. |
| Giá khác nhau giữa các cửa hàng? | Mỗi POS gán Pricelist riêng; thuế khác nhau dùng Fiscal Position. |
| Tồn kho giữa các cửa hàng? | Internal Transfer giữa các kho, kết hợp xem tồn kho đa kho trên POS. |
| Tổng hợp doanh thu theo Store? | Pivot/Dashboard nhóm theo POS Config hoặc Warehouse; nhiều công ty thì dùng báo cáo hợp nhất. |
| Có cần Reordering Rules/Purchase? | **Có.** Rule trên từng kho cửa hàng kéo hàng từ `DC`; `DC` có rule mua từ nhà cung cấp. |
| Có cần Loyalty/Promotion/eCommerce? | **Nên có** khi chuỗi đã ổn định, để giữ chân khách đa kênh. |
| Reporting/Dashboard thay đổi thế nào? | Thêm chiều Store, so sánh giữa các cửa hàng; cấp khu vực/ban giám đốc xem dashboard hợp nhất. |

#### 1. Kiến trúc cấu hình POS nhiều cửa hàng

Tạo 5 POS Configuration riêng theo từng chi nhánh. Mỗi máy gắn với kho tương ứng và location tồn kho mặc định riêng để tách thành phẩm, nguyên liệu và doanh thu từng điểm bán.

#### 2. Hạ tầng đa kho & DC trung tâm

Xây dựng hệ thống tồn kho 2 tầng:

* **Trung tâm phân phối (`DC`):** nhận các đơn mua lớn từ nhà cung cấp.
* **Kho cửa hàng (`ST1` đến `ST5`):** có **Reordering Rule** và route `Resupply from DC`. Khi tồn `ST1` dưới mức tối thiểu, Odoo tạo nhu cầu bổ sung/chuyển kho theo route và lịch scheduler đã cấu hình.

#### 3. Ma trận bảo mật & quyền truy cập

Áp dụng quy tắc bảo mật đa công ty và theo bản ghi (`ir.rule`):

* **Thu ngân:** chỉ dùng POS được gán; không xem doanh số cửa hàng khác hay chỉ số giá vốn.
* **Quản lý cửa hàng:** được duyệt giảm giá, kiểm toán tiền mặt, xem báo cáo cấp cửa hàng.
* **Giám đốc khu vực:** có quyền đa công ty/đa cửa hàng, xem dashboard BI hợp nhất.

#### 4. Quy trình chuyển kho giữa cửa hàng

Khi `Tiffany Central` thiếu `Bánh kem sinh nhật chocolate 18 cm`, nhân viên kiểm tra tồn thành phẩm giữa các chi nhánh và gửi yêu cầu **Internal Transfer** nếu quy trình chất lượng, thời gian giao nhận và hạn dùng cho phép. Nhân viên chi nhánh nguồn quét xuất, chi nhánh nhận quét nhập khi hàng đến.

#### 5. Mở rộng omnichannel & chương trình khách hàng thân thiết

Kích hoạt module **Loyalty & Gift Card** cho cả 5 cửa hàng và website eCommerce. Khách tích 1 điểm cho mỗi 100.000 ₫ chi tiêu tại bất kỳ POS hoặc cửa hàng online nào, và đổi phiếu thưởng tại bất kỳ quầy nào.

---

# SAP so với Odoo

So sánh kiến trúc **SAP (S/4HANA / Business One)** và **Odoo ERP (Enterprise/CE)** qua 15 khía cạnh bán lẻ quan trọng (bao phủ các khía cạnh đề yêu cầu: POS/Retail, Sales, Inventory, Accounting, Payment, Multi-store, Configuration, Customization):

| STT | Khía cạnh | SAP (S/4HANA / Business One) | Odoo ERP (Enterprise / CE) |
| :---- | :---- | :---- | :---- |
| **1** | **Tổng chi phí sở hữu (TCO)** | Thường cao hơn ở triển khai lớn; phụ thuộc edition, phạm vi, hạ tầng và tư vấn. | Thường phù hợp ngân sách SME hơn; phụ thuộc edition, số user, custom và vận hành. |
| **2** | **Thời gian triển khai** | Thường dài hơn với blueprint/tích hợp phức tạp; không có mốc chung cho mọi dự án. | Có thể nhanh hơn với phạm vi chuẩn; không có mốc chung cho mọi dự án. |
| **3** | **POS / Retail native** | Khả năng POS/Retail phụ thuộc sản phẩm SAP, edition và add-on triển khai. | POS Web App tích hợp với các module Odoo trong cùng database. |
| **4** | **Khả năng chạy offline** | Phụ thuộc sản phẩm POS, kiến trúc cửa hàng và giải pháp triển khai. | Có khả năng offline; phạm vi giao dịch, đồng bộ và phần cứng cần kiểm thử theo phiên bản/cấu hình. |
| **5** | **Cơ cấu tổ chức** | Phân cấp cứng nhiều lớp (`Client` → `Company Code` → `Sales Org` → `Plant` → `Storage Location`). | Cấu trúc module linh hoạt (`Database` → `Company` → `Sales Team` → `Warehouse` → `Location`). |
| **6** | **Luồng chứng từ (Sales)** | Chuỗi tuần tự chặt (`Sales Order` → `Outbound Delivery` → `PGI` → `Invoice`). | Tinh gọn: thanh toán POS tự thực hiện xuất kho và hóa đơn trong một bước. |
| **7** | **Định giá tồn kho (Inventory)** | Material Ledger phức tạp, hỗ trợ Moving Average, Standard Cost, FIFO. | Định giá tự động thời gian thực, hỗ trợ AVCO, FIFO, Standard Cost. |
| **8** | **Tích hợp kế toán (Accounting)** | Quy tắc hạch toán G/L chặt, kiểm soát tuân thủ nặng. | Bút toán kép tự động, linh hoạt, gắn trực tiếp với Journal POS. |
| **9** | **Linh hoạt tùy biến (Customization)** | Lập trình ABAP / SAP SDK; khung tùy biến cứng. | Python / Odoo Studio; mã nguồn mở, sửa đổi nhanh. |
| **10** | **Giao diện / Trải nghiệm** | Fiori Web UI hoặc SAP GUI; đầy đủ nhưng phức tạp với thu ngân. | Giao diện web cảm ứng hiện đại, trực quan, ít cần đào tạo. |
| **11** | **Hỗ trợ phần cứng** | Phụ thuộc thiết bị được chứng nhận, driver và giải pháp POS đã chọn. | Phụ thuộc trình duyệt, IoT Box/driver và danh sách thiết bị tương thích; cần pilot thiết bị thực tế. |
| **12** | **Quản lý đa cửa hàng (Multi-store)** | Rất mạnh về đa chi nhánh và hạch toán liên công ty. | Thiết lập đa kho và đa công ty linh hoạt, có chuyển kho tự động. |
| **13** | **Thương mại điện tử omnichannel** | Cần tích hợp SAP Commerce Cloud (Hybris). | Module eCommerce native dùng chung dữ liệu sản phẩm và tồn kho với POS. |
| **14** | **Báo cáo & phân tích** | SAP S/4HANA Embedded Analytics / Core Data Services (CDS). | Pivot động, dashboard đồ họa và view báo cáo PostgreSQL. |
| **15** | **Mức độ phù hợp thị trường** | Doanh nghiệp toàn cầu lớn và trung bình có cấu trúc Tier-1/2. | SME và chuỗi nhiều cửa hàng tăng trưởng nhanh. |

### Điểm tương đồng

* Cả hai đều áp dụng kế toán bút toán kép tích hợp, bán hàng sinh bút toán doanh thu và COGS.
* Cả hai đều tách biệt chặt giữa dịch chuyển hàng hóa (kho) và hạch toán tài chính (kế toán).
* Cả hai đều hỗ trợ quản lý đa kho, quy tắc đặt hàng lại, dữ liệu chủ khách hàng/sản phẩm có cấu trúc.

### Điểm khác biệt

* **Mật độ chứng từ:** SAP cần nhiều bước tạo chứng từ (`Sales Order` → `Delivery Note` → `Goods Issue` → `Billing Document`), trong khi Odoo POS gộp các hành động này vào một sự kiện giao dịch POS tự hạch toán phía sau.
* **Kiến trúc:** SAP dựa trên engine giao dịch backend nặng, còn Odoo POS dùng ứng dụng HTML5 nhẹ trên trình duyệt có lưu trữ offline.

### Khuyến nghị chiến lược

Với **Tiệm bánh Tiffany** (mở rộng từ 1 lên 5 cửa hàng), Odoo ERP là phương án phù hợp để đánh giá ưu tiên vì POS tích hợp native, cấu hình nhanh cho phạm vi demo và phù hợp mô hình SME. Quyết định thực tế cần so sánh edition, localization Việt Nam, hạ tầng, tích hợp, yêu cầu pháp lý và TCO triển khai.

---

# Kịch bản trình diễn trực tiếp

Kịch bản demo 15 phút (phần Live Demo trong đề: POS Sale 10 phút + Refund/Session 5 phút). **Demo bắt buộc thực hiện trực tiếp trên Odoo, không chiếu screenshot.**

### Chuẩn bị trước demo

* Odoo Demo Database đã có Master Data (10 sản phẩm, 5 khách, 1 POS Config, tồn kho ban đầu cho `TF/Stock`).
* Tài khoản: `cashier_alice` (thu ngân), Manager Carol (quyền POS Manager; PIN `1234` chỉ dùng nếu phiên bản/cấu hình hỗ trợ).
* Mở sẵn 2 cửa sổ: giao diện POS và giao diện backend.

### Giai đoạn 1: Mở Session & thiết lập tiền đầu ca (00:00 – 03:00)

* **Thao tác:** đăng nhập Odoo bằng Cashier Alice (`cashier_alice`). Vào **Point of Sale > Dashboard**. Bấm **New Session** trên `Tiffany Central Counter`.
* **Đường dẫn menu:** `Point of Sale / Dashboard / Tiffany Central Counter`
* **Kết quả mong đợi:** Odoo mở cửa sổ **Opening Cash Control**, hiển thị ô tiền đầu ca dự kiến.
* **Giải thích nghiệp vụ:** minh họa kiểm soát tiền mặt. Nhập chi tiết mệnh giá (5.000.000 ₫ nhận từ kế toán). Bấm **Set Opening Cash** và **Open Session**. Chỉ ra máy đã mở khóa và nghĩa vụ tiền mặt được thiết lập. Kiểm tra sản phẩm, giá bán và Payment Methods hiển thị trên POS.

### Giai đoạn 2: Hoàn tất bán hàng POS & quét mã vạch (03:00 – 08:00)

* **Thao tác:** khách mua 1x `Bánh kem sinh nhật chocolate 18 cm` và 1x `Bánh su kem vani`. Nhân viên quét mã USB (`5901234100018` và `5901234100032`). Để thể hiện FR12, chọn ngắn `Nguyễn Minh Anh (thành viên VIP)` kiểm tra `VIP Customer Pricelist`/loyalty, sau đó trả về `Khách lẻ vãng lai` để giữ số liệu thanh toán công khai. Bấm **Payment**, chọn **Cash**, nhập `800000`, bấm **Validate**.
* **Đường dẫn menu:** giao diện cảm ứng POS
* **Kết quả mong đợi:** giỏ hàng hiện ngay khi quét. Tổng phải trả 781.000 ₫ (đã gồm VAT 10%). Hệ thống tính tiền thối 19.000 ₫. Xác nhận in hóa đơn nhiệt, mở ngăn kéo tiền và xóa màn hình cho đơn kế tiếp.
* **Giải thích nghiệp vụ:** chuyển sang cửa sổ backend Odoo. Kiểm tra stock move/tồn kho `TF/Stock` của bánh kem theo operation type đã cấu hình. Mở POS Order `POS/00102`. Kiểm tra bút toán doanh thu; chỉ demo COGS nếu automated valuation đã cấu hình.

### Giai đoạn 3: Đổi/trả hàng & nhập lại kho (08:00 – 11:00)

* **Thao tác:** khách yêu cầu hoàn tiền 1x `Bánh su kem vani` kèm hóa đơn gốc `POS/00102`. Nhân viên bấm **Refund**, quét mã vạch hóa đơn, chọn bánh su kem, nhập số lượng `-1`. Manager Carol duyệt bằng quyền quản lý/PIN nếu được cấu hình. Nhân viên chọn **Cash**, xác nhận và đưa 66.000 ₫ cho khách.
* **Đường dẫn menu:** `POS Interface / Refund Button / Receipt Scan`
* **Kết quả mong đợi:** POS xử lý dòng đơn âm; quyền duyệt được kiểm tra theo cấu hình. Hệ thống in phiếu hoàn.
* **Giải thích nghiệp vụ:** mở Inventory backend. Kiểm tra return stock move và location cách ly/phế phẩm (`Scrap/Quarantine`); bánh tươi đã rời quầy không quay lại hàng bán. Kiểm tra điều chỉnh doanh thu/thuế; chỉ kiểm tra COGS nếu automated valuation đã cấu hình.

### Giai đoạn 4: Đóng Session & đối soát tài chính (11:00 – 15:00)

* **Thao tác:** hết ca. Thu ngân bấm nút **Close** ở góc trên phải giao diện POS, chọn **Close Session**. Đếm tiền két (5.000.000 ₫ đầu ca + 781.000 ₫ bán hàng - 66.000 ₫ hoàn = **5.715.000 ₫ kỳ vọng**). Nhập số tiền đếm được, bấm **Validate Closing & Post Entries**.
* **Đường dẫn menu:** `POS Interface / Close / Session Closing Control`
* **Kết quả mong đợi:** trạng thái session chuyển sang `Closed & Posted`. Hệ thống tạo Z-Report PDF.
* **Giải thích nghiệp vụ:** mở **Accounting > Journal Entries**. Chỉ ra lô bút toán đã ghi tổng hợp doanh số session, thuế, tiền thu và COGS. Chứng minh số tiền két khớp với tài khoản tiền mặt sổ cái. Mở báo cáo doanh thu theo Payment Method, tổng số đơn và POS Reporting (đây là 2 Report/Dashboard cần demo).

---

# Dàn ý báo cáo

Bố cục báo cáo cuối kỳ 15–20 trang cho Seminar 08 (đối chiếu các mục Deliverables của đề: Business Case, Requirements, Odoo Solution, Configuration, Demo Scenario, Integration, KPI, Scale-Up, SAP vs Odoo):

```
1. Trang bìa & Tóm tắt điều hành (Trang 1–2)
   1.1 Tên đề tài, mã môn, thông tin sinh viên
   1.2 Tóm tắt điều hành & phạm vi dự án

2. Business Case & Phân tích yêu cầu (Trang 3–5)
   2.1 Hồ sơ công ty & vận hành tiệm bánh Tiffany
   2.2 Vấn đề AS-IS và tầm nhìn TO-BE
   2.3 Bảng BR01–BR12, 20 yêu cầu chức năng (FR01–FR20)
   2.4 Bảng 10 yêu cầu phi chức năng (NFR01–NFR10)

3. Kiến trúc giải pháp & cấu hình Odoo POS (Trang 6–9)
   3.1 Chọn module & sơ đồ kiến trúc tổng quan
   3.2 Bảng ánh xạ Yêu cầu → Odoo
   3.3 Thiết kế Master Data (10 sản phẩm, 5 khách, kho & POS)
   3.4 Hướng dẫn cấu hình hệ thống từng bước

4. Thực thi giao dịch & phân tích quy trình (Trang 10–13)
   4.1 Quy trình bán hàng POS & phân tích kiểm soát rủi ro
   4.2 Sơ đồ Mermaid quy trình bán hàng POS
   4.3 Phân tích quy trình đổi/trả POS
   4.4 Sơ đồ Mermaid quy trình đổi/trả
   4.5 Phân tích tích hợp liên module (POS, MM, FI, CRM)
   4.6 Sơ đồ Mermaid kiến trúc tích hợp hệ thống

5. Đo lường hiệu quả & chiến lược mở rộng (Trang 14–16)
   5.1 Khung KPI bán lẻ (20 KPI, 6 nhóm)
   5.2 Phân tích thách thức mở rộng (1 lên 5 cửa hàng)
   5.3 Thiết kế giải pháp đa kho & phân quyền

6. So sánh hệ thống doanh nghiệp & khuyến nghị (Trang 17–18)
   6.1 SAP (S/4HANA / B1) và Odoo POS (ma trận 15 khía cạnh)
   6.2 Lập luận lựa chọn hệ thống chiến lược

7. Live Demo & Phụ lục (Trang 19–20)
   7.1 Kịch bản demo theo thời gian & các bước kiểm chứng
   7.2 Ngân hàng câu hỏi Quiz (30 câu có giải thích)
   7.3 Tài liệu tham khảo & trích dẫn
```

---

# Dàn ý thuyết trình (60 phút, theo đề)

| Nội dung | Thời lượng |
| :---- | :---- |
| 1. Business Case | 5 phút |
| 2. Business Requirements | 5 phút |
| 3. Odoo POS Solution | 5 phút |
| 4. Master Data & Configuration (mở Odoo chỉ trực tiếp) | 5 phút |
| 5. Live Demo – POS Sale | 10 phút |
| 6. Live Demo – Refund / Session | 5 phút |
| 7. Document & Data Flow | 5 phút |
| 8. Integration & KPI (demo ≥ 2 Report/Dashboard) | 5 phút |
| 9. Scale-Up Challenge | 4 phút |
| 10. SAP vs Odoo | 2 phút |
| 11. Quiz 20 câu | 9 phút |
| **Tổng** | **60 phút** |

> Ghi chú: file gốc tiếng Anh chia lịch khác (Demo 15 phút + Quiz 9 phút theo từng mốc phút). Bản dịch này dùng đúng khung thời gian của đề PDF để tránh bị trừ điểm. Khi lên lớp, chọn 20 trong 30 câu quiz bên dưới.

---

# Ngân hàng câu hỏi Quiz (30 câu)

Bộ 30 câu dưới đây được **viết mới** so với bản gốc (bản gốc có tất cả đáp án đều là B, dễ bị đoán), phân bổ theo yêu cầu của đề: 8 câu Odoo POS thực tế, 8 câu Integration, 7 câu quy trình bán lẻ, 7 câu tình huống/tư duy phản biện. Đáp án được trải đều A–D.

## Nhóm A: Odoo POS thực tế (câu 1–8)

#### 1. Khi mở POS Session có bật Cash Control, thu ngân phải làm gì đầu tiên?

* A. Đếm tiền trong két và xác nhận số tiền đầu ca.
* B. Nhập giá vốn sản phẩm.
* C. Tạo đơn mua hàng.
* D. In Z-Report.
* **Đáp án: A**
* **Giải thích:** Opening Cash Control buộc thu ngân đếm và xác nhận tiền đầu ca để thiết lập số dư gốc phục vụ đối soát cuối ca.

#### 2. Sản phẩm đã tạo trong Odoo nhưng không xuất hiện trên màn hình POS. Nguyên nhân thường gặp nhất là gì?

* A. Sản phẩm chưa có hình ảnh.
* B. Giá bán nhỏ hơn giá vốn.
* C. Chưa chọn đúng nhà cung cấp.
* D. Chưa tick "Available in POS" (hoặc chưa gán đúng POS Category).
* **Đáp án: D**
* **Giải thích:** Sản phẩm chỉ hiển thị trên POS khi được bật Available in POS; POS Category giúp xếp nhóm trên lưới cảm ứng.

#### 3. Thu ngân quét một mã vạch không tồn tại trong CSDL sản phẩm. Điều gì xảy ra?

* A. Odoo tự tạo sản phẩm mới.
* B. POS báo mã vạch không xác định và không thêm hàng vào giỏ.
* C. Odoo đóng Session.
* D. Odoo ghi bút toán chênh lệch tiền mặt.
* **Đáp án: B**
* **Giải thích:** Mã vạch lạ chỉ kích hoạt cảnh báo, ngăn hàng chưa khai báo vào giỏ.

#### 4. Muốn thu ngân không được tự sửa giá hoặc giảm giá tùy ý mà phải có quản lý duyệt, ta cấu hình gì?

* A. Tắt máy quét mã vạch.
* B. Bỏ chọn Payment Method tiền mặt.
* C. Bật giới hạn quyền ghi đè theo role; dùng PIN quản lý nếu phiên bản/cấu hình hỗ trợ.
* D. Xóa POS Category.
* **Đáp án: C**
* **Giải thích:** Giới hạn thao tác giảm giá/sửa giá theo quyền Manager; PIN là tùy chọn phụ thuộc phiên bản/cấu hình.

#### 5. Payment Method "Bank Card" trong Odoo POS được gắn với yếu tố nào để hạch toán đúng?

* A. Journal ngân hàng/clearing và tài khoản trung gian (Intermediary Account).
* B. Reordering Rule.
* C. Barcode Nomenclature.
* D. Product Category.
* **Đáp án: A**
* **Giải thích:** Mỗi phương thức thanh toán gắn một Journal; thanh toán thẻ đi qua tài khoản trung gian rồi đối soát với sao kê ngân hàng.

#### 6. Chức năng Cash In/Cash Out trong ca bán hàng dùng để làm gì?

* A. Tăng điểm thưởng cho khách.
* B. Ghi nhận thu/chi tiền mặt không phải bán hàng mà không làm sai lệch doanh thu.
* C. Tính lại thuế VAT.
* D. Tạo đơn mua hàng.
* **Đáp án: B**
* **Giải thích:** Ví dụ chi mua văn phòng phẩm từ két được ghi nhận riêng, giữ số dư két chính xác mà không ảnh hưởng doanh số.

#### 7. Để một nhóm khách VIP tự động được giảm 10%, ta nên dùng cơ chế nào?

* A. Giảm thủ công từng đơn.
* B. Tăng giá vốn.
* C. Tạo POS Session riêng.
* D. Pricelist (VIP Customer Pricelist) và gán cho khách VIP.
* **Đáp án: D**
* **Giải thích:** Pricelist áp giá/chiết khấu tự động theo khách, đảm bảo nhất quán và không phụ thuộc thu ngân.

#### 8. Báo cáo nào tóm tắt doanh thu, thuế và cơ cấu phương thức thanh toán của một ca bán hàng đã đóng?

* A. Báo cáo công nợ nhà cung cấp.
* B. Báo cáo chấm công.
* C. Z-Report / báo cáo Sales Details của Session.
* D. Báo cáo sản xuất.
* **Đáp án: C**
* **Giải thích:** Z-Report/Sales Details cho quản lý bức tranh tài chính cuối ca theo phương thức thanh toán.

## Nhóm B: Integration (câu 9–16)

#### 9. Với sản phẩm Storable và POS–Inventory đã cấu hình, sau khi hoàn tất một đơn POS, dữ liệu nào bị tác động?

* A. Số lượng tồn kho.
* B. Số ngày phép của nhân viên.
* C. Báo giá nhà cung cấp.
* D. Pipeline tuyển dụng.
* **Đáp án: A**
* **Giải thích:** Trong cấu hình trên, đơn POS tạo/cập nhật stock move xuất kho nên tồn kho thay đổi khi move được xử lý; bút toán phụ thuộc journal/session configuration.

#### 10. Với định giá tồn kho Automated, mỗi đơn POS bán hàng ghi nhận bút toán giá vốn nào?

* A. Nợ Tiền mặt, Có Phải trả nhà cung cấp.
* B. Nợ COGS, Có Tài sản tồn kho (Stock Valuation).
* C. Nợ Doanh thu, Có Hàng tồn kho.
* D. Nợ Lợi nhuận giữ lại, Có Tiền mặt.
* **Đáp án: B**
* **Giải thích:** Khi automated valuation và tài khoản stock đã cấu hình, stock move được định giá ghi Nợ COGS, Có tài sản tồn kho; phương pháp giá vốn phụ thuộc Product Category.

#### 11. Khi hoàn tiền bánh tươi qua POS Refund, tồn kho thay đổi ra sao?

* A. Không đổi.
* B. Giảm thêm.
* C. Giảm ở kho trung tâm.
* D. Được chuyển sang khu cách ly/phế phẩm theo chính sách chất lượng.
* **Đáp án: D**
* **Giải thích:** Bánh tươi đã rời quầy không nên nhập lại hàng bán. Dòng hoàn tạo move để theo dõi, hàng được đưa vào `Scrap/Quarantine` và ghi nhận nguyên nhân.

#### 12. Mối liên hệ Purchase → Inventory → POS thể hiện thế nào?

* A. PO nhận hàng làm tăng tồn kho, từ đó hàng sẵn sàng bán trên POS.
* B. POS tạo ra PO để nhận tiền.
* C. Purchase tạo ra điểm thưởng.
* D. Inventory chỉ lưu ảnh sản phẩm.
* **Đáp án: A**
* **Giải thích:** Hàng mua được nhận vào kho rồi POS bán từ tồn kho đó; Reordering Rule tạo đề xuất RFQ/PO hoặc chuyển kho theo route khi đạt điều kiện Min.

#### 13. Vì sao doanh thu thanh toán bằng thẻ cần tài khoản trung gian (Clearing/Intermediary)?

* A. Vì thẻ không tạo doanh thu.
* B. Vì tiền chưa vào tài khoản ngân hàng ngay, cần đối soát với sao kê rồi mới đóng bút toán.
* C. Vì thẻ không cần hóa đơn.
* D. Vì thẻ miễn thuế.
* **Đáp án: B**
* **Giải thích:** Tiền từ cổng thanh toán về ngân hàng sau vài ngày; tài khoản trung gian giữ khoản phải đối soát đến khi khớp sao kê.

#### 14. Nút "Invoice" khi thanh toán trên POS sinh ra chứng từ nào?

* A. Purchase Order.
* B. Vendor Bill.
* C. Customer Invoice (`account.move` loại `out_invoice`).
* D. Phiếu kiểm kê.
* **Đáp án: C**
* **Giải thích:** Dùng cho khách B2B cần hóa đơn thuế chính thức, ghi nhận công nợ phải thu.

#### 15. Liên kết khách hàng vào đơn POS (`res.partner`) mang lại giá trị tích hợp nào?

* A. Giảm tồn kho nhanh hơn.
* B. Tắt thuế VAT.
* C. Lịch sử mua hàng, pricelist và điểm thưởng được gắn vào hồ sơ khách dùng chung các kênh.
* D. Xóa bút toán COGS.
* **Đáp án: C**
* **Giải thích:** Một hồ sơ partner thống nhất cho POS, Sales, eCommerce, giúp CRM và khuyến mãi nhất quán.

#### 16. Reordering Rule (Min/Max) tích hợp POS với Purchase như thế nào?

* A. Giới hạn doanh thu tối đa của cửa hàng.
* B. Khóa két tiền khi hết hàng.
* C. Tăng thuế khi hết hàng.
* D. Khi tồn dưới mức Min, hệ thống tạo đề xuất RFQ/PO hoặc nhu cầu chuyển kho theo route đã cấu hình.
* **Đáp án: D**
* **Giải thích:** Bán hàng làm tồn giảm; rule, route và scheduler quyết định cách/thời điểm tạo bổ sung hàng.

## Nhóm C: Quy trình bán lẻ (câu 17–23)

#### 17. Mục tiêu nghiệp vụ chính của việc kiểm đếm tiền cuối ca (Closing Cash Control) là gì?

* A. Cập nhật giá bán.
* B. So tiền thực tế với tiền kỳ vọng để phát hiện chênh lệch theo từng thu ngân.
* C. Tạo khách hàng mới.
* D. In mã vạch.
* **Đáp án: B**
* **Giải thích:** Đối chiếu số đếm với số hệ thống xác định thiếu/thừa và quy trách nhiệm kịp thời.

#### 18. Giá trị đơn hàng trung bình được tính như thế nào?

* A. Tổng doanh thu / tổng số đơn hàng.
* B. Tổng số món / tổng số đơn.
* C. Doanh thu / diện tích cửa hàng.
* D. Giá vốn / tồn kho.
* **Đáp án: A**
* **Giải thích:** Chỉ số này cho biết giá trị chi tiêu trung bình mỗi lượt mua, dùng để đánh giá cơ hội bán thêm.

#### 19. Vì sao chính sách đổi/trả yêu cầu gắn với hóa đơn gốc?

* A. Để tăng thời gian chờ.
* B. Để tự động giảm giá.
* C. Để ngăn trả hàng gian lận và đảm bảo hoàn đúng số tiền/hàng đã bán.
* D. Để tạo thêm khách hàng.
* **Đáp án: C**
* **Giải thích:** Liên kết đơn gốc đảm bảo hàng trả đã được bán thật, đúng giá, đúng số lượng.

#### 20. Chỉ số "Tỷ lệ hết hàng" (Out-of-Stock Rate) phản ánh điều gì?

* A. Số SKU hết hàng trên tổng SKU đang bán, báo hiệu cần điều chỉnh bổ sung hàng.
* B. Tỷ lệ khách phàn nàn.
* C. Tỷ lệ trả hàng.
* D. Tốc độ quét mã vạch.
* **Đáp án: A**
* **Giải thích:** Hết hàng nghĩa là mất doanh số; chỉ số này cho biết rule đặt hàng có phù hợp không.

#### 21. UPT (Units Per Transaction) cao hơn có ý nghĩa gì trong bán lẻ?

* A. Khách mua ít hơn.
* B. Khách mua nhiều món hơn mỗi lần, cho thấy hiệu quả bán kèm/combo.
* C. Thu ngân làm chậm hơn.
* D. Tồn kho tăng.
* **Đáp án: B**
* **Giải thích:** UPT tăng nghĩa là giỏ hàng dày hơn, phản ánh khuyến mãi và cross-sell tốt.

#### 22. Tiền két cuối ca kỳ vọng được tính thế nào nếu đầu ca 5.000.000 ₫, bán tiền mặt 781.000 ₫, hoàn tiền mặt 66.000 ₫?

* A. 781.000 ₫
* B. 5.781.000 ₫
* C. 5.715.000 ₫
* D. 4.934.000 ₫
* **Đáp án: C**
* **Giải thích:** 5.000.000 + 781.000 - 66.000 = 5.715.000 ₫.

#### 23. Mục đích của thu ngân "mù" khi đếm tiền cuối ca (không thấy số kỳ vọng) là gì?

* A. Giảm tải hệ thống.
* B. Tránh việc thu ngân điều chỉnh số đếm cho khớp, bảo đảm tính khách quan.
* C. Tăng tốc đóng ca.
* D. Giảm thuế.
* **Đáp án: B**
* **Giải thích:** Không biết số kỳ vọng thì không thể "làm đẹp" số liệu, giúp phát hiện chênh lệch thật.

## Nhóm D: Tình huống & tư duy phản biện (câu 24–30)

#### 24. Cửa hàng mất Internet giữa giờ cao điểm. Cách xử lý đúng với Odoo POS là gì?

* A. Dừng bán hàng cho đến khi có mạng.
* B. Ghi tay vào sổ rồi nhập lại cuối tuần.
* C. Tiếp tục các tác vụ offline đã kiểm thử; đồng bộ và đối chiếu đơn chờ khi có mạng.
* D. Chuyển sang POS khác của chuỗi.
* **Đáp án: C**
* **Giải thích:** Odoo POS có khả năng offline, nhưng phạm vi thao tác, lưu cục bộ, in và đồng bộ phụ thuộc phiên bản/trình duyệt/thiết bị; phải kiểm thử trước go-live.

#### 25. Cuối ca két thiếu 500.000 ₫ so với kỳ vọng. Hệ thống xử lý thế nào để sổ sách vẫn cân?

* A. Bỏ qua khoản thiếu.
* B. Trừ trực tiếp vào doanh thu.
* C. Xóa đơn hàng gần nhất.
* D. Ghi khoản chênh lệch vào tài khoản chênh lệch tiền mặt (chi phí/thu nhập) khi đóng session.
* **Đáp án: D**
* **Giải thích:** Chênh lệch được hạch toán tự động vào tài khoản riêng, sổ cái cân và còn dấu vết để điều tra.

#### 26. Chuỗi mở rộng lên 5 cửa hàng. Thu ngân Store 2 không được xem két của Store 5. Cách làm phù hợp?

* A. Dùng chung một POS Config và một tài khoản.
* B. Tách POS Config theo cửa hàng, kết hợp phân quyền người dùng và record rule theo POS/kho.
* C. Ẩn menu Accounting cho tất cả.
* D. Tắt Cash Control.
* **Đáp án: B**
* **Giải thích:** Mỗi cửa hàng một POS/kho riêng và quyền gắn theo cửa hàng ngăn truy cập chéo.

#### 27. Tiffany Central thiếu bánh kem sinh nhật, trong khi chi nhánh 3 còn đủ. Giải pháp tốt nhất?

* A. Báo khách hết hàng.
* B. Hủy đơn của khách.
* C. Tạo Internal Transfer từ kho Store 3 sang Store 1 (hoặc từ DC) và theo dõi bằng mã vạch.
* D. Xóa tồn kho Store 3.
* **Đáp án: C**
* **Giải thích:** Internal Transfer chuyển hàng giữa các kho nội bộ với truy vết đầy đủ, cân đối tồn kho chuỗi.

#### 28. Cửa hàng ngoại ô muốn bán giá thấp hơn cửa hàng trung tâm. Cách cấu hình hợp lý?

* A. Sửa giá trực tiếp trên từng sản phẩm mỗi lần bán.
* B. Cho thu ngân tự giảm giá.
* C. Tạo sản phẩm trùng với tên khác.
* D. Gán Pricelist riêng cho POS Config của cửa hàng ngoại ô.
* **Đáp án: D**
* **Giải thích:** Pricelist theo POS giúp quản lý giá khác nhau theo cửa hàng mà không nhân bản dữ liệu sản phẩm.

#### 29. Khách hoàn bánh tươi có lỗi chất lượng. Nên chọn Return Location nào?

* A. Location Scrap/Quarantine (khu cách ly), không nhập lại `Stock` bán được.
* B. `TF/Stock` như hàng còn bán được.
* C. Location khách hàng.
* D. Kho trung tâm.
* **Đáp án: A**
* **Giải thích:** Hàng lỗi vào khu cách ly để không bị bán cho khách khác, đồng thời ghi nhận tổn thất đúng.

#### 30. Công ty đang dùng máy tính tiền riêng và cập nhật tồn kho Excel hằng tuần. Lập luận nào giải thích tốt nhất vì sao cần POS tích hợp ERP thay vì chỉ thay máy thu ngân mới?

* A. Vì máy thu ngân mới đắt hơn.
* B. Vì POS chỉ cần để in hóa đơn.
* C. Vì nó làm khách mua nhiều hơn một cách tự nhiên.
* D. Vì POS tích hợp ERP đồng thời cập nhật tồn kho, kế toán và khách hàng từ một giao dịch, loại bỏ nhập liệu lặp và độ trễ.
* **Đáp án: D**
* **Giải thích:** Giá trị nằm ở dữ liệu chảy xuyên suốt POS → Inventory → Accounting theo thời gian thực, không chỉ ở màn hình thu ngân.

---

# Những điểm cốt lõi cần nhớ

```
[1. Business Case] ──> [2. Yêu cầu chức năng] ──> [3. Giải pháp Odoo POS]
                                                         │
                                                         ▼
[6. Mở rộng] <── [5. Tích hợp thời gian thực] <── [4. Thực thi Session & Kho]
```

1. **Phù hợp nghiệp vụ:** POS tích hợp ERP giảm nhập liệu lặp, tăng truy vết tiền mặt, tồn kho và kế toán so với máy tính tiền độc lập.
2. **Kỷ luật theo ca:** Cash Control hỗ trợ xác nhận đầu ca, đếm cuối ca và phát hiện chênh lệch khi được cấu hình.
3. **Hiệu quả thực thi:** quét EAN-13, giá theo hạng thành viên và receipt giúp chuẩn hóa thao tác tại quầy.
4. **Tác động kho tức thì:** theo yêu cầu FR05, mỗi đơn POS xác nhận tạo/cập nhật stock move (`WH/OUT`) theo cấu hình POS–Inventory.
5. **Toàn vẹn tài chính:** doanh thu/thuế hạch toán theo journal và session; COGS/tài sản tồn kho phụ thuộc automated valuation.
6. **Kiến trúc bền bỉ:** khả năng offline cần được kiểm thử trên phiên bản, trình duyệt, thiết bị và quy trình đồng bộ thực tế.
7. **Sẵn sàng mở rộng:** Odoo hỗ trợ cấu hình đa POS/đa kho, phân quyền và loyalty; cần sizing hạ tầng, route bổ sung hàng và localization.

> **Key Message của đề:** *Do not present POS features. Run a real store with Odoo.* Hãy luôn dẫn dắt demo theo chuỗi Business Case → Requirement → Odoo POS → Configuration → Transaction → Payment → Inventory → Accounting → KPI → Scale-Up.
