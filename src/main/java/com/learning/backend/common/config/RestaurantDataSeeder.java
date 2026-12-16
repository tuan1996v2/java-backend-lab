package com.learning.backend.common.config;

import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.auth.service.StaffCodeGenerator;
import com.learning.backend.inventory.entity.Ingredient;
import com.learning.backend.inventory.repository.IngredientRepository;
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
import com.learning.backend.table.entity.TableDeviceAction;
import com.learning.backend.table.entity.TableDeviceLog;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.FloorRepository;
import com.learning.backend.table.repository.TableDeviceLogRepository;
import com.learning.backend.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private final TableDeviceLogRepository tableDeviceLogRepository;
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;
    private final StaffCodeGenerator staffCodeGenerator;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    private record MenuSeed(
            String categoryName,
            String code,
            String name,
            String price,
            String imageUrl,
            MenuItemStatus status,
            String description) {
    }

    private static final String IMG_OPTS = "?w=400&q=80&auto=format&fit=crop";

    private static String img(String photoId) {
        return "https://images.unsplash.com/photo-" + photoId + IMG_OPTS;
    }

    private static final List<MenuSeed> MENU_SEEDS = List.of(
            // 1. Khai vị (5 món)
            new MenuSeed("Khai vị", "MON-001", "Gỏi Ngó Sen Tôm Thịt", "95000", img("1546069901-ba9599a7e63c"), MenuItemStatus.AVAILABLE, "Ngó sen giòn kết hợp tôm sú và thịt ba chỉ"),
            new MenuSeed("Khai vị", "MON-002", "Chả Giò Hải Sản", "85000", img("1544025162-d76694265947"), MenuItemStatus.AVAILABLE, "Vỏ giòn rụm, nhân tôm cua thịt băm"),
            new MenuSeed("Khai vị", "MON-011", "Súp Cua Tuyết Nhĩ", "65000", img("1547592166-23ac45744acd"), MenuItemStatus.AVAILABLE, "Thịt cua tươi nấu nấm tuyết"),
            new MenuSeed("Khai vị", "MON-012", "Salad Cá Ngừ Sốt Mè Rang", "79000", img("1512621776951-a57141f2eefd"), MenuItemStatus.AVAILABLE, "Rau củ Đà Lạt trộn sốt mè Nhật"),
            new MenuSeed("Khai vị", "MON-021", "Gỏi Cuốn Tôm Thịt Bơ", "69000", img("1553621042-f6e147245754"), MenuItemStatus.AVAILABLE, "Bánh tráng cuốn tôm tươi chấm mắm nêm"),

            // 2. Món chính (6 món)
            new MenuSeed("Món chính", "MON-003", "Phở Bò Tái Nạm Đặc Biệt", "75000", img("1582878826629-29b7ad1cdc43"), MenuItemStatus.AVAILABLE, "Nước dùng ninh xương 12 tiếng"),
            new MenuSeed("Món chính", "MON-004", "Cơm Chiên Dương Châu", "89000", img("1603133872878-684f208fb84b"), MenuItemStatus.AVAILABLE, "Hạt cơm tơi, tôm, lạp xưởng, trứng gà"),
            new MenuSeed("Món chính", "MON-005", "Bò Lúc Lắc Khoai Tây", "165000", img("1546833999-b9f581a1996d"), MenuItemStatus.AVAILABLE, "Thăn bò Úc áp chảo sốt tiêu đen"),
            new MenuSeed("Món chính", "MON-013", "Cá Diêu Hồng Chiên Xù", "215000", img("1519708227418-c8fd9a32b7a2"), MenuItemStatus.AVAILABLE, "Cuốn bánh tráng rau sống mắm nêm"),
            new MenuSeed("Món chính", "MON-014", "Gà Đồi Nướng Mật Ong", "285000", img("1598103442097-8b74394b95c6"), MenuItemStatus.AVAILABLE, "Nguyên con kèm xôi chiên phồng"),
            new MenuSeed("Món chính", "MON-022", "Vịt Quay Bắc Kinh Da Giòn", "390000", img("1518492104633-130d0cc84637"), MenuItemStatus.AVAILABLE, "Kèm bánh tráng mỏng và sốt tương đen"),

            // 3. Lẩu & Nướng (6 món)
            new MenuSeed("Lẩu & Nướng", "MON-006", "Lẩu Thái Tomyum Hải Sản", "329000", img("1569718212165-3a8278d5f624"), MenuItemStatus.AVAILABLE, "Nồi lớn cho 4 người: tôm, mực, nghêu, nấm"),
            new MenuSeed("Lẩu & Nướng", "MON-007", "Ba Chỉ Bò Mỹ Nướng Sốt Mè", "189000", img("1555939594-58d7cb561ad1"), MenuItemStatus.AVAILABLE, "Thái lát mỏng ăn kèm kim chi"),
            new MenuSeed("Lẩu & Nướng", "MON-008", "Cua Cà Mau Hấp Bia", "450000", img("1559737558-2f5a35f4523b"), MenuItemStatus.SOLD_OUT, "Tạm hết hàng trong ngày"),
            new MenuSeed("Lẩu & Nướng", "MON-015", "Sườn Non Heo Nướng BBQ", "235000", img("1529193591184-b1d58069ecdd"), MenuItemStatus.AVAILABLE, "Ướp sốt BBQ hun khói 6 giờ"),
            new MenuSeed("Lẩu & Nướng", "MON-023", "Lẩu Riêu Cua Bắp Bò", "349000", img("1547592180-85f173990554"), MenuItemStatus.AVAILABLE, "Nước dùng gạch cua đồng thơm béo"),
            new MenuSeed("Lẩu & Nướng", "MON-024", "Dẻ Sườn Bò Nướng Tảng", "265000", img("1558030006-450675393462"), MenuItemStatus.AVAILABLE, "Nướng than hoa kèm sốt chấm cay"),

            // 4. Đồ uống (6 món)
            new MenuSeed("Đồ uống", "MON-009", "Trà Đào Cam Sả", "45000", img("1556679343-c7306c1976bc"), MenuItemStatus.AVAILABLE, "Ly lớn mát lạnh"),
            new MenuSeed("Đồ uống", "MON-010", "Nước Ép Dưa Hấu Tươi", "40000", img("1563227812-0ea4c22e6cc8"), MenuItemStatus.AVAILABLE, "Ép nguyên chất không đường"),
            new MenuSeed("Đồ uống", "MON-016", "Trà Sen Vàng Kem Cheese", "55000", img("1558857563-b371033873b8"), MenuItemStatus.AVAILABLE, "Hạt sen bùi kèm lớp kem mặn"),
            new MenuSeed("Đồ uống", "MON-017", "Bia Thủ Công IPA", "69000", img("1535958636474-b021ee887b13"), MenuItemStatus.AVAILABLE, "Ly 330ml hương hoa bia thơm đậm"),
            new MenuSeed("Đồ uống", "MON-025", "Cà Phê Sữa Đá Sài Gòn", "35000", img("1509042239860-f550ce710b93"), MenuItemStatus.AVAILABLE, "Pha phin đậm vị cùng sữa đặc"),
            new MenuSeed("Đồ uống", "MON-026", "Sinh Tố Xoài Chanh Dây", "49000", img("1546173159-315724a31696"), MenuItemStatus.AVAILABLE, "Xoài cát Hòa Lộc xay mịn tươi mát"),

            // 5. Tráng miệng (5 món)
            new MenuSeed("Tráng miệng", "MON-018", "Chè Khúc Bạch Hạnh Nhân", "45000", img("1563805042-7684c019e1cb"), MenuItemStatus.AVAILABLE, "Khúc bạch phô mai thanh mát"),
            new MenuSeed("Tráng miệng", "MON-019", "Bánh Flan Caramel Trứng Gà", "35000", img("1528975604071-b4dc52a2d18c"), MenuItemStatus.AVAILABLE, "Mềm mịn béo thơm"),
            new MenuSeed("Tráng miệng", "MON-027", "Tiramisu Ca Cao Ý", "59000", img("1571877227200-a0d98ea607e9"), MenuItemStatus.AVAILABLE, "Cốt bánh mềm thấm vị espresso"),
            new MenuSeed("Tráng miệng", "MON-028", "Kem Gelato Vani Dâu Tươi", "48000", img("1567206563064-6f60f40a2b57"), MenuItemStatus.AVAILABLE, "2 viên kem Ý thủ công ít ngọt"),
            new MenuSeed("Tráng miệng", "MON-029", "Panna Cotta Chanh Leo", "42000", img("1488477181946-6428a0291777"), MenuItemStatus.AVAILABLE, "Kem sữa béo nhẹ phủ sốt chanh leo"),

            // 6. Combo Gia đình (4 món)
            new MenuSeed("Combo Gia đình", "MON-020", "Combo Sum Vầy 4 Người", "699000", img("1504674900247-0877df9cc836"), MenuItemStatus.AVAILABLE, "1 Lẩu Thái + 1 Gỏi Ngó Sen + 1 Bò Lúc Lắc + 4 Trà Đào"),
            new MenuSeed("Combo Gia đình", "MON-030", "Combo Tiệc Nướng 6 Người", "1090000", img("1555939594-58d7cb561ad1"), MenuItemStatus.AVAILABLE, "3 khay thịt nướng + Sườn BBQ + Lẩu + 6 Nước ngọt"),
            new MenuSeed("Combo Gia đình", "MON-031", "Combo Cặp Đôi Lãng Mạn", "459000", img("1544025162-d76694265947"), MenuItemStatus.AVAILABLE, "2 Steak + 1 Salad cá ngừ + 2 Tráng miệng"),
            new MenuSeed("Combo Gia đình", "MON-032", "Combo Đại Tiệc VIP 10 Người", "1290000", img("1517248135467-4c7edcad34c4"), MenuItemStatus.AVAILABLE, "Đầy đủ khai vị, hải sản, lẩu nướng và tráng miệng"),

            // 7. Hải sản tươi sống (5 món)
            new MenuSeed("Hải sản tươi sống", "MON-033", "Tôm Hùm Nướng Phô Mai", "680000", img("1559737558-2f5a35f4523b"), MenuItemStatus.AVAILABLE, "Tôm hùm bông nướng bơ tỏi phô mai"),
            new MenuSeed("Hải sản tươi sống", "MON-034", "Mực Một Nắng Nướng Muối Ớt", "195000", img("1565557623262-b51c2513a641"), MenuItemStatus.AVAILABLE, "Giòn ngọt tự nhiên chấm muối ớt xanh"),
            new MenuSeed("Hải sản tươi sống", "MON-035", "Hàu Sữa Nướng Mỡ Hành", "115000", img("1559737558-2f5a35f4523b"), MenuItemStatus.AVAILABLE, "Đĩa 6 con hàu béo ngậy đậu phộng rang"),
            new MenuSeed("Hải sản tươi sống", "MON-036", "Nghêu Hấp Sả Ớt Thái", "89000", img("1534422298391-e4f8c172dddb"), MenuItemStatus.AVAILABLE, "Nghêu tươi nấu nước sả ớt cay ấm"),
            new MenuSeed("Hải sản tươi sống", "MON-037", "Bề Bề Rang Muối Hồng Kông", "290000", img("1565680018434-b513d5e5fd47"), MenuItemStatus.SOLD_OUT, "Tạm hết nguyên liệu tươi trong ca"),

            // 8. Món Nhật - Sushi (5 món)
            new MenuSeed("Món Nhật - Sushi", "MON-038", "Sashimi Cá Hồi Na Uy", "225000", img("1579871494447-9811cf80d66c"), MenuItemStatus.AVAILABLE, "8 lát cá hồi tươi cắt dày kèm wasabi"),
            new MenuSeed("Món Nhật - Sushi", "MON-039", "Cơm Cuộn Cá Hồi Phủ Bơ", "135000", img("1553621042-f6e147245754"), MenuItemStatus.AVAILABLE, "8 miếng maki cá hồi, bơ sáp và trứng cua"),
            new MenuSeed("Món Nhật - Sushi", "MON-040", "Mì Ramen Tonkotsu Trứng Lòng Đào", "119000", img("1569718212165-3a8278d5f624"), MenuItemStatus.AVAILABLE, "Nước dùng hầm xương heo 18 giờ"),
            new MenuSeed("Món Nhật - Sushi", "MON-041", "Takoyaki Bạch Tuộc Nhật", "75000", img("1511690743698-d9d85f2fbf38"), MenuItemStatus.AVAILABLE, "6 viên bánh bạch tuộc phủ cá bào"),
            new MenuSeed("Món Nhật - Sushi", "MON-042", "Lươn Nhật Nướng Sốt Teriyaki", "245000", img("1580822184713-fc5400e7fe10"), MenuItemStatus.AVAILABLE, "Cơm nóng kèm lươn nướng thơm mềm"),

            // 9. Món Âu - Steak & Pasta (5 món)
            new MenuSeed("Món Âu - Steak & Pasta", "MON-043", "Bít Tết Thăn Nội Bò Úc", "315000", img("1546833999-b9f581a1996d"), MenuItemStatus.AVAILABLE, "250g bò Úc nướng medium rare sốt rượu vang"),
            new MenuSeed("Món Âu - Steak & Pasta", "MON-044", "Mì Ý Sốt Kem Nấm Truffle", "145000", img("1473093295043-cdd812d0e601"), MenuItemStatus.AVAILABLE, "Spaghetti sốt kem béo cùng thịt xông khói"),
            new MenuSeed("Món Âu - Steak & Pasta", "MON-045", "Pizza Hải Sản Phô Mai Kéo Sợi", "185000", img("1513104890138-7c749659a591"), MenuItemStatus.AVAILABLE, "Đế mỏng giòn nướng lò củi size M"),
            new MenuSeed("Món Âu - Steak & Pasta", "MON-046", "Cá Hồi Áp Chảo Sốt Chanh Bơ", "255000", img("1519708227418-c8fd9a32b7a2"), MenuItemStatus.AVAILABLE, "Kèm măng tây xanh và khoai nghiền"),
            new MenuSeed("Món Âu - Steak & Pasta", "MON-047", "Sườn Cừu Nướng Thảo Mộc", "365000", img("1544025162-d76694265947"), MenuItemStatus.SOLD_OUT, "Tạm hết hàng"),

            // 10. Cơm & Mì (5 món)
            new MenuSeed("Cơm & Mì", "MON-048", "Cơm Tấm Sườn Bì Chả Đặc Biệt", "68000", img("1512058564366-18510be2db19"), MenuItemStatus.AVAILABLE, "Sườn nướng mật ong ăn kèm mỡ hành"),
            new MenuSeed("Cơm & Mì", "MON-049", "Cơm Niêu Cá Kho Tộ", "98000", img("1504674900247-0877df9cc836"), MenuItemStatus.AVAILABLE, "Cơm niêu cháy giòn cùng cá bống kho tiêu"),
            new MenuSeed("Cơm & Mì", "MON-050", "Mì Xào Bò Giòn Rau Cải", "85000", img("1585032226651-759b368d7246"), MenuItemStatus.AVAILABLE, "Mì trứng xào lửa lớn đậm đà"),
            new MenuSeed("Cơm & Mì", "MON-051", "Bún Bò Huế Giò Heo", "72000", img("1582878826629-29b7ad1cdc43"), MenuItemStatus.AVAILABLE, "Tô đầy đủ chả cua, nạm bò và giò heo"),
            new MenuSeed("Cơm & Mì", "MON-052", "Hủ Tiếu Nam Vang Khô", "69000", img("1555126634-323283e090fa"), MenuItemStatus.AVAILABLE, "Tôm tươi, thịt băm, trứng cút và nước lèo riêng"),

            // 11. Món Chay thanh đạm (4 món)
            new MenuSeed("Món Chay thanh đạm", "MON-053", "Đậu Hũ Non Sốt Nấm Đông Cô", "65000", img("1546069901-ba9599a7e63c"), MenuItemStatus.AVAILABLE, "Đậu hũ lụa mềm thanh mát"),
            new MenuSeed("Món Chay thanh đạm", "MON-054", "Cơm Chiên Hạt Sen Lá Dứa Chay", "79000", img("1603133872878-684f208fb84b"), MenuItemStatus.AVAILABLE, "Hạt sen bùi kết hợp rau củ thập cẩm"),
            new MenuSeed("Món Chay thanh đạm", "MON-055", "Lẩu Nấm Thiên Nhiên Chay", "249000", img("1547592180-85f173990554"), MenuItemStatus.AVAILABLE, "Nước dùng rau củ ngọt thanh cùng 6 loại nấm"),
            new MenuSeed("Món Chay thanh đạm", "MON-056", "Salad Bơ Quinoa Dầu Giấm", "85000", img("1512621776951-a57141f2eefd"), MenuItemStatus.AVAILABLE, "Món chay ít calo giàu dinh dưỡng"),

            // 12. Ăn vặt & Nhậu (4 món)
            new MenuSeed("Ăn vặt & Nhậu", "MON-057", "Khoai Tây Chiên Phô Mai Lắc", "45000", img("1573080496219-bb080dd4f877"), MenuItemStatus.AVAILABLE, "Giòn rụm kèm tương cà và sốt mayonnaise"),
            new MenuSeed("Ăn vặt & Nhậu", "MON-058", "Chân Gà Sả Tắc Ngâm Chua Cay", "79000", img("1598103442097-8b74394b95c6"), MenuItemStatus.AVAILABLE, "Giòn sần sật thấm vị tắc ớt"),
            new MenuSeed("Ăn vặt & Nhậu", "MON-059", "Khô Mực Nướng Cồn Bến Tre", "149000", img("1529193591184-b1d58069ecdd"), MenuItemStatus.AVAILABLE, "Mực khô loại 1 nướng thơm chấm tương ớt"),
            new MenuSeed("Ăn vặt & Nhậu", "MON-060", "Đậu Phộng Rang Tỏi Ớt", "25000", img("1540189549336-e6e99c3679fe"), MenuItemStatus.AVAILABLE, "Món nhâm nhi khai vị giòn cay")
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
        seedUsers();
        seedTables();
        bindSampleDevicesToOccupiedTables();
        seedOrdersAndPayments();
        seedIngredients();
    }

    private void seedCategoriesAndMenu() {
        List<String> categoryNames = List.of(
                "Khai vị",
                "Món chính",
                "Lẩu & Nướng",
                "Đồ uống",
                "Tráng miệng",
                "Combo Gia đình",
                "Hải sản tươi sống",
                "Món Nhật - Sushi",
                "Món Âu - Steak & Pasta",
                "Cơm & Mì",
                "Món Chay thanh đạm",
                "Ăn vặt & Nhậu"
        );

        Map<String, Category> categoryMap = new HashMap<>();
        categoryRepository.findAll().forEach(c -> categoryMap.putIfAbsent(c.getName().trim().toLowerCase(), c));

        for (int i = 0; i < categoryNames.size(); i++) {
            String catName = categoryNames.get(i);
            String key = catName.toLowerCase();
            if (!categoryMap.containsKey(key)) {
                Category created = categoryRepository.save(Category.builder()
                        .name(catName)
                        .sortOrder(i + 1)
                        .build());
                categoryMap.put(key, created);
            }
        }

        Map<String, MenuItem> existingByCode = menuItemRepository.findAll().stream()
                .collect(Collectors.toMap(
                        item -> item.getCode().trim().toUpperCase(),
                        Function.identity(),
                        (first, second) -> first));

        List<MenuItem> toSave = new ArrayList<>();
        for (MenuSeed seed : MENU_SEEDS) {
            MenuItem existing = existingByCode.get(seed.code());
            if (existing != null) {
                if (existing.getImageUrl() == null || existing.getImageUrl().isBlank()) {
                    existing.setImageUrl(seed.imageUrl());
                    toSave.add(existing);
                }
                continue;
            }
            Category category = categoryMap.get(seed.categoryName().toLowerCase());
            if (category == null) {
                continue;
            }
            toSave.add(MenuItem.builder()
                    .category(category)
                    .code(seed.code())
                    .name(seed.name())
                    .price(new BigDecimal(seed.price()))
                    .imageUrl(seed.imageUrl())
                    .status(seed.status())
                    .description(seed.description())
                    .build());
        }
        if (!toSave.isEmpty()) {
            menuItemRepository.saveAll(toSave);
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

    private void bindSampleDevicesToOccupiedTables() {
        User manager = userRepository.findByUsernameAndDeletedFalse("quanly01")
                .or(() -> userRepository.findByUsernameAndDeletedFalse("admin01"))
                .orElse(null);

        List<DiningTable> occupiedWithoutDevice = tableRepository.findAll().stream()
                .filter(t -> !t.isDeleted() && t.getStatus() == TableStatus.OCCUPIED)
                .filter(t -> t.getBoundDeviceId() == null || t.getBoundDeviceId().isBlank())
                .toList();

        if (occupiedWithoutDevice.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (DiningTable table : occupiedWithoutDevice) {
            String deviceId = "IPAD-" + table.getCode();
            if (tableRepository.findByBoundDeviceIdAndDeletedFalse(deviceId).isPresent()) {
                continue;
            }
            String deviceName = "iPad Bàn " + table.getCode();
            table.setBoundDeviceId(deviceId);
            table.setBoundDeviceName(deviceName);
            table.setDeviceToken(UUID.randomUUID().toString());
            table.setBoundByUserId(manager != null ? manager.getId() : null);
            table.setBoundByName(manager != null ? manager.getFullName() : "Quản Lý 01");
            table.setBoundAt(now);
            tableRepository.save(table);

            tableDeviceLogRepository.save(TableDeviceLog.builder()
                    .tableId(table.getId())
                    .tableCode(table.getCode())
                    .action(TableDeviceAction.BIND)
                    .deviceId(deviceId)
                    .deviceName(deviceName)
                    .actorUserId(manager != null ? manager.getId() : null)
                    .actorUsername(manager != null ? manager.getUsername() : "quanly01")
                    .actorName(manager != null ? manager.getFullName() : "Quản Lý 01")
                    .actorStaffCode(manager != null ? manager.getStaffCode() : "200001")
                    .note("Tự động gắn thiết bị mẫu cho bàn đang hoạt động")
                    .build());
        }
    }

    private void seedUsers() {
        String defaultHash = passwordEncoder.encode("123456");
        List<User> defaultUsers = List.of(
                User.builder().username("admin").password(defaultHash).fullName("Nguyễn Chủ Nhà Hàng").role(Role.ADMIN).phone("0901234567").staffCode("100000").active(true).build(),
                User.builder().username("admin01").password(defaultHash).fullName("Chủ Nhà Hàng 01").role(Role.ADMIN).phone("0901234568").staffCode("100001").active(true).build(),
                User.builder().username("quanly01").password(defaultHash).fullName("Quản Lý 01").role(Role.MANAGER).phone("0909888778").staffCode("200001").active(true).build(),
                User.builder().username("phucvu01").password(defaultHash).fullName("Phục Vụ 01").role(Role.WAITER).phone("0933445567").staffCode("300001").active(true).build(),
                User.builder().username("thungan01").password(defaultHash).fullName("Thu Ngân 01").role(Role.CASHIER).phone("0987654323").staffCode("400001").active(true).build(),
                User.builder().username("bep01").password(defaultHash).fullName("Đầu Bếp 01").role(Role.CHEF).phone("0912345680").staffCode("500001").active(true).build(),
                User.builder().username("nhanvien01").password(defaultHash).fullName("Nhân Viên 01").role(Role.STAFF).phone("0944556678").staffCode("600001").active(true).build(),
                User.builder().username("manager_hoa").password(defaultHash).fullName("Lê Thị Hoa (Quản lý nhà hàng)").role(Role.MANAGER).phone("0909888777").staffCode("200002").active(true).build(),
                User.builder().username("chef_hung").password(defaultHash).fullName("Trần Văn Hùng (Bếp trưởng)").role(Role.CHEF).phone("0912345678").staffCode("500002").active(true).build(),
                User.builder().username("chef_minh").password(defaultHash).fullName("Lê Hoàng Minh (Bếp nóng)").role(Role.CHEF).phone("0912345679").staffCode("500003").active(true).build(),
                User.builder().username("cashier_lan").password(defaultHash).fullName("Phạm Thị Lan (Thu ngân ca sáng)").role(Role.CASHIER).phone("0987654321").staffCode("400002").active(true).build(),
                User.builder().username("cashier_mai").password(defaultHash).fullName("Đỗ Ngọc Mai (Thu ngân ca tối)").role(Role.CASHIER).phone("0987654322").staffCode("400003").active(true).build(),
                User.builder().username("waiter_tuan").password(defaultHash).fullName("Phạm Anh Tuấn (Phục vụ)").role(Role.WAITER).phone("0933445566").staffCode("300002").active(true).build(),
                User.builder().username("staff_linh").password(defaultHash).fullName("Vũ Thùy Linh (Chờ phân quyền)").role(Role.STAFF).phone("0944556677").staffCode("600002").active(true).build(),
                User.builder().username("staff_nghi").password(defaultHash).fullName("Hoàng Văn Nghỉ (Đã nghỉ việc)").role(Role.CASHIER).phone("0977889900").staffCode("400004").active(false).build()
        );
        Map<String, String> defaultCodes = defaultUsers.stream()
                .collect(Collectors.toMap(User::getUsername, User::getStaffCode));

        List<User> toSave = new ArrayList<>();
        defaultUsers.stream()
                .filter(u -> !userRepository.existsByUsernameIgnoreCaseAndDeletedFalse(u.getUsername()))
                .forEach(toSave::add);
        if (!toSave.isEmpty()) {
            userRepository.saveAll(toSave);
        }

        // Backfill mã nhân viên 6 số cho các tài khoản cũ chưa có staffCode
        userRepository.findAll().stream()
                .filter(u -> u.getStaffCode() == null || u.getStaffCode().isBlank())
                .forEach(u -> {
                    String preferred = defaultCodes.get(u.getUsername());
                    String code = (preferred != null && !userRepository.existsByStaffCode(preferred))
                            ? preferred
                            : staffCodeGenerator.generateUniqueStaffCode();
                    u.setStaffCode(code);
                    userRepository.saveAndFlush(u);
                });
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

    private void seedIngredients() {
        if (ingredientRepository.count() > 0) {
            return;
        }
        ingredientRepository.saveAll(List.of(
                Ingredient.builder().code("NL-001").name("Thịt thăn bò Úc").unit("kg").quantity(new BigDecimal("18.50")).minThreshold(new BigDecimal("5.00")).costPrice(new BigDecimal("280000")).build(),
                Ingredient.builder().code("NL-002").name("Tôm sú tươi").unit("kg").quantity(new BigDecimal("12.00")).minThreshold(new BigDecimal("4.00")).costPrice(new BigDecimal("260000")).build(),
                Ingredient.builder().code("NL-003").name("Cá hồi Na Uy fillet").unit("kg").quantity(new BigDecimal("3.20")).minThreshold(new BigDecimal("4.00")).costPrice(new BigDecimal("450000")).build(),
                Ingredient.builder().code("NL-004").name("Cua Cà Mau").unit("kg").quantity(new BigDecimal("0.00")).minThreshold(new BigDecimal("3.00")).costPrice(new BigDecimal("380000")).build(),
                Ingredient.builder().code("NL-005").name("Bánh phở tươi").unit("kg").quantity(new BigDecimal("25.00")).minThreshold(new BigDecimal("8.00")).costPrice(new BigDecimal("22000")).build(),
                Ingredient.builder().code("NL-006").name("Gạo ST25").unit("kg").quantity(new BigDecimal("50.00")).minThreshold(new BigDecimal("15.00")).costPrice(new BigDecimal("32000")).build(),
                Ingredient.builder().code("NL-007").name("Trà đào đóng hộp").unit("hộp").quantity(new BigDecimal("24.00")).minThreshold(new BigDecimal("6.00")).costPrice(new BigDecimal("45000")).build(),
                Ingredient.builder().code("NL-008").name("Bia thủ công IPA").unit("chai").quantity(new BigDecimal("48.00")).minThreshold(new BigDecimal("12.00")).costPrice(new BigDecimal("35000")).build()
        ));
    }
}
