package com.learning.javacore.module5;

import java.util.List;
import java.util.function.Predicate;

/**
 * Bài tập thực hành nhanh Lambda (->) trước khi làm Nấc 5 (Specification).
 * Chạy trực tiếp hàm main() bằng nút Run trong IDE để xem kết quả.
 */
public class LambdaQuickDrill {

    @FunctionalInterface
    interface PriceCalculator {
        int calculate(int price, int quantity);
    }

    static Predicate<Integer> minPriceFilter(int minPrice) {
        return price -> price >= minPrice;
    }

    public static void main(String[] args) {
        System.out.println("=== BÀI 1: Lambda 0 tham số (Runnable) ===");
        Runnable sayHello = () -> System.out.println("Xin chào Java Lambda!");
        sayHello.run();

        System.out.println("\n=== BÀI 2: Lambda 1 tham số (Predicate<Integer>) ===");
        List<Integer> prices = List.of(25000, 55000, 80000, 30000);
        Predicate<Integer> isExpensive = price -> price > 50000;
        // TODO 2: Viết `Predicate<Integer> isExpensive = ...` trả về true nếu price >
        // 50000
        // Sau đó in ra các giá thỏa mãn:
        prices.stream().filter(isExpensive).forEach(System.out::println);

        System.out.println("\n=== BÀI 3: Lambda 2 tham số (@FunctionalInterface tự tạo) ===");
        PriceCalculator total = (price, quantity) -> price * quantity;
        System.out.println("Tổng tiền: " + total.calculate(35000, 3));

        System.out.println("\n=== BÀI 4: Hàm trả về Lambda (giống hệt Specification!) ===");
        // TODO 4: Hoàn thiện hàm `minPriceFilter(int minPrice)` ở bên dưới,
        // rồi test:

        prices.stream().filter(minPriceFilter(50000)).forEach(System.out::println);

    }

    // TODO 4: Viết hàm `static Predicate<Integer> minPriceFilter(int minPrice)`
    // trả về một Lambda `price -> price >= minPrice`
}
