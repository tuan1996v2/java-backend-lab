# Nhật ký học tập & Đồng bộ ngữ cảnh (`java-backend-lab`)

> **Hướng dẫn tiếp tục trên máy khác (Mac mini ở nhà / máy công ty):**
> 1. `git pull`
> 2. Mở Antigravity chat mới và nhắn:
>    - **`"ôn bài"`** $\rightarrow$ Mentor sẽ **in lại đầy đủ toàn bộ các bảng trong [BACKEND_CHEATSHEET.md](BACKEND_CHEATSHEET.md)** (Tất cả `@` trong `Controller`, Bảng ma trận phương thức HTTP dùng `@` nào, `POST` vs `PUT` vs `PATCH`, Bảng tổng quan `Repository`, Bảng tổng quan `Service`) trực tiếp ra chat để bạn đọc lại!
>    - **`"tiếp tục học"`** *(hoặc **`"bài tiếp theo"`**)* $\rightarrow$ Mentor nối đúng ngay bước đang dở!
> *(Muốn ôn lại bài tập Java Core lúc rảnh: `git checkout practice/java-core`)*

---

## 1. Hồ sơ người học & Nguyên tắc dạy đã chốt cứng (cập nhật 28/11)
- **Người học:** Lead Mobile Developer (**5 năm React Native / TS**), **mới bắt đầu Java & Spring Boot** (không phải chuyên gia Java, không chạy đua làm thương mại).
- **Dự án thực hành:** **Restaurant Backend (F&B)** — Modular Monolith (`common/`, `menu/`, `table/`...), bắt đầu từ 1 nhà hàng (`branchId = 1L`), mở rộng dần thành Chuỗi nhà hàng.
- **Phong cách học bắt buộc (trong `AGENTS.md` & `SKILL.md`):**
  1. **Luôn ánh xạ React Native / TypeScript $\leftrightarrow$ Java / Spring / SQL** trước khi đưa cú pháp mới.
  2. **Chủ động đưa "Bản đồ & Bảng điều khiển đầy đủ" TRƯỚC KHI giao bài code (KHÔNG giấu nghề / nhỏ giọt):** Trước bất kỳ tầng hay kỹ thuật mới nào (`Repository`, `Service`, `Controller`, `Pageable`, `Specification`, `Transaction`, `Security`...), Mentor phải đưa trọn bộ bảng so sánh `@`/phương thức, cái nào dùng khi nào, cái nào chạy được nhưng Production né/cấm và vì sao (cả Java, SQL lẫn hạ tầng mạng/Client).
  3. **Đi từng nấc code thực hành một ("nước gạo $\rightarrow$ cháo $\rightarrow$ cơm phở $\rightarrow$ hải sản mỹ vị") — CẤM gộp hay nhảy cóc:**
     `List` thuần + chạy Swagger $\rightarrow$ `GET /{id}` / `1 @RequestParam` $\rightarrow$ `POST @RequestBody` $\rightarrow$ `Pageable` $\rightarrow$ `Specification`.
  4. **Show & Mổ xẻ ví dụ riêng trong chat TRƯỚC (kèm bảng đối chiếu 1-1 vào class thật), Người học tự viết TODO trong file SAU:** Không viết hộ mất phần thực hành của người học, cũng không để người học tự đoán class không tồn tại.
  5. **ĐÚNG CHIỀU DỰ ÁN THỰC TẾ (Bottom-Up, CẤM dạy ngược):** Mọi ví dụ mẫu và thứ tự hướng dẫn TODO bắt buộc đi từ dưới lên: `Entity` $\rightarrow$ `DTO/Mapper` $\rightarrow$ `Repository` $\rightarrow$ `Service` (`Interface` $\rightarrow$ `Impl`) $\rightarrow$ `Controller` (luôn sau cùng) $\rightarrow$ Swagger/SQL.

---

## 2. Những gì đã hoàn thành tới cuối buổi 29/11

### A. Core Java (đã lưu trọn bộ trên nhánh `practice/java-core`)
- Module 1–5 + `StreamQuickDrill`: `String`, `BigDecimal`, `List/Set/Map`, `Enum`, `Optional`, `Exception`, `record`, `Stream API`.

### B. Hạ tầng `common/` & Tài liệu tra cứu trên `main`
- [BaseEntity.java](src/main/java/com/learning/backend/common/entity/BaseEntity.java) (`id`, `branchId = 1L`, `createdAt`, `updatedAt`, `deleted`) + `@EnableJpaAuditing` ở [JavaBackendLabApplication.java](src/main/java/com/learning/backend/JavaBackendLabApplication.java).
- [ApiResponse.java](src/main/java/com/learning/backend/common/dto/ApiResponse.java), [PageResponse.java](src/main/java/com/learning/backend/common/dto/PageResponse.java), [BusinessException.java](src/main/java/com/learning/backend/common/exception/BusinessException.java), [ResourceNotFoundException.java](src/main/java/com/learning/backend/common/exception/ResourceNotFoundException.java), [GlobalExceptionHandler.java](src/main/java/com/learning/backend/common/exception/GlobalExceptionHandler.java), [TextNormalizer.java](src/main/java/com/learning/backend/common/util/TextNormalizer.java), [OpenApiConfig.java](src/main/java/com/learning/backend/common/config/OpenApiConfig.java), [RestaurantDataSeeder.java](src/main/java/com/learning/backend/common/config/RestaurantDataSeeder.java) (tự nạp 4 danh mục + 10 món ăn mẫu vào H2 `restaurantdb`).
- **[BACKEND_CHEATSHEET.md](BACKEND_CHEATSHEET.md):** Cẩm nang đầy đủ 3 tầng **`Repository` $\rightarrow$ `Service` $\rightarrow$ `Controller`** (tất cả `@`, bảng ma trận `GET/POST/PUT/PATCH/DELETE`, JVM vs Nginx/Proxy/Client retry, bẫy Production).

### C. Phân hệ Thực đơn `menu/` (Giai đoạn 1 — HOÀN THÀNH 5 NẤC)
- **Entity & Enum:** [MenuItemStatus.java](src/main/java/com/learning/backend/menu/entity/MenuItemStatus.java), [Category.java](src/main/java/com/learning/backend/menu/entity/Category.java), [MenuItem.java](src/main/java/com/learning/backend/menu/entity/MenuItem.java).
- **Repository & Specification:** [CategoryRepository.java](src/main/java/com/learning/backend/menu/repository/CategoryRepository.java), [MenuItemRepository.java](src/main/java/com/learning/backend/menu/repository/MenuItemRepository.java), [MenuItemSpecification.java](src/main/java/com/learning/backend/menu/repository/MenuItemSpecification.java) (`Predicate`, `CriteriaBuilder`, `cb.like`/`cb.lower`).
- **DTO & MapStruct Mapper:** [CategoryResponse.java](src/main/java/com/learning/backend/menu/dto/CategoryResponse.java), [MenuItemRequest.java](src/main/java/com/learning/backend/menu/dto/MenuItemRequest.java), [MenuItemFilterRequest.java](src/main/java/com/learning/backend/menu/dto/MenuItemFilterRequest.java), [MenuItemResponse.java](src/main/java/com/learning/backend/menu/dto/MenuItemResponse.java), [MenuItemMapper.java](src/main/java/com/learning/backend/menu/mapper/MenuItemMapper.java).
- **Service & Controller:** [MenuService.java](src/main/java/com/learning/backend/menu/service/MenuService.java), [MenuServiceImpl.java](src/main/java/com/learning/backend/menu/service/impl/MenuServiceImpl.java), [MenuController.java](src/main/java/com/learning/backend/menu/controller/MenuController.java) — hoàn thành đủ 5 nấc (`GET /categories`, `GET /menu` phân trang `Pageable` + `@ParameterObject` + `max-page-size: 100`, `GET /{id}`, `GET /by-category` phân trang, `POST /menu`, `GET /search` với `Specification`).

### D. Phân hệ Bàn ăn `table/` (Giai đoạn 1 — HOÀN THÀNH)
- **Entity, DTO, Repo, Service, Controller:** [DiningTable.java](src/main/java/com/learning/backend/table/entity/DiningTable.java), [TableStatus.java](src/main/java/com/learning/backend/table/entity/TableStatus.java), [TableFilterRequest.java](src/main/java/com/learning/backend/table/dto/TableFilterRequest.java), [TableResponse.java](src/main/java/com/learning/backend/table/dto/TableResponse.java), [TableRepository.java](src/main/java/com/learning/backend/table/repository/TableRepository.java), [TableSpecification.java](src/main/java/com/learning/backend/table/repository/TableSpecification.java), [TableService.java](src/main/java/com/learning/backend/table/service/TableService.java), [TableServiceImpl.java](src/main/java/com/learning/backend/table/service/impl/TableServiceImpl.java), [TableController.java](src/main/java/com/learning/backend/table/controller/TableController.java) (`GET /api/tables/search`).

### E. Phân hệ Đặt món `order/` (Giai đoạn 2 — HOÀN THÀNH NẤC 1 & 2)
- **Kiến trúc Khóa ngoại mềm (ID thuần chuẩn Microservices):** Bỏ `@OneToMany`/`@ManyToOne`, chỉ lưu `Long tableId`, `Long orderId`, `Long menuItemId` + tự ghép ở `Service`.
- **Entity & DTO:** [OrderStatus.java](src/main/java/com/learning/backend/order/entity/OrderStatus.java), [Order.java](src/main/java/com/learning/backend/order/entity/Order.java), [OrderItem.java](src/main/java/com/learning/backend/order/entity/OrderItem.java), [CreateOrderRequest.java](src/main/java/com/learning/backend/order/dto/CreateOrderRequest.java), [CreateOrderItemRequest.java](src/main/java/com/learning/backend/order/dto/CreateOrderItemRequest.java), [OrderResponse.java](src/main/java/com/learning/backend/order/dto/OrderResponse.java), [OrderItemResponse.java](src/main/java/com/learning/backend/order/dto/OrderItemResponse.java).
- **Service & Controller:** [OrderRepository.java](src/main/java/com/learning/backend/order/repository/OrderRepository.java), [OrderItemRepository.java](src/main/java/com/learning/backend/order/repository/OrderItemRepository.java), [OrderService.java](src/main/java/com/learning/backend/order/service/OrderService.java), [OrderServiceImpl.java](src/main/java/com/learning/backend/order/service/impl/OrderServiceImpl.java), [OrderController.java](src/main/java/com/learning/backend/order/controller/OrderController.java) (`GET /api/orders/{id}` và `POST /api/orders` với `@Transactional`, Snapshot giá, `BigDecimal`, `UUID.randomUUID()`).

### F. Phân hệ Bếp & Thu ngân `kitchen/`, `payment/` (Giai đoạn 3 — HOÀN THÀNH)
- **Bếp (`kitchen/`):** [KitchenItemStatus.java](src/main/java/com/learning/backend/kitchen/entity/KitchenItemStatus.java) (Enum State Machine `canTransitionTo`: `PENDING -> COOKING -> READY -> SERVED`), [KitchenService.java](src/main/java/com/learning/backend/kitchen/service/KitchenService.java), [KitchenServiceImpl.java](src/main/java/com/learning/backend/kitchen/service/impl/KitchenServiceImpl.java), [KitchenController.java](src/main/java/com/learning/backend/kitchen/controller/KitchenController.java) (`PATCH /api/kitchen/items/{id}/status`).
- **Thu ngân (`payment/`):** [PaymentMethod.java](src/main/java/com/learning/backend/payment/entity/PaymentMethod.java), [Payment.java](src/main/java/com/learning/backend/payment/entity/Payment.java) (`unique = true` trên `orderId`), [CheckoutRequest.java](src/main/java/com/learning/backend/payment/dto/CheckoutRequest.java), [PaymentResponse.java](src/main/java/com/learning/backend/payment/dto/PaymentResponse.java), [PaymentRepository.java](src/main/java/com/learning/backend/payment/repository/PaymentRepository.java), `OrderRepository.findByIdWithLock` (`@Lock(LockModeType.PESSIMISTIC_WRITE)`), [PaymentService.java](src/main/java/com/learning/backend/payment/service/PaymentService.java), [PaymentServiceImpl.java](src/main/java/com/learning/backend/payment/service/impl/PaymentServiceImpl.java), [PaymentController.java](src/main/java/com/learning/backend/payment/controller/PaymentController.java) (`POST /api/payments/checkout` tính VAT `RoundingMode.HALF_UP` + giải phóng bàn).

### G. Phân hệ Auth & Bảo mật `auth/` (Giai đoạn 4 — HOÀN THÀNH)
- **Hạ tầng JWT & Security:** [JwtService.java](src/main/java/com/learning/backend/auth/security/JwtService.java), [JwtAuthenticationFilter.java](src/main/java/com/learning/backend/auth/security/JwtAuthenticationFilter.java), [SecurityConfig.java](src/main/java/com/learning/backend/auth/security/SecurityConfig.java) (`BCryptPasswordEncoder`, `STATELESS`, `@EnableMethodSecurity`).
- **API & RBAC:** `POST /api/auth/register` & `POST /api/auth/login` ([AuthController.java](src/main/java/com/learning/backend/auth/controller/AuthController.java)), `GET /api/users/search` ([UserSpecification.java](src/main/java/com/learning/backend/auth/repository/UserSpecification.java)), `@PreAuthorize` trên `KitchenController`, `PaymentController`, `MenuController`, và custom `403` JSON trong [GlobalExceptionHandler.java](src/main/java/com/learning/backend/common/exception/GlobalExceptionHandler.java).

### H. Báo cáo Doanh thu Native SQL `payment/` (Giai đoạn 5 — HOÀN THÀNH)
- [RevenueByMethodProjection.java](src/main/java/com/learning/backend/payment/dto/RevenueByMethodProjection.java) + `PaymentRepository.getRevenueByMethod()` (`nativeQuery = true`, `COUNT(*)`, `COALESCE(SUM(final_amount), 0)`, `GROUP BY method`) + `GET /api/payments/report` (`@PreAuthorize("hasRole('ADMIN')")`).

### I. Hạ tầng Production & Vận hành thực tế (HOÀN THÀNH)
- **Docker + PostgreSQL 16 + Flyway + DBeaver:** [docker-compose.yml](docker-compose.yml), [application-postgres.yml](src/main/resources/application-postgres.yml) (`ddl-auto: validate`), Migrations [V1__init_schema.sql](src/main/resources/db/migration/V1__init_schema.sql), [V2__add_phone_to_users.sql](src/main/resources/db/migration/V2__add_phone_to_users.sql), [V3__cleanup_customer_users.sql](src/main/resources/db/migration/V3__cleanup_customer_users.sql), và [RestaurantDataSeeder.java](src/main/java/com/learning/backend/common/config/RestaurantDataSeeder.java) nạp đầy đủ dữ liệu liên kết cho cả 7 bảng.
- **RBAC F&B thực tế ([SecurityConfig.java](src/main/java/com/learning/backend/auth/security/SecurityConfig.java), [UserController.java](src/main/java/com/learning/backend/auth/controller/UserController.java)):** Mở public cho khách gọi món tại bàn qua QR/iPad; xóa `CUSTOMER`, thêm `MANAGER` / `WAITER` / `STAFF` (tự đăng ký mặc định `STAFF` chờ phân quyền; `ADMIN`/`MANAGER` quản lý qua `GET /api/users/search`, `GET /api/users/roles`, `POST /api/users`, `PATCH /api/users/{id}/role`).
- **Tiện ích IDE:** [.vscode/tasks.json](.vscode/tasks.json) chạy nhanh Postgres/H2/Docker/Swagger (`Cmd + Shift + B`).
- **Hướng dẫn cài lại trên máy ở nhà:**
  1. Cài công cụ: `brew install --cask orbstack dbeaver-community` → mở **OrbStack** chờ khởi tạo xong.
  2. Chạy trong project: bấm **`Cmd + Shift + B`** (hoặc `cd /Users/tuanos/work/java-backend-lab && docker compose up -d && ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres`).
  3. Mở **DBeaver** → New Connection → **PostgreSQL** → Host `localhost`, Port `5432`, Database `restaurantdb`, User/Pass `postgres`/`postgres` → **Finish**.

---

## 3. ĐÚNG ĐIỂM DỪNG & BƯỚC TIẾP THEO KHI NHẮN `"tiếp tục học"` / `"bài tiếp theo"`
- **Đã hoàn thành 5/5 Giai đoạn + PostgreSQL/Flyway!** Tiếp theo có thể: (1) Tập viết Migration `V2__...sql` thêm cột mới, (2) Ôn lại `@Transactional` + `BigDecimal` + Lock, hoặc (3) Kết nối App React Native thật vào Backend.

---

## 4. Lộ trình tổng 5 Giai đoạn (Restaurant Backend)

| GĐ | Phạm vi & App sử dụng | API cốt lõi | Kỹ thuật Spring Boot & SQL | Trạng thái |
| :---: | :--- | :--- | :--- | :---: |
| **1** | **Thực đơn & Bàn (`menu/`, `table/`)** — *App Khách* | `GET /api/menu`, `GET /api/menu/{id}`, `GET /api/menu/by-category`, `POST /api/menu`, `Pageable`, `Specification`, `GET /api/tables` | `@Entity`, `@ManyToOne`, MapStruct, `@PathVariable`/`@RequestParam`/`@RequestBody`, `PageResponse`, `Specification`, `@Index` | **▶️ ĐANG HỌC (Xong code Nấc 3 `POST /api/menu`, tiếp theo: test Swagger/H2 Nấc 3 + sang Nấc 4 `Pageable`)** |
| **2** | **Đặt món tại bàn (`order/`)** — *App Khách* | `POST /api/orders`, `POST /api/orders/{id}/items`, `GET /api/orders/{id}` | Quan hệ 1-N (`Order`–`OrderItem`), `@Transactional`, Snapshot giá, `JOIN FETCH` | ⬜ Chưa học |
| **3** | **Bếp & Thu ngân (`kitchen/`, `payment/`)** | `PATCH /api/kitchen/items/{id}/status`, Checkout VAT + Voucher | Enum State Machine, Lock chống thanh toán trùng, SSE / WebSocket | ⬜ Chưa học |
| **4** | **Auth & DB thật (`auth/`)** | Login JWT + RBAC, chuyển H2 $\rightarrow$ PostgreSQL + DBeaver | Spring Security + JWT, Docker/Postgres, Flyway `.sql` | ⬜ Chưa học |
| **5** | **Kho, Báo cáo & Chuỗi (`inventory/`)** | Kho nguyên liệu BOM, doanh thu ngày, multi-branch `branch_id` | SQL `GROUP BY` / `SUM` / `EXPLAIN ANALYZE`, Redis Cache | ⬜ Chưa học |

---

## 5. Lệnh chạy nhanh
- **Chạy Spring Boot server (Swagger `/swagger-ui.html`, H2 `/h2-console`, JDBC URL `jdbc:h2:mem:restaurantdb`):**
  ```bash
  ./mvnw -o spring-boot:run
  ```
- **Kiểm tra build & boot sạch:**
  ```bash
  ./mvnw -o clean test
  ```
- **Ôn Java Core:** `git checkout practice/java-core` (xong quay lại `git checkout main`).
