package com.learning.backend.common.config;

import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.menu.entity.Category;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.repository.CategoryRepository;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderItem;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderItemRepository;
import com.learning.backend.order.repository.OrderRepository;
import com.learning.backend.payment.entity.Payment;
import com.learning.backend.payment.entity.PaymentMethod;
import com.learning.backend.payment.repository.PaymentRepository;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.Floor;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.FloorRepository;
import com.learning.backend.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tự động nạp bộ dữ liệu Nhà hàng đầy đủ & liên kết chặt chẽ trên cả 7 bảng khi khởi động.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final FloorRepository floorRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Map<String, String> DEFAULT_MENU_IMAGES = Map.ofEntries(
            Map.entry("MON-001", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-002", "https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-003", "https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-004", "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-005", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-006", "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-007", "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-008", "https://images.unsplash.com/photo-1559737558-2f5a35f4523b?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-009", "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-010", "https://images.unsplash.com/photo-1563227812-0ea4c22e6cc8?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-011", "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-012", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-013", "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-014", "https://images.unsplash.com/photo-1598103442097-8b74394b95c6?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-015", "https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-016", "https://images.unsplash.com/photo-1558857563-b371033873b8?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-017", "https://images.unsplash.com/photo-1535958636474-b021ee887b13?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-018", "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-019", "https://images.unsplash.com/photo-1528975604071-b4dc52a2d18c?w=400&q=80&auto=format&fit=crop"),
            Map.entry("MON-020", "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80&auto=format&fit=crop")
    );

    private static final Map<String, String> SHORT_TABLE_CODE_MAP = Map.ofEntries(
            Map.entry("BAN-T1-01", "101"),
            Map.entry("BAN-T1-02", "102"),
            Map.entry("BAN-T1-03", "103"),
            Map.entry("BAN-T1-04", "104"),
            Map.entry("BAN-T2-01", "201"),
            Map.entry("BAN-T2-02", "202"),
            Map.entry("BAN-T2-03", "203"),
            Map.entry("BAN-SV-01", "S01"),
            Map.entry("BAN-SV-02", "S02"),
            Map.entry("BAN-SV-03", "S03"),
            Map.entry("BAN-VIP-01", "V01"),
            Map.entry("BAN-VIP-02", "V02")
    );

    @Override
    @Transactional
    public void run(String... args) {
        seedCategoriesAndMenu();
        seedFloors();
        seedTables();
        seedUsers();
        seedOrdersAndPayments();
    }

    private void seedCategoriesAndMenu() {
        if (categoryRepository.count() == 0) {
            Category khaiVi = categoryRepository.save(Category.builder().name("Khai vị").sortOrder(1).build());
            Category monChinh = categoryRepository.save(Category.builder().name("Món chính").sortOrder(2).build());
            Category lauNuong = categoryRepository.save(Category.builder().name("Lẩu & Nướng").sortOrder(3).build());
            Category doUong = categoryRepository.save(Category.builder().name("Đồ uống").sortOrder(4).build());
            Category trangMieng = categoryRepository.save(Category.builder().name("Tráng miệng").sortOrder(5).build());
            Category combo = categoryRepository.save(Category.builder().name("Combo Gia đình").sortOrder(6).build());

            menuItemRepository.saveAll(List.of(
                    MenuItem.builder().category(khaiVi).code("MON-001").name("Gỏi Ngó Sen Tôm Thịt").price(new BigDecimal("95000")).imageUrl("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=80&auto=format&fit=crop").description("Ngó sen giòn kết hợp tôm sú và thịt ba chỉ").build(),
                    MenuItem.builder().category(khaiVi).code("MON-002").name("Chả Giò Hải Sản").price(new BigDecimal("85000")).imageUrl("https://images.unsplash.com/photo-1544025162-d76694265947?w=400&q=80&auto=format&fit=crop").description("Vỏ giòn rụm, nhân tôm cua thịt băm").build(),
                    MenuItem.builder().category(khaiVi).code("MON-011").name("Súp Cua Tuyết Nhĩ").price(new BigDecimal("65000")).imageUrl("https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400&q=80&auto=format&fit=crop").description("Thịt cua tươi nấu nấm tuyết").build(),
                    MenuItem.builder().category(khaiVi).code("MON-012").name("Salad Cá Ngừ Sốt Mè Rang").price(new BigDecimal("79000")).imageUrl("https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400&q=80&auto=format&fit=crop").description("Rau củ Đà Lạt trộn sốt mè Nhật").build(),
                    MenuItem.builder().category(monChinh).code("MON-003").name("Phở Bò Tái Nạm Đặc Biệt").price(new BigDecimal("75000")).imageUrl("https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=400&q=80&auto=format&fit=crop").description("Nước dùng ninh xương 12 tiếng").build(),
                    MenuItem.builder().category(monChinh).code("MON-004").name("Cơm Chiên Dương Châu").price(new BigDecimal("89000")).imageUrl("https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=400&q=80&auto=format&fit=crop").description("Hạt cơm tơi, tôm, lạp xưởng, trứng gà").build(),
                    MenuItem.builder().category(monChinh).code("MON-005").name("Bò Lúc Lắc Khoai Tây").price(new BigDecimal("165000")).imageUrl("https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&q=80&auto=format&fit=crop").description("Thăn bò Úc áp chảo sốt tiêu đen").build(),
                    MenuItem.builder().category(monChinh).code("MON-013").name("Cá Diêu Hồng Chiên Xù").price(new BigDecimal("215000")).imageUrl("https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&q=80&auto=format&fit=crop").description("Cuốn bánh tráng rau sống mắm nêm").build(),
                    MenuItem.builder().category(monChinh).code("MON-014").name("Gà Đồi Nướng Mật Ong").price(new BigDecimal("285000")).imageUrl("https://images.unsplash.com/photo-1598103442097-8b74394b95c6?w=400&q=80&auto=format&fit=crop").description("Nguyên con kèm xôi chiên phồng").build(),
                    MenuItem.builder().category(lauNuong).code("MON-006").name("Lẩu Thái Tomyum Hải Sản").price(new BigDecimal("329000")).imageUrl("https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80&auto=format&fit=crop").description("Nồi lớn cho 4 người: tôm, mực, nghêu, nấm").build(),
                    MenuItem.builder().category(lauNuong).code("MON-007").name("Ba Chỉ Bò Mỹ Nướng Sốt Mè").price(new BigDecimal("189000")).imageUrl("https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=400&q=80&auto=format&fit=crop").description("Thái lát mỏng ăn kèm kim chi").build(),
                    MenuItem.builder().category(lauNuong).code("MON-008").name("Cua Cà Mau Hấp Bia").price(new BigDecimal("450000")).imageUrl("https://images.unsplash.com/photo-1559737558-2f5a35f4523b?w=400&q=80&auto=format&fit=crop").status(MenuItemStatus.SOLD_OUT).description("Tạm hết hàng trong ngày").build(),
                    MenuItem.builder().category(lauNuong).code("MON-015").name("Sườn Non Heo Nướng BBQ").price(new BigDecimal("235000")).imageUrl("https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?w=400&q=80&auto=format&fit=crop").description("Ướp sốt BBQ hun khói 6 giờ").build(),
                    MenuItem.builder().category(doUong).code("MON-009").name("Trà Đào Cam Sả").price(new BigDecimal("45000")).imageUrl("https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&q=80&auto=format&fit=crop").description("Ly lớn mát lạnh").build(),
                    MenuItem.builder().category(doUong).code("MON-010").name("Nước Ép Dưa Hấu Tươi").price(new BigDecimal("40000")).imageUrl("https://images.unsplash.com/photo-1563227812-0ea4c22e6cc8?w=400&q=80&auto=format&fit=crop").description("Ép nguyên chất không đường").build(),
                    MenuItem.builder().category(doUong).code("MON-016").name("Trà Sen Vàng Kem Cheese").price(new BigDecimal("55000")).imageUrl("https://images.unsplash.com/photo-1558857563-b371033873b8?w=400&q=80&auto=format&fit=crop").description("Hạt sen bùi kèm lớp kem mặn").build(),
                    MenuItem.builder().category(doUong).code("MON-017").name("Bia Thủ Công IPA").price(new BigDecimal("69000")).imageUrl("https://images.unsplash.com/photo-1535958636474-b021ee887b13?w=400&q=80&auto=format&fit=crop").description("Ly 330ml hương hoa bia thơm đậm").build(),
                    MenuItem.builder().category(trangMieng).code("MON-018").name("Chè Khúc Bạch Hạnh Nhân").price(new BigDecimal("45000")).imageUrl("https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400&q=80&auto=format&fit=crop").description("Khúc bạch phô mai thanh mát").build(),
                    MenuItem.builder().category(trangMieng).code("MON-019").name("Bánh Flan Caramel Trứng Gà").price(new BigDecimal("35000")).imageUrl("https://images.unsplash.com/photo-1528975604071-b4dc52a2d18c?w=400&q=80&auto=format&fit=crop").description("Mềm mịn béo thơm").build(),
                    MenuItem.builder().category(combo).code("MON-020").name("Combo Sum Vầy 4 Người").price(new BigDecimal("699000")).imageUrl("https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&q=80&auto=format&fit=crop").description("1 Lẩu Thái + 1 Gỏi Ngó Sen + 1 Bò Lúc Lắc + 4 Trà Đào").build()
            ));
        } else if (menuItemRepository.count() <= 10) {
            Category trangMieng = categoryRepository.save(Category.builder().name("Tráng miệng").sortOrder(5).build());
            Category combo = categoryRepository.save(Category.builder().name("Combo Gia đình").sortOrder(6).build());
            List<Category> cats = categoryRepository.findAll();
            Category khaiVi = cats.get(0);
            Category monChinh = cats.size() > 1 ? cats.get(1) : khaiVi;
            Category lauNuong = cats.size() > 2 ? cats.get(2) : khaiVi;
            Category doUong = cats.size() > 3 ? cats.get(3) : khaiVi;

            menuItemRepository.saveAll(List.of(
                    MenuItem.builder().category(khaiVi).code("MON-011").name("Súp Cua Tuyết Nhĩ").price(new BigDecimal("65000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-011")).description("Thịt cua tươi nấu nấm tuyết").build(),
                    MenuItem.builder().category(khaiVi).code("MON-012").name("Salad Cá Ngừ Sốt Mè Rang").price(new BigDecimal("79000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-012")).description("Rau củ Đà Lạt trộn sốt mè Nhật").build(),
                    MenuItem.builder().category(monChinh).code("MON-013").name("Cá Diêu Hồng Chiên Xù").price(new BigDecimal("215000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-013")).description("Cuốn bánh tráng rau sống mắm nêm").build(),
                    MenuItem.builder().category(monChinh).code("MON-014").name("Gà Đồi Nướng Mật Ong").price(new BigDecimal("285000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-014")).description("Nguyên con kèm xôi chiên phồng").build(),
                    MenuItem.builder().category(lauNuong).code("MON-015").name("Sườn Non Heo Nướng BBQ").price(new BigDecimal("235000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-015")).description("Ướp sốt BBQ hun khói 6 giờ").build(),
                    MenuItem.builder().category(doUong).code("MON-016").name("Trà Sen Vàng Kem Cheese").price(new BigDecimal("55000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-016")).description("Hạt sen bùi kèm lớp kem mặn").build(),
                    MenuItem.builder().category(doUong).code("MON-017").name("Bia Thủ Công IPA").price(new BigDecimal("69000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-017")).description("Ly 330ml hương hoa bia thơm đậm").build(),
                    MenuItem.builder().category(trangMieng).code("MON-018").name("Chè Khúc Bạch Hạnh Nhân").price(new BigDecimal("45000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-018")).description("Khúc bạch phô mai thanh mát").build(),
                    MenuItem.builder().category(trangMieng).code("MON-019").name("Bánh Flan Caramel Trứng Gà").price(new BigDecimal("35000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-019")).description("Mềm mịn béo thơm").build(),
                    MenuItem.builder().category(combo).code("MON-020").name("Combo Sum Vầy 4 Người").price(new BigDecimal("699000")).imageUrl(DEFAULT_MENU_IMAGES.get("MON-020")).description("1 Lẩu Thái + 1 Gỏi Ngó Sen + 1 Bò Lúc Lắc + 4 Trà Đào").build()
            ));
        }

        // Backfill ảnh cho các món đã tồn tại trong DB nhưng chưa có imageUrl
        List<MenuItem> missingImages = menuItemRepository.findAll().stream()
                .filter(item -> (item.getImageUrl() == null || item.getImageUrl().isBlank())
                        && DEFAULT_MENU_IMAGES.containsKey(item.getCode()))
                .peek(item -> item.setImageUrl(DEFAULT_MENU_IMAGES.get(item.getCode())))
                .toList();
        if (!missingImages.isEmpty()) {
            menuItemRepository.saveAll(missingImages);
        }
    }

    private void seedFloors() {
        if (floorRepository.count() > 0) {
            return;
        }
        floorRepository.saveAll(List.of(
                Floor.builder().code("T1").name("Tầng 1").sortOrder(1).build(),
                Floor.builder().code("T2").name("Tầng 2").sortOrder(2).build(),
                Floor.builder().code("SV").name("Sân vườn").sortOrder(3).build(),
                Floor.builder().code("VIP").name("VIP").sortOrder(4).build()
        ));
    }

    private void seedTables() {
        if (tableRepository.count() == 0) {
            tableRepository.saveAll(List.of(
                    DiningTable.builder().code("101").name("Bàn 01 - Tầng 1").area("Tầng 1").capacity(2).status(TableStatus.AVAILABLE).build(),
                    DiningTable.builder().code("102").name("Bàn 02 - Tầng 1").area("Tầng 1").capacity(4).status(TableStatus.AVAILABLE).build(),
                    DiningTable.builder().code("103").name("Bàn 03 - Tầng 1").area("Tầng 1").capacity(4).status(TableStatus.OCCUPIED).build(),
                    DiningTable.builder().code("104").name("Bàn 04 - Tầng 1").area("Tầng 1").capacity(6).status(TableStatus.AVAILABLE).build(),
                    DiningTable.builder().code("201").name("Bàn 01 - Tầng 2").area("Tầng 2").capacity(4).status(TableStatus.OCCUPIED).build(),
                    DiningTable.builder().code("202").name("Bàn 02 - Tầng 2").area("Tầng 2").capacity(6).status(TableStatus.RESERVED).build(),
                    DiningTable.builder().code("203").name("Bàn 03 - Tầng 2").area("Tầng 2").capacity(8).status(TableStatus.AVAILABLE).build(),
                    DiningTable.builder().code("S01").name("Bàn Sân Vườn 01").area("Sân vườn").capacity(4).status(TableStatus.OCCUPIED).build(),
                    DiningTable.builder().code("S02").name("Bàn Sân Vườn 02").area("Sân vườn").capacity(6).status(TableStatus.AVAILABLE).build(),
                    DiningTable.builder().code("S03").name("Bàn Sân Vườn 03").area("Sân vườn").capacity(8).status(TableStatus.RESERVED).build(),
                    DiningTable.builder().code("V01").name("Phòng VIP Hoa Sen").area("VIP").capacity(10).status(TableStatus.OCCUPIED).build(),
                    DiningTable.builder().code("V02").name("Phòng VIP Hoàng Gia").area("VIP").capacity(16).status(TableStatus.AVAILABLE).build()
            ));
            return;
        }

        // Chuyển các mã bàn dài cũ (BAN-T1-01, BAN-VIP-01...) sang mã ngắn gọn nếu đang tồn tại trong DB
        List<DiningTable> tablesToShorten = tableRepository.findAll().stream()
                .filter(t -> SHORT_TABLE_CODE_MAP.containsKey(t.getCode()))
                .filter(t -> !tableRepository.existsByCodeIgnoreCaseAndDeletedFalse(SHORT_TABLE_CODE_MAP.get(t.getCode())))
                .peek(t -> t.setCode(SHORT_TABLE_CODE_MAP.get(t.getCode())))
                .toList();
        if (!tablesToShorten.isEmpty()) {
            tableRepository.saveAll(tablesToShorten);
        }
    }

    private void seedUsers() {
        String defaultHash = passwordEncoder.encode("123456");
        List<User> defaultUsers = List.of(
                User.builder().username("admin").password(defaultHash).fullName("Nguyễn Chủ Nhà Hàng").role(Role.ADMIN).phone("0901234567").active(true).build(),
                User.builder().username("admin01").password(defaultHash).fullName("Chủ Nhà Hàng 01").role(Role.ADMIN).phone("0901234568").active(true).build(),
                User.builder().username("quanly01").password(defaultHash).fullName("Quản Lý 01").role(Role.MANAGER).phone("0909888778").active(true).build(),
                User.builder().username("bep01").password(defaultHash).fullName("Đầu Bếp 01").role(Role.CHEF).phone("0912345680").active(true).build(),
                User.builder().username("thungan01").password(defaultHash).fullName("Thu Ngân 01").role(Role.CASHIER).phone("0987654323").active(true).build(),
                User.builder().username("phucvu01").password(defaultHash).fullName("Phục Vụ 01").role(Role.WAITER).phone("0933445567").active(true).build(),
                User.builder().username("nhanvien01").password(defaultHash).fullName("Nhân Viên 01").role(Role.STAFF).phone("0944556678").active(true).build(),
                User.builder().username("manager_hoa").password(defaultHash).fullName("Lê Thị Hoa (Quản lý nhà hàng)").role(Role.MANAGER).phone("0909888777").active(true).build(),
                User.builder().username("chef_hung").password(defaultHash).fullName("Trần Văn Hùng (Bếp trưởng)").role(Role.CHEF).phone("0912345678").active(true).build(),
                User.builder().username("chef_minh").password(defaultHash).fullName("Lê Hoàng Minh (Bếp nóng)").role(Role.CHEF).phone("0912345679").active(true).build(),
                User.builder().username("cashier_lan").password(defaultHash).fullName("Phạm Thị Lan (Thu ngân ca sáng)").role(Role.CASHIER).phone("0987654321").active(true).build(),
                User.builder().username("cashier_mai").password(defaultHash).fullName("Đỗ Ngọc Mai (Thu ngân ca tối)").role(Role.CASHIER).phone("0987654322").active(true).build(),
                User.builder().username("waiter_tuan").password(defaultHash).fullName("Phạm Anh Tuấn (Phục vụ)").role(Role.WAITER).phone("0933445566").active(true).build(),
                User.builder().username("staff_linh").password(defaultHash).fullName("Vũ Thùy Linh (Chờ phân quyền)").role(Role.STAFF).phone("0944556677").active(true).build(),
                User.builder().username("staff_nghi").password(defaultHash).fullName("Hoàng Văn Nghỉ (Đã nghỉ việc)").role(Role.CASHIER).phone("0977889900").active(false).build()
        );
        List<User> toSave = defaultUsers.stream()
                .filter(u -> !userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(u.getUsername()))
                .toList();
        if (!toSave.isEmpty()) {
            userRepository.saveAll(toSave);
        }
    }

    private void seedOrdersAndPayments() {
        if (orderRepository.count() > 0) {
            return;
        }
        List<DiningTable> tables = tableRepository.findAll();
        List<MenuItem> menus = menuItemRepository.findAll();
        if (tables.size() < 11 || menus.size() < 10) {
            return;
        }

        // 8 đơn đã PAID (liên kết chặt chẽ sang bảng payments & order_items)
        createSampleOrder("ORD-20261214-0001", tables.get(0).getId(), OrderStatus.PAID,
                List.of(menus.get(0), menus.get(2), menus.get(8)), List.of(1, 2, 2),
                KitchenItemStatus.SERVED, PaymentMethod.CASH, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0002", tables.get(1).getId(), OrderStatus.PAID,
                List.of(menus.get(5), menus.get(6), menus.get(9)), List.of(1, 2, 4),
                KitchenItemStatus.SERVED, PaymentMethod.BANK_TRANSFER, new BigDecimal("50000"));

        createSampleOrder("ORD-20261214-0003", tables.get(3).getId(), OrderStatus.PAID,
                List.of(menus.get(4), menus.get(3), menus.get(8)), List.of(2, 1, 3),
                KitchenItemStatus.SERVED, PaymentMethod.CARD, new BigDecimal("30000"));

        createSampleOrder("ORD-20261214-0004", tables.get(6).getId(), OrderStatus.PAID,
                List.of(menus.get(5), menus.get(0), menus.get(1), menus.get(8)), List.of(2, 2, 2, 6),
                KitchenItemStatus.SERVED, PaymentMethod.BANK_TRANSFER, new BigDecimal("100000"));

        createSampleOrder("ORD-20261214-0005", tables.get(8).getId(), OrderStatus.PAID,
                List.of(menus.get(2), menus.get(9)), List.of(3, 3),
                KitchenItemStatus.SERVED, PaymentMethod.CASH, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0006", tables.get(11).getId(), OrderStatus.PAID,
                List.of(menus.get(5), menus.get(4), menus.get(6), menus.get(8)), List.of(2, 3, 3, 10),
                KitchenItemStatus.SERVED, PaymentMethod.CARD, new BigDecimal("150000"));

        createSampleOrder("ORD-20261214-0007", tables.get(0).getId(), OrderStatus.PAID,
                List.of(menus.get(3), menus.get(8)), List.of(2, 2),
                KitchenItemStatus.SERVED, PaymentMethod.BANK_TRANSFER, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0008", tables.get(1).getId(), OrderStatus.PAID,
                List.of(menus.get(1), menus.get(4), menus.get(9)), List.of(1, 1, 2),
                KitchenItemStatus.SERVED, PaymentMethod.CASH, new BigDecimal("20000"));

        // 4 đơn đang OPEN trên đúng 4 bàn đang OCCUPIED (tables[2], tables[4], tables[7], tables[10])
        createSampleOrder("ORD-20261214-0009", tables.get(2).getId(), OrderStatus.OPEN,
                List.of(menus.get(0), menus.get(2), menus.get(8)), List.of(1, 2, 2),
                KitchenItemStatus.COOKING, null, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0010", tables.get(4).getId(), OrderStatus.OPEN,
                List.of(menus.get(5), menus.get(8)), List.of(1, 4),
                KitchenItemStatus.PENDING, null, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0011", tables.get(7).getId(), OrderStatus.OPEN,
                List.of(menus.get(6), menus.get(1), menus.get(9)), List.of(2, 1, 3),
                KitchenItemStatus.READY, null, BigDecimal.ZERO);

        createSampleOrder("ORD-20261214-0012", tables.get(10).getId(), OrderStatus.OPEN,
                List.of(menus.get(5), menus.get(4), menus.get(0), menus.get(8)), List.of(2, 2, 2, 8),
                KitchenItemStatus.COOKING, null, BigDecimal.ZERO);

        // 1 đơn CANCELLED để test lọc trạng thái hủy
        createSampleOrder("ORD-20261214-0013", tables.get(3).getId(), OrderStatus.CANCELLED,
                List.of(menus.get(2)), List.of(1),
                KitchenItemStatus.PENDING, null, BigDecimal.ZERO);

        log.info("Đã nạp đầy đủ dữ liệu liên kết cho 7 bảng (Categories, MenuItems, Tables, Users, Orders, OrderItems, Payments).");
    }

    private void createSampleOrder(String code,
                                   Long tableId,
                                   OrderStatus status,
                                   List<MenuItem> items,
                                   List<Integer> quantities,
                                   KitchenItemStatus kitchenStatus,
                                   PaymentMethod paymentMethod,
                                   BigDecimal discount) {
        Order order = orderRepository.save(Order.builder()
                .orderCode(code)
                .tableId(tableId)
                .status(status)
                .totalAmount(BigDecimal.ZERO)
                .build());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            MenuItem m = items.get(i);
            int qty = quantities.get(i);
            BigDecimal lineTotal = m.getPrice().multiply(BigDecimal.valueOf(qty));
            subtotal = subtotal.add(lineTotal);

            orderItems.add(OrderItem.builder()
                    .orderId(order.getId())
                    .menuItemId(m.getId())
                    .itemName(m.getName())
                    .unitPrice(m.getPrice())
                    .quantity(qty)
                    .lineTotal(lineTotal)
                    .note(i == 0 ? "Làm nóng giúp bàn" : null)
                    .kitchenStatus(kitchenStatus)
                    .build());
        }
        orderItemRepository.saveAll(orderItems);

        order.setTotalAmount(subtotal);
        orderRepository.save(order);

        if (status == OrderStatus.PAID && paymentMethod != null) {
            BigDecimal vat = subtotal.multiply(BigDecimal.valueOf(8))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal finalAmount = subtotal.add(vat).subtract(discount).max(BigDecimal.ZERO);

            paymentRepository.save(Payment.builder()
                    .orderId(order.getId())
                    .subtotal(subtotal)
                    .vatAmount(vat)
                    .discountAmount(discount)
                    .finalAmount(finalAmount)
                    .method(paymentMethod)
                    .build());
        }
    }
}
