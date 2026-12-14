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
import com.learning.backend.table.entity.TableStatus;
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

/**
 * Tự động nạp bộ dữ liệu Nhà hàng đầy đủ & liên kết chặt chẽ trên cả 7 bảng khi khởi động.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedCategoriesAndMenu();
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
                    MenuItem.builder().category(khaiVi).code("MON-001").name("Gỏi Ngó Sen Tôm Thịt").price(new BigDecimal("95000")).description("Ngó sen giòn kết hợp tôm sú và thịt ba chỉ").build(),
                    MenuItem.builder().category(khaiVi).code("MON-002").name("Chả Giò Hải Sản").price(new BigDecimal("85000")).description("Vỏ giòn rụm, nhân tôm cua thịt băm").build(),
                    MenuItem.builder().category(khaiVi).code("MON-011").name("Súp Cua Tuyết Nhĩ").price(new BigDecimal("65000")).description("Thịt cua tươi nấu nấm tuyết").build(),
                    MenuItem.builder().category(khaiVi).code("MON-012").name("Salad Cá Ngừ Sốt Mè Rang").price(new BigDecimal("79000")).description("Rau củ Đà Lạt trộn sốt mè Nhật").build(),
                    MenuItem.builder().category(monChinh).code("MON-003").name("Phở Bò Tái Nạm Đặc Biệt").price(new BigDecimal("75000")).description("Nước dùng ninh xương 12 tiếng").build(),
                    MenuItem.builder().category(monChinh).code("MON-004").name("Cơm Chiên Dương Châu").price(new BigDecimal("89000")).description("Hạt cơm tơi, tôm, lạp xưởng, trứng gà").build(),
                    MenuItem.builder().category(monChinh).code("MON-005").name("Bò Lúc Lắc Khoai Tây").price(new BigDecimal("165000")).description("Thăn bò Úc áp chảo sốt tiêu đen").build(),
                    MenuItem.builder().category(monChinh).code("MON-013").name("Cá Diêu Hồng Chiên Xù").price(new BigDecimal("215000")).description("Cuốn bánh tráng rau sống mắm nêm").build(),
                    MenuItem.builder().category(monChinh).code("MON-014").name("Gà Đồi Nướng Mật Ong").price(new BigDecimal("285000")).description("Nguyên con kèm xôi chiên phồng").build(),
                    MenuItem.builder().category(lauNuong).code("MON-006").name("Lẩu Thái Tomyum Hải Sản").price(new BigDecimal("329000")).description("Nồi lớn cho 4 người: tôm, mực, nghêu, nấm").build(),
                    MenuItem.builder().category(lauNuong).code("MON-007").name("Ba Chỉ Bò Mỹ Nướng Sốt Mè").price(new BigDecimal("189000")).description("Thái lát mỏng ăn kèm kim chi").build(),
                    MenuItem.builder().category(lauNuong).code("MON-008").name("Cua Cà Mau Hấp Bia").price(new BigDecimal("450000")).status(MenuItemStatus.SOLD_OUT).description("Tạm hết hàng trong ngày").build(),
                    MenuItem.builder().category(lauNuong).code("MON-015").name("Sườn Non Heo Nướng BBQ").price(new BigDecimal("235000")).description("Ướp sốt BBQ hun khói 6 giờ").build(),
                    MenuItem.builder().category(doUong).code("MON-009").name("Trà Đào Cam Sả").price(new BigDecimal("45000")).description("Ly lớn mát lạnh").build(),
                    MenuItem.builder().category(doUong).code("MON-010").name("Nước Ép Dưa Hấu Tươi").price(new BigDecimal("40000")).description("Ép nguyên chất không đường").build(),
                    MenuItem.builder().category(doUong).code("MON-016").name("Trà Sen Vàng Kem Cheese").price(new BigDecimal("55000")).description("Hạt sen bùi kèm lớp kem mặn").build(),
                    MenuItem.builder().category(doUong).code("MON-017").name("Bia Thủ Công IPA").price(new BigDecimal("69000")).description("Ly 330ml hương hoa bia thơm đậm").build(),
                    MenuItem.builder().category(trangMieng).code("MON-018").name("Chè Khúc Bạch Hạnh Nhân").price(new BigDecimal("45000")).description("Khúc bạch phô mai thanh mát").build(),
                    MenuItem.builder().category(trangMieng).code("MON-019").name("Bánh Flan Caramel Trứng Gà").price(new BigDecimal("35000")).description("Mềm mịn béo thơm").build(),
                    MenuItem.builder().category(combo).code("MON-020").name("Combo Sum Vầy 4 Người").price(new BigDecimal("699000")).description("1 Lẩu Thái + 1 Gỏi Ngó Sen + 1 Bò Lúc Lắc + 4 Trà Đào").build()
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
                    MenuItem.builder().category(khaiVi).code("MON-011").name("Súp Cua Tuyết Nhĩ").price(new BigDecimal("65000")).description("Thịt cua tươi nấu nấm tuyết").build(),
                    MenuItem.builder().category(khaiVi).code("MON-012").name("Salad Cá Ngừ Sốt Mè Rang").price(new BigDecimal("79000")).description("Rau củ Đà Lạt trộn sốt mè Nhật").build(),
                    MenuItem.builder().category(monChinh).code("MON-013").name("Cá Diêu Hồng Chiên Xù").price(new BigDecimal("215000")).description("Cuốn bánh tráng rau sống mắm nêm").build(),
                    MenuItem.builder().category(monChinh).code("MON-014").name("Gà Đồi Nướng Mật Ong").price(new BigDecimal("285000")).description("Nguyên con kèm xôi chiên phồng").build(),
                    MenuItem.builder().category(lauNuong).code("MON-015").name("Sườn Non Heo Nướng BBQ").price(new BigDecimal("235000")).description("Ướp sốt BBQ hun khói 6 giờ").build(),
                    MenuItem.builder().category(doUong).code("MON-016").name("Trà Sen Vàng Kem Cheese").price(new BigDecimal("55000")).description("Hạt sen bùi kèm lớp kem mặn").build(),
                    MenuItem.builder().category(doUong).code("MON-017").name("Bia Thủ Công IPA").price(new BigDecimal("69000")).description("Ly 330ml hương hoa bia thơm đậm").build(),
                    MenuItem.builder().category(trangMieng).code("MON-018").name("Chè Khúc Bạch Hạnh Nhân").price(new BigDecimal("45000")).description("Khúc bạch phô mai thanh mát").build(),
                    MenuItem.builder().category(trangMieng).code("MON-019").name("Bánh Flan Caramel Trứng Gà").price(new BigDecimal("35000")).description("Mềm mịn béo thơm").build(),
                    MenuItem.builder().category(combo).code("MON-020").name("Combo Sum Vầy 4 Người").price(new BigDecimal("699000")).description("1 Lẩu Thái + 1 Gỏi Ngó Sen + 1 Bò Lúc Lắc + 4 Trà Đào").build()
            ));
        }
    }

    private void seedTables() {
        if (tableRepository.count() > 0) {
            return;
        }
        tableRepository.saveAll(List.of(
                DiningTable.builder().code("BAN-T1-01").name("Bàn 01 - Tầng 1").area("Tầng 1").capacity(2).status(TableStatus.AVAILABLE).build(),
                DiningTable.builder().code("BAN-T1-02").name("Bàn 02 - Tầng 1").area("Tầng 1").capacity(4).status(TableStatus.AVAILABLE).build(),
                DiningTable.builder().code("BAN-T1-03").name("Bàn 03 - Tầng 1").area("Tầng 1").capacity(4).status(TableStatus.OCCUPIED).build(),
                DiningTable.builder().code("BAN-T1-04").name("Bàn 04 - Tầng 1").area("Tầng 1").capacity(6).status(TableStatus.AVAILABLE).build(),
                DiningTable.builder().code("BAN-T2-01").name("Bàn 01 - Tầng 2").area("Tầng 2").capacity(4).status(TableStatus.OCCUPIED).build(),
                DiningTable.builder().code("BAN-T2-02").name("Bàn 02 - Tầng 2").area("Tầng 2").capacity(6).status(TableStatus.RESERVED).build(),
                DiningTable.builder().code("BAN-T2-03").name("Bàn 03 - Tầng 2").area("Tầng 2").capacity(8).status(TableStatus.AVAILABLE).build(),
                DiningTable.builder().code("BAN-SV-01").name("Bàn Sân Vườn 01").area("Sân vườn").capacity(4).status(TableStatus.OCCUPIED).build(),
                DiningTable.builder().code("BAN-SV-02").name("Bàn Sân Vườn 02").area("Sân vườn").capacity(6).status(TableStatus.AVAILABLE).build(),
                DiningTable.builder().code("BAN-SV-03").name("Bàn Sân Vườn 03").area("Sân vườn").capacity(8).status(TableStatus.RESERVED).build(),
                DiningTable.builder().code("BAN-VIP-01").name("Phòng VIP Hoa Sen").area("VIP").capacity(10).status(TableStatus.OCCUPIED).build(),
                DiningTable.builder().code("BAN-VIP-02").name("Phòng VIP Hoàng Gia").area("VIP").capacity(16).status(TableStatus.AVAILABLE).build()
        ));
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        String defaultHash = passwordEncoder.encode("123456");
        userRepository.saveAll(List.of(
                User.builder().username("admin").password(defaultHash).fullName("Nguyễn Chủ Nhà Hàng").role(Role.ADMIN).phone("0901234567").active(true).build(),
                User.builder().username("manager_hoa").password(defaultHash).fullName("Lê Thị Hoa (Quản lý nhà hàng)").role(Role.MANAGER).phone("0909888777").active(true).build(),
                User.builder().username("chef_hung").password(defaultHash).fullName("Trần Văn Hùng (Bếp trưởng)").role(Role.CHEF).phone("0912345678").active(true).build(),
                User.builder().username("chef_minh").password(defaultHash).fullName("Lê Hoàng Minh (Bếp nóng)").role(Role.CHEF).phone("0912345679").active(true).build(),
                User.builder().username("cashier_lan").password(defaultHash).fullName("Phạm Thị Lan (Thu ngân ca sáng)").role(Role.CASHIER).phone("0987654321").active(true).build(),
                User.builder().username("cashier_mai").password(defaultHash).fullName("Đỗ Ngọc Mai (Thu ngân ca tối)").role(Role.CASHIER).phone("0987654322").active(true).build(),
                User.builder().username("waiter_tuan").password(defaultHash).fullName("Phạm Anh Tuấn (Phục vụ)").role(Role.WAITER).phone("0933445566").active(true).build(),
                User.builder().username("staff_linh").password(defaultHash).fullName("Vũ Thùy Linh (Chờ phân quyền)").role(Role.STAFF).phone("0944556677").active(true).build(),
                User.builder().username("staff_nghi").password(defaultHash).fullName("Hoàng Văn Nghỉ (Đã nghỉ việc)").role(Role.CASHIER).phone("0977889900").active(false).build()
        ));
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
