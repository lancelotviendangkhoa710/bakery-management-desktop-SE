# Bakery Web Migration Plan

Tài liệu này là kế hoạch triển khai cho quá trình chuyển H3K Bakery từ JavaFX/Oracle Desktop sang Web Application. Chưa có code hoặc migration database nào được thực hiện.

## 1. Phạm vi mục tiêu

Hệ thống mới gồm:

- Website khách hàng: catalog, bánh tùy chỉnh, topping, giỏ hàng, checkout, thanh toán online, theo dõi đơn.
- Backoffice: POS, đơn hàng, sản phẩm, công thức, kho, sản xuất, nhà cung cấp, khách hàng, nhân sự, ca làm việc, tài chính, báo cáo.
- AI assistant: trả lời dựa trên dữ liệu thật thông qua các tool được phân quyền.

Kiến trúc đề xuất:

```text
React + TypeScript
        ↓
Spring Boot REST API / Modular Monolith
        ↓
PostgreSQL + Object Storage
        ↓
Payment Gateway / Email / LLM Provider
```

## 2. Các nguyên tắc bắt buộc

- Server là nguồn sự thật duy nhất cho giá, tồn kho, khuyến mãi, thanh toán và trạng thái đơn.
- Frontend chỉ gửi ID lựa chọn và số lượng; không được tin giá do client gửi lên.
- Mọi thao tác thay đổi tồn kho, đơn hàng, thanh toán và tài chính phải nằm trong transaction.
- Không lưu thông tin thẻ ngân hàng hoặc CVV trong hệ thống.
- Topping phải được snapshot vào order item để giá lịch sử không thay đổi khi catalog cập nhật.
- Nhân viên chỉ thấy module và dữ liệu theo permission server-side.
- Thanh toán online phải idempotent, xác thực webhook và có cơ chế đối soát.
- Không cho AI thực thi SQL tự do; AI chỉ gọi các tool được allowlist.

## 3. Module topping cho bánh

### 3.1. Mục tiêu nghiệp vụ

Cho phép khách hàng hoặc nhân viên chọn topping khi tạo bánh tiêu chuẩn hoặc bánh tùy chỉnh. Topping có thể:

- miễn phí hoặc tính phụ phí;
- áp dụng cho một hoặc nhiều sản phẩm;
- giới hạn số lượng;
- có hình ảnh và mô tả;
- có tồn kho riêng hoặc tiêu hao qua nguyên liệu;
- bị khóa tạm thời khi hết hàng;
- được ghi nhận trong hóa đơn và lịch sử đơn hàng.

### 3.2. Phân loại topping

| Loại | Ví dụ | Cách quản lý |
| --- | --- | --- |
| Topping thành phẩm | dâu, chocolate chip, macaron | quản lý như stock item hoặc product component |
| Topping nguyên liệu | hạnh nhân, hạt điều, sốt | liên kết với ingredient và recipe |
| Topping dịch vụ | viết chữ, trang trí đặc biệt | không nhất thiết trừ kho, có phụ phí |
| Topping theo nhóm | trái cây, sốt, trang trí | chỉ được chọn theo rule của nhóm |

### 3.3. Domain model đề xuất

```text
Product
  └── ProductToppingGroup
        └── ToppingOption
              ├── price_adjustment
              ├── max_quantity
              ├── active
              ├── stock_item_id (nullable)
              └── ingredient_id (nullable)

OrderItem
  └── OrderItemTopping
        ├── topping_id
        ├── quantity
        ├── unit_price_snapshot
        └── total_price_snapshot
```

Các bảng đích nên cân nhắc:

- `topping_groups`
- `toppings`
- `product_topping_groups`
- `product_toppings`
- `topping_recipes` nếu topping tiêu hao nguyên liệu
- `order_item_toppings`
- `topping_stock_movements` nếu topping có tồn kho độc lập

Không bắt buộc tạo bảng mới nếu topping thực chất chỉ là một `SANPHAM` hoặc `NGUYENLIEU`. Phase discovery phải quyết định theo dữ liệu hiện có và tránh duplicate domain.

### 3.4. Quy tắc giá

```text
Giá dòng bánh = giá nền + phụ phí size/cốt/nhân/trang trí
                 + tổng phụ phí topping
                 - chiết khấu hợp lệ
```

- Tính preview ở frontend để UX nhanh.
- Tính lại hoàn toàn ở backend khi tạo order.
- Lưu `unit_price_snapshot` và `total_price_snapshot` tại thời điểm chốt đơn.
- Không cho sửa giá topping trực tiếp trong request.
- Nếu topping thay đổi giá sau khi đặt hàng, đơn cũ không thay đổi.

### 3.5. Quy tắc tồn kho

- Topping có recipe phải trừ nguyên liệu theo định lượng.
- Topping có stock riêng phải trừ theo batch/FEFO nếu có hạn sử dụng.
- Khi một topping hết hàng, không cho chọn trong catalog và POS.
- Khi hủy đơn trước sản xuất, hoàn lại phần tồn kho đã reserve theo policy.
- Cần phân biệt `available`, `reserved`, `consumed`, `wasted`.
- Không trừ kho hai lần khi payment webhook được gửi lặp.

### 3.6. API topping

```text
GET    /api/v1/topping-groups
POST   /api/v1/topping-groups
PATCH  /api/v1/topping-groups/{id}

GET    /api/v1/toppings
POST   /api/v1/toppings
PATCH  /api/v1/toppings/{id}
POST   /api/v1/products/{id}/toppings
DELETE /api/v1/products/{id}/toppings/{toppingId}

GET    /api/v1/products/{id}/customization-options
```

### 3.7. Frontend topping UX

- Product detail hiển thị nhóm topping.
- Hiển thị giá tăng thêm ngay khi chọn.
- Hiển thị giới hạn số lượng.
- Disable topping hết hàng, kèm lý do.
- Cho phép preview tổng giá.
- Bánh tùy chỉnh có summary trước khi thêm vào giỏ.
- POS có cùng business rule với website khách hàng.
- Admin có màn hình tạo nhóm, cấu hình giá, gán sản phẩm và liên kết tồn kho.

### 3.8. Topping tasks

- [ ] Xác định topping hiện có trong database/code desktop.
- [ ] Quyết định topping là product component, ingredient hay stock item.
- [ ] Viết business rules và trạng thái topping.
- [ ] Thiết kế schema và migration.
- [ ] Tạo catalog/query service.
- [ ] Tạo price calculation service.
- [ ] Tạo stock reservation/consumption service.
- [ ] Thêm API quản trị topping.
- [ ] Thêm API lấy customization options.
- [ ] Thêm UI customer cake builder.
- [ ] Thêm UI POS.
- [ ] Thêm UI admin.
- [ ] Viết test giá, tồn kho, hủy đơn và concurrent order.

## 4. Module quản lý nhân sự

### 4.1. Phạm vi

Module nhân sự không chỉ là CRUD nhân viên. Nó bao gồm hồ sơ, tài khoản, vai trò, quyền, trạng thái làm việc, ca và audit.

Phạm vi giai đoạn đầu:

- hồ sơ nhân viên;
- phòng ban/vị trí;
- tài khoản đăng nhập;
- vai trò và permission;
- trạng thái active/inactive/terminated;
- lịch sử thay đổi;
- ca làm việc;
- phân công ca;
- chấm công cơ bản nếu được xác nhận là yêu cầu mới;
- audit thao tác nhạy cảm.

### 4.2. Mapping với hệ thống hiện tại

Các thành phần hiện có cần bảo toàn nghiệp vụ:

- `NHANVIEN`
- `TAIKHOAN`
- `VAITRO`
- `TAIKHOAN_VAITRO`
- `CHUCNANG`
- `VAITRO_CHUCNANG`
- `CALAMVIEC`
- `HOATDONGNHANVIEN`
- các service xác thực, phân quyền và watchdog session

### 4.3. Domain model đích

```text
Employee
  ├── EmployeeAccount
  ├── EmployeeRoleAssignment
  ├── EmploymentStatusHistory
  ├── ShiftAssignment
  └── AuditLog

Role
  └── RolePermission
        └── Permission
```

Các bảng đích nên cân nhắc:

- `employees`
- `employee_accounts`
- `departments`
- `positions`
- `roles`
- `permissions`
- `role_permissions`
- `employee_roles`
- `employment_status_histories`
- `shifts`
- `shift_assignments`
- `audit_logs`

### 4.4. Permission model

Permission nên có dạng:

```text
module:resource:action

inventory:ingredients:view
inventory:ingredients:create
inventory:ingredients:update
inventory:ingredients:delete
orders:orders:refund
finance:reconciliation:approve
employees:employees:manage
```

Các permission nhạy cảm:

- hoàn tiền;
- hủy hóa đơn;
- sửa giá;
- sửa tồn kho;
- xem giá vốn/lợi nhuận;
- quản lý tài khoản;
- cấp quyền;
- đóng ca và duyệt chênh lệch;
- export dữ liệu khách hàng.

### 4.5. Quy trình thêm nhân viên

1. Quản lý nhập hồ sơ.
2. Hệ thống validate số điện thoại, email và mã nhân viên.
3. Tạo employee ở trạng thái `PENDING` hoặc `ACTIVE`.
4. Tạo account nếu được cấp quyền đăng nhập.
5. Gán role theo nguyên tắc least privilege.
6. Gửi email kích hoạt hoặc mật khẩu tạm thời.
7. Ghi audit log.

Không gửi password plaintext qua email. Ưu tiên activation link một lần, có hạn sử dụng.

### 4.6. Quy trình nghỉ việc/khóa tài khoản

- chuyển trạng thái employment;
- vô hiệu hóa account;
- revoke toàn bộ refresh token/session;
- đóng hoặc chuyển các shift đang mở;
- giữ nguyên lịch sử đơn hàng, hóa đơn và audit;
- không xóa vật lý nhân viên đã tham gia transaction.

### 4.7. API nhân sự

```text
GET    /api/v1/employees
POST   /api/v1/employees
GET    /api/v1/employees/{id}
PATCH  /api/v1/employees/{id}
POST   /api/v1/employees/{id}/activate
POST   /api/v1/employees/{id}/deactivate
POST   /api/v1/employees/{id}/terminate
GET    /api/v1/employees/{id}/activity

GET    /api/v1/roles
POST   /api/v1/roles
PATCH  /api/v1/roles/{id}
PUT    /api/v1/roles/{id}/permissions

GET    /api/v1/shifts
POST   /api/v1/shifts/assignments
POST   /api/v1/shifts/{id}/open
POST   /api/v1/shifts/{id}/close
```

### 4.8. Frontend nhân sự

- employee list có filter trạng thái/vị trí/role;
- employee profile;
- create/edit employee wizard;
- account status và revoke sessions;
- role/permission matrix;
- shift calendar;
- activity/audit timeline;
- cảnh báo thao tác quyền cao;
- ẩn dữ liệu nhạy cảm theo permission.

### 4.9. Nhân sự tasks

- [ ] Chốt ranh giới employee, account, role và shift.
- [ ] Mapping dữ liệu Oracle sang schema đích.
- [ ] Thiết kế permission catalog.
- [ ] Thiết kế session/revocation model.
- [ ] Tạo employee API và validation.
- [ ] Tạo role/permission API.
- [ ] Tạo shift assignment API.
- [ ] Tạo audit event cho thao tác nhạy cảm.
- [ ] Tạo admin UI.
- [ ] Viết authorization matrix test.
- [ ] Viết test revoke session khi deactivate/terminate.

## 5. Thanh toán online

### 5.1. Phạm vi đề xuất

Giai đoạn đầu nên hỗ trợ một payment gateway phù hợp Việt Nam, ví dụ VNPay hoặc MoMo. Có thể bổ sung Stripe nếu cần khách hàng quốc tế.

Không tích hợp nhiều gateway ngay từ đầu. Thiết kế abstraction để có thể mở rộng.

```text
PaymentProvider
├── VnPayPaymentProvider
├── MoMoPaymentProvider
└── StripePaymentProvider (future)
```

### 5.2. Payment lifecycle

```text
CREATED
  ↓
PENDING
  ├── SUCCEEDED
  ├── FAILED
  ├── EXPIRED
  └── CANCELLED
```

Đối với bánh custom:

- tạo order draft;
- kiểm tra topping, năng lực sản xuất và tồn kho;
- tạo payment intent;
- redirect/QR tới gateway;
- nhận callback/webhook;
- verify chữ ký;
- cập nhật payment idempotently;
- xác nhận order;
- reserve/consume inventory theo chính sách;
- gửi email/thông báo.

### 5.3. Database model

```text
orders
payments
payment_attempts
payment_events
refunds
```

Thông tin nên lưu:

- internal payment ID;
- order ID;
- provider;
- provider transaction ID;
- amount;
- currency;
- status;
- idempotency key;
- requested/paid/failed timestamps;
- raw provider event đã mã hóa hoặc redacted;
- verification result.

Không lưu:

- card number;
- CVV;
- PIN;
- secret key trong database.

### 5.4. API thanh toán

```text
POST /api/v1/orders/{orderId}/payments
GET  /api/v1/payments/{paymentId}
POST /api/v1/payments/{paymentId}/cancel
POST /api/v1/payments/{paymentId}/refund
POST /api/v1/payments/webhooks/{provider}
GET  /api/v1/payments/{paymentId}/events
```

Webhook phải:

- xác thực signature;
- kiểm tra timestamp/replay;
- kiểm tra amount và order ID;
- ghi event trước khi xử lý;
- xử lý idempotent;
- trả HTTP success chỉ khi event hợp lệ;
- đưa event lỗi vào retry/dead-letter queue.

### 5.5. Thanh toán cọc

Đối với custom cake:

- backend tính tổng tiền;
- yêu cầu cọc tối thiểu 50% theo business rule hiện tại;
- payment amount không được thấp hơn deposit requirement;
- order chỉ chuyển sang `CONFIRMED` sau payment success;
- hủy đơn/hoàn cọc phải có permission riêng;
- phí gateway và số tiền hoàn phải được lưu riêng.

### 5.6. Thanh toán tasks

- [ ] Chọn gateway đầu tiên.
- [ ] Đăng ký sandbox account.
- [ ] Xác định payment/deposit/refund policy.
- [ ] Thiết kế payment abstraction.
- [ ] Thiết kế schema payment và webhook event.
- [ ] Tạo payment intent API.
- [ ] Tạo redirect/QR checkout.
- [ ] Tạo webhook verification.
- [ ] Tạo idempotency handling.
- [ ] Tạo payment status page.
- [ ] Tạo admin payment/reconciliation screen.
- [ ] Tích hợp email thông báo.
- [ ] Viết test signature, duplicate webhook, amount mismatch và refund.
- [ ] Chạy sandbox end-to-end.

## 6. API và frontend state bổ sung

### Server state

- product/topping catalog: TanStack Query;
- employee/role data: TanStack Query;
- order/payment status: TanStack Query polling hoặc SSE;
- dashboard/report: TanStack Query với cache ngắn.

### Client state

- cart draft;
- selected toppings;
- cake builder UI;
- payment redirect state;
- modal/drawer/filter state.

Không lưu payment success chỉ trong localStorage. Trạng thái cuối cùng phải lấy từ backend.

## 7. Roadmap cập nhật

### Phase 0 — Discovery

- [ ] Kiểm kê topping hiện có và các option custom trong desktop.
- [ ] Kiểm kê nghiệp vụ nhân sự hiện có.
- [ ] Xác định gateway thanh toán online.
- [ ] Chốt order/payment state machine.
- [ ] Chốt data ownership của topping và ingredient.

### Phase 1 — Database migration foundation

- [ ] Tạo schema identity, catalog, orders, inventory, finance.
- [ ] Bổ sung schema topping.
- [ ] Bổ sung schema employee/role/permission/shift.
- [ ] Bổ sung schema payment/payment events/refunds.
- [ ] Viết importer và reconciliation report.

### Phase 2 — Backend foundation

- [ ] Spring Boot modular monolith.
- [ ] Flyway, PostgreSQL, OpenAPI.
- [ ] Error model, logging, audit, idempotency.

### Phase 3 — Identity và nhân sự

- [ ] Auth, refresh/revoke session.
- [ ] Employee management.
- [ ] Role/permission.
- [ ] Shift assignment.
- [ ] Audit log.

### Phase 4 — Catalog, bánh custom và topping

- [ ] Product/category/recipe.
- [ ] Topping groups/options.
- [ ] Topping pricing.
- [ ] Topping stock/recipe.
- [ ] Custom cake builder API.

### Phase 5 — Inventory và purchasing

- [ ] Batch inventory.
- [ ] FEFO.
- [ ] Reservation/consumption.
- [ ] Low-stock/expiry alerts.
- [ ] Supplier/purchase.

### Phase 6 — Orders và payment online

- [ ] POS/order API.
- [ ] Deposit rule.
- [ ] Payment provider integration.
- [ ] Webhook/idempotency.
- [ ] Refund/reconciliation.

### Phase 7 — Frontend

- [ ] Admin shell.
- [ ] Employee/permission UI.
- [ ] Product/topping admin UI.
- [ ] Customer catalog.
- [ ] Cake builder.
- [ ] Checkout/payment status.

### Phase 8 — Reports, AI và production hardening

- [ ] Sales/inventory/employee reports.
- [ ] AI read-only tools.
- [ ] AI authorization tests.
- [ ] E2E tests.
- [ ] Monitoring, backup, deployment.

## 8. Definition of Done tổng thể

- [ ] Topping được cấu hình và tính giá ở backend.
- [ ] Topping có thể liên kết tồn kho hoặc recipe.
- [ ] Đơn lưu snapshot topping và giá.
- [ ] Nhân viên, role, permission và session revoke hoạt động.
- [ ] Không thể truy cập API vượt quyền.
- [ ] Thanh toán online xác thực webhook và xử lý idempotent.
- [ ] Không lưu dữ liệu thẻ nhạy cảm.
- [ ] Payment success cập nhật order đúng một lần.
- [ ] Có refund/reconciliation flow.
- [ ] Có unit, integration, authorization và E2E tests.
- [ ] Có migration rollback và data reconciliation.
- [ ] Có tài liệu API, ERD và runbook triển khai.
