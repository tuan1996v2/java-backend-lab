# Cẩm nang Đồ nghề Backend (Spring Boot 3 + JPA) — 3 Tầng Thực Chiến

> Tài liệu tra cứu nhanh cho **Lead Mobile Developer (React Native / TypeScript)** chuyển sang Java & Spring Boot.
> Trình tự đúng theo **chiều dự án thực tế từ dưới lên (Bottom-Up)**: `Repository` $\rightarrow$ `Service` $\rightarrow$ `Controller`.

---

## Tầng 1: `Repository` (Giao tiếp Database — Spring Data JPA & SQL)

**Ánh xạ JS/TS:** Giống như **Prisma / TypeORM / Supabase Client** — nơi duy nhất nói chuyện với Database. Bạn chỉ khai báo `interface`, Spring tự sinh code SQL chạy thật.

### 1.1. Đồ nghề có sẵn miễn phí khi `extends JpaRepository<Entity, Long>`
Không cần viết thêm 1 dòng code nào, bạn đã có sẵn:

| Hàm có sẵn | Sinh ra SQL gì? | Trả về gì? | Dùng khi nào? |
| :--- | :--- | :--- | :--- |
| `save(entity)` | `INSERT` (nếu `id == null`) hoặc `UPDATE` (nếu `id != null`) | `Entity` đã lưu (có sẵn `id`) | Tạo mới hoặc lưu bản ghi đã sửa |
| `saveAll(list)` | Batch `INSERT` / `UPDATE` | `List<Entity>` | Tạo nhiều dòng một lúc (vd: các dòng `OrderItem`) |
| `findById(id)` | `SELECT ... WHERE id = ?` | `Optional<Entity>` | Tìm 1 dòng theo khóa chính |
| `findAll()` | `SELECT ... FROM table` | `List<Entity>` | Lấy hết bảng (**cẩn thận bảng lớn!**) |
| `findAll(Pageable)` | `SELECT ... LIMIT ? OFFSET ?` + `COUNT(*)` | `Page<Entity>` | Phân trang chuẩn cho `FlatList` |
| `existsById(id)` | `SELECT count(*) > 0 ...` | `boolean` | Check tồn tại nhanh, không kéo cả dòng về |
| `count()` | `SELECT count(*) FROM table` | `long` | Đếm số dòng (vd: `DataSeeder` check bảng rỗng) |
| `deleteById(id)` | `DELETE FROM table WHERE id = ?` | `void` | Xóa cứng (**F&B ít dùng, ưu tiên xóa mềm `deleted = true`**) |

*(Gắn thêm `JpaSpecificationExecutor<Entity>` để mở khóa `findAll(Specification, Pageable)` cho màn hình lọc động nhiều điều kiện.)*

### 1.2. 3 cách viết câu Query riêng trong `Repository`

| Cách viết | Khi nào dùng? | Ví dụ thật trong dự án | Ưu & Nhược điểm |
| :--- | :--- | :--- | :--- |
| **1. Derived Query** (Ghép tên hàm tiếng Anh) | Điều kiện đơn giản (1–3 tiêu chí cố định) | `Optional<MenuItem> findByIdAndDeletedFalse(Long id);`<br>`boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);`<br>`List<MenuItem> findByCategoryIdAndDeletedFalse(Long categoryId);` | Siêu nhanh, sai tên cột là báo lỗi ngay lúc khởi động app. Quá 3 điều kiện tên hàm dài ngoằng khó đọc. |
| **2. `@Query` (JPQL)** (Viết trên tên Class Java) | Query phức tạp vừa, cần **`JOIN FETCH`** trị N+1 hoặc `GROUP BY` | `@Query("SELECT o FROM Order o JOIN FETCH o.items WHERE o.id = :id")` | Chủ động kiểm soát SQL, trị triệt để N+1 Query. |
| **3. `@Query(..., nativeQuery = true)`** (SQL thuần Postgres/H2) | Báo cáo nặng, hàm đặc thù của DB (`EXPLAIN`, CTE, Window Function) | `@Query(value = "SELECT SUM(total) FROM orders ...", nativeQuery = true)` | Tốc độ tối đa cho báo cáo, nhưng gắn chặt vào cú pháp riêng của DB đang dùng. |
| **4. `Specification<Entity>`** | Tìm kiếm/lọc động nhiều ô optional trên UI (tên + khoảng giá + danh mục + trạng thái) | `menuItemRepository.findAll(spec, pageable)` | Ghép `WHERE ... AND ...` động tùy user chọn ô nào; không phải đẻ 10 hàm `findBy...` khác nhau. |

### 1.3. Từ khóa ghép tên hàm Derived Query hay dùng nhất
- **Đầu hàm (Hành động):** `findBy...` (lấy dữ liệu), `existsBy...` (trả `boolean` check trùng), `countBy...` (đếm).
- **Điều kiện nối:** `And`, `Or`, `IgnoreCase` (không phân biệt hoa thường), `Containing` (`LIKE %...%`), `True` / `False`, `LessThan` / `GreaterThan` / `Between`, `In`, `IsNull` / `IsNotNull`.
- **Sắp xếp:** `OrderBySortOrderAsc`, `OrderByCreatedAtDesc`.
- **Kiểu trả về hợp lệ:**
  - Chắc chắn tối đa 1 dòng $\rightarrow$ `Optional<Entity>` (để Service gọi `.orElseThrow(...)`).
  - Nhiều dòng $\rightarrow$ `List<Entity>` hoặc `Page<Entity>` (nếu truyền `Pageable`).
  - Check tồn tại $\rightarrow$ `boolean`.

### 1.4. Luật & Bẫy Production ở tầng `Repository`
- **CẤM quên `AndDeletedFalse`** trong hệ thống xóa mềm (nếu quên, món đã xóa vẫn hiện lên hoặc chặn mã trùng).
- **Cẩn thận bẫy N+1 Query:** Quan hệ `@ManyToOne(fetch = FetchType.LAZY)` khiến Hibernate bắn thêm `SELECT` bảng cha khi đọc `category.name`. Với danh sách lớn/đơn hàng có nhiều dòng con, dùng `JOIN FETCH` ở `@Query`.
- **Không dùng `findAll()` không phân trang** trên bảng tăng trưởng mỗi ngày (`orders`, `payments`, `logs`) $\rightarrow$ sập RAM (`OOM`) khi DB lên vài trăm nghìn dòng.

---

## Tầng 2: `Service` (Trái tim Nghiệp vụ & Transaction)

**Ánh xạ JS/TS:** Giống tầng **UseCase / Business Logic** thuần túy (hoàn toàn không biết HTTP, URL, Status Code là gì ở góc độ routing — chỉ nhận DTO/tham số, xử lý luật nhà hàng, gọi Repository & Mapper, ném Exception nghiệp vụ nếu sai).

### 2.1. Tất cả `@` và thành phần trong một `ServiceImpl`

| Thành phần / `@` | Gắn ở đâu? | Tác dụng & Bản chất |
| :--- | :--- | :--- |
| **`Interface` (`MenuService`)** | File riêng | Hợp đồng đầu ra của tầng nghiệp vụ ("Service này làm được việc gì?"). Controller **chỉ gọi qua Interface**, không gọi thẳng `Impl`. |
| **`@Service`** | Trên đầu class `Impl` | Báo Spring tạo 1 instance duy nhất (Singleton Bean) quản lý trong IoC Container để tiêm (`inject`) vào Controller. |
| **`@RequiredArgsConstructor`** | Trên đầu class `Impl` | Lombok tự tạo constructor cho mọi field `private final` (Dependency Injection sạch nhất, không dùng `@Autowired` lên field). |
| **`@Transactional(readOnly = true)`** | Trên đầu class `Impl` | Mặc định toàn bộ hàm đọc (`GET`) chạy ở chế độ chỉ đọc: tối ưu hiệu năng Hibernate (không theo dõi dirty-checking), tránh ghi nhầm. |
| **`@Transactional`** | Trên từng hàm ghi (`create`, `update`, `delete`, `checkout`) | **BẮT BUỘC** gắn lên hàm ghi DB để ghi đè `readOnly = true`. Bảo đảm **tính toàn vẹn (Atomicity)**: hoặc toàn bộ câu `INSERT/UPDATE` cùng thành công, hoặc **Rollback sạch sẽ** khi có `RuntimeException` giữa chừng! |
| **Mapper (`MenuItemMapper`)** | Tiêm `private final` | Dịch qua lại `Request DTO -> Entity` và `Entity -> Response DTO`. |

### 2.2. Bộ 3 Exception chuẩn của dự án (`GlobalExceptionHandler` tự bắt & đổi thành HTTP Status)

| Exception cần `throw` trong Service | HTTP Status trả về Mobile | Dùng khi nào? |
| :--- | :--- | :--- |
| `ResourceNotFoundException("...")` | `404 Not Found` | Không tìm thấy `id` món ăn, `id` danh mục, `id` đơn hàng trong DB. |
| `BusinessException("...", HttpStatus.CONFLICT)` | `409 Conflict` | Trùng mã duy nhất (`code` món ăn đã tồn tại), thanh toán trùng đơn, bàn đã có khách. |
| `BusinessException("...")` | `400 Bad Request` | Vi phạm luật nghiệp vụ (món đã `OUT_OF_STOCK` không thể đặt, đơn đã hủy không thể sửa). |

### 2.3. Khuôn 5 bước chuẩn của một hàm Ghi dữ liệu trong `ServiceImpl`
1. **Check luật nghiệp vụ & trùng lặp:** `existsBy...` $\rightarrow$ ném `BusinessException(..., HttpStatus.CONFLICT)`.
2. **Tìm các bảng cha/liên quan:** `findById(...)` $\rightarrow$ `.orElseThrow(() -> new ResourceNotFoundException(...))`.
3. **Map DTO $\rightarrow$ Entity & gắn quan hệ:** `Entity e = mapper.toEntity(req); e.setCategory(category);` *(Entity DB giữ object `Category`, không giữ mỗi số `categoryId` như DTO)*.
4. **Tính toán / xử lý tiền tệ (nếu có):** Luôn dùng `BigDecimal` (so sánh bằng `compareTo`, chia bằng `divide(..., RoundingMode.HALF_UP)`, **cấm `double`/`float`**).
5. **Lưu & trả Response DTO:** `Entity saved = repo.save(e); return mapper.toResponse(saved);`.

### 2.4. Bẫy Production ở tầng `Service`
- **Quên `@Transactional` trên hàm ghi nhiều bảng** (vd: tạo `Order` xong, lưu `OrderItem` bị lỗi $\rightarrow$ DB còn lại cái `Order` rỗng không có món!).
- **Tự nuốt `try/catch` Exception mà không throw lại** bên trong `@Transactional` $\rightarrow$ Spring tưởng hàm chạy ngon nên **không Rollback**, dữ liệu bị lưu nửa vời!
- **Trả thẳng `@Entity` ra khỏi Service/Controller** $\rightarrow$ lộ cột nhạy cảm, dễ dính `LazyInitializationException` hoặc vòng lặp JSON vô tận.

---

## Tầng 3: `Controller` (Cửa ngõ HTTP & Hợp đồng REST)

**Ánh xạ JS/TS:** Giống **Express Router + Zod/Yup Validation**. Nhiệm vụ cực mỏng (3–5 dòng/hàm): đón HTTP Request, kiểm tra dữ liệu thô, đẩy xuống `Service`, bọc kết quả vào `ApiResponse`. **TUYỆT ĐỐI KHÔNG viết logic `if/else` nghiệp vụ hay gọi `Repository` trong Controller!**

### 3.1. Toàn bộ 4 nhóm `@` có thể dùng trong 1 `Controller`

| Nhóm | Annotation | Gắn ở đâu? | Tác dụng (Ánh xạ RN / Express) |
| :--- | :--- | :--- | :--- |
| **1. Đầu Class** | `@RestController` | Trên class | Đánh dấu API trả JSON (`res.json(...)`). |
| | `@RequestMapping("/api/...")` | Trên class | Tiền tố URL chung (`app.use('/api/menu', router)`). |
| | `@RequiredArgsConstructor` | Trên class | Tiêm `Service` interface vào (`private final MenuService`). |
| | `@Tag(name = ..., description = ...)` | Trên class | Gom nhóm API trên Swagger UI. |
| **2. Đầu Hàm** | `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping` / `@DeleteMapping` | Trên hàm | Khai báo HTTP Method + path con nối thêm sau `@RequestMapping`. |
| | `@ResponseStatus(HttpStatus.CREATED)` | Trên hàm (`POST`) | Đổi mã HTTP trả về từ `200 OK` mặc định sang `201 Created` (hoặc `204`). |
| | `@Operation(summary = ...)` | Trên hàm | Mô tả ngắn cho API trên Swagger UI. |
| **3. Tham số Hàm** | `@PathVariable` | Trước tham số | Lấy biến **trực tiếp trên URL**: `/api/menu/{id}` $\rightarrow$ `/api/menu/3`. |
| | `@RequestParam` | Trước tham số | Lấy biến **sau dấu `?`**: `/api/menu/by-category?categoryId=2` (hỗ trợ `required = false`, `defaultValue = ...`). |
| | `@RequestBody` | Trước tham số | Đọc cục **JSON trong HTTP body** (`req.body`) ép thành Java DTO. |
| | `@Valid` | Đứng cạnh `@RequestBody` | Bắt Spring check `@NotNull`, `@NotBlank`, `@DecimalMin`... trong DTO **trước khi chạy vào hàm**; sai tự trả `400 Bad Request`. |
| | `@RequestHeader` | Trước tham số | Đọc HTTP Header (vd `Authorization`, `X-Branch-Id`). |

### 3.2. Bảng ma trận: Phương thức HTTP nào đi với `@` nào? (Bảng tra cứu thực chiến — Chuẩn REST Quốc tế RFC 9110)

| Annotation Method | Mục đích F&B | Mobile `axios` gọi sao? | `@PathVariable` (`/{id}`) | `@RequestParam` (`?a=1`) | `@RequestBody` + `@Valid` | `@ResponseStatus` thường dùng | Ví dụ chữ ký hàm thật & Ghi chú hạ tầng mạng |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- | :--- |
| **`@GetMapping`** | Lấy list, lọc, xem chi tiết | `axios.get('/api/menu', { params })` | ✅ (`/{id}`) | ✅ (lọc, search, page) | ❌ **KHÔNG dùng** | Mặc định `200 OK` | `getDetail(@PathVariable Long id)` / `getByCat(@RequestParam Long categoryId)`<br>*(Chrome `fetch` lỗi, iOS/Cloudflare/Proxy tự cắt body của `GET`!)* |
| **`@PostMapping`** | Tạo mới, đặt đơn, thanh toán, login | `axios.post('/api/menu', body)` | ⚠️ Hiếm (`/orders/{id}/items`) | ⚠️ Ít (trừ upload file) | ✅ **BẮT BUỘC** | **`HttpStatus.CREATED` (`201`)** | `createMenuItem(@Valid @RequestBody MenuItemRequest req)`<br>*(Không Idempotent: bấm 3 lần tạo 3 dòng. Nginx/Axios không dám tự retry!)* |
| **`@PutMapping`** | Sửa **TOÀN BỘ** bản ghi `/{id}` | `axios.put('/api/menu/3', body)` | ✅ **CÓ** (`/{id}`) | ❌ Ít dùng | ✅ **CÓ** (full DTO) | Mặc định `200 OK` | `update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest req)` |
| **`@PatchMapping`** | Sửa **1 PHẦN** (đổi `status`) | `axios.patch('/api/menu/3/status', body)` | ✅ **CÓ** (`/{id}`) | ⚠️ Tùy chọn | ✅ Hoặc body nhỏ | Mặc định `200 OK` | `changeStatus(@PathVariable Long id, @RequestParam MenuItemStatus status)` |
| **`@DeleteMapping`** | Xóa / Xóa mềm `/{id}` | `axios.delete('/api/menu/3')` | ✅ **CÓ** (`/{id}`) | ⚠️ Ít (`?reason=...`) | ❌ **KHÔNG dùng** | `200 OK` / `204 NO_CONTENT` | `delete(@PathVariable Long id)`<br>*(Proxy hay cắt body của `DELETE`; truyền `id` qua URL.)* |

### 3.3. `POST` vs `PUT` vs `PATCH` khác nhau như thế nào? Khi nào dùng cái nào?

| Method | Bản chất | Bấm 3 lần liên tiếp (Idempotency) | Trường hợp thực tế trong App Nhà hàng (F&B) |
| :--- | :--- | :--- | :--- |
| **`POST`** | **Tạo mới hoàn toàn** 1 bản ghi (hoặc thực hiện 1 giao dịch mới) | ❌ Sinh ra **3 bản ghi mới** (hoặc **tạo 3 đơn hàng / trừ tiền 3 lần**!) | • Tạo món mới (`POST /api/menu`)<br>• Khách đặt đơn mới (`POST /api/orders`)<br>• Thêm món vào đơn (`POST /api/orders/5/items`)<br>• **Login** (`POST /api/auth/login` — giấu password vào Body HTTPS) |
| **`PUT`** | **Thay thế TOÀN BỘ** bản ghi `/{id}` bằng một phiên bản mới | ✅ **An toàn** — gửi 3 lần vẫn cho đúng 1 kết quả cuối cùng trên dòng đó | • Màn hình **"Chỉnh sửa món ăn"** ở App Quản lý: form đã load đủ `categoryId, code, name, price, description, status`, sửa xong gửi **nguyên bộ JSON đầy đủ** lên `PUT /api/menu/3` |
| **`PATCH`** | **Cập nhật MỘT PHẦN** (chỉ sửa 1–2 cột, các cột khác giữ nguyên) | ✅ **An toàn** (khi gán giá trị cố định như set `status`) | • Đầu bếp gạt công tắc **"Báo hết món"**: chỉ đổi đúng `status = OUT_OF_STOCK` (`PATCH /api/menu/3/status`), không cần gửi lại tên/giá/mô tả!<br>• Bếp bấm **"Nấu xong"** (`PATCH /api/kitchen/items/12/status`) |

> **Sự thật kỹ thuật cần nhớ:** Bên trong Java/Spring Boot thuần túy, `@PostMapping` / `@PutMapping` / `@PatchMapping` **chỉ là nhãn điều hướng routing**, code lưu DB hoàn toàn giống nhau do bạn viết ở Service. Nhưng ở **lớp hạ tầng bên ngoài** (Nginx `proxy_next_upstream`, CDN cache, CORS Preflight, Client Axios/React Query retry) và **hợp đồng giao tiếp giữa team Mobile – Backend – QA**, phân biệt đúng 5 Method là bắt buộc để không gây tai nạn dữ liệu (như tạo trùng đơn hàng / trừ tiền 2 lần).
