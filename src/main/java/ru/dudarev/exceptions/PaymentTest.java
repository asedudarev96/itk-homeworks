package ru.dudarev.exceptions;

public class PaymentTest {

    public static void main(String[] args) {

        PaymentProcessor processor = new PaymentProcessor();

        testScenario(
                processor,
                "Успешный заказ",
                new Order("product123", 100.0)
        );

        testScenario(
                processor,
                "Товар не найден",
                new Order("invalid_product", 50.0)
        );

        testScenario(
                processor,
                "Ошибка оплаты",
                new Order("product123", 1500.0)
        );

        testScenario(
                processor,
                "Проблемы на складе",
                new Order("out-of-stock", 75.0)
        );

        testScenario(
                processor,
                "Ошибка отправки чека",
                new Order("receipt-error", 100.0)
        );
    }

    private static void testScenario(
            PaymentProcessor processor,
            String scenarioName,
            Order order
    ) {
        System.out.println("\n=== " + scenarioName + " ===");

        PaymentResult result = processor.processOrder(order);

        System.out.println(result.getMessage());

        if (!result.getWarnings().isEmpty()) {
            result.getWarnings().forEach(System.out::println);
        }

        System.out.println("Статус заказа: "
                + (result.isSuccess() ? "Успешно" : "Ошибка"));
    }
}

