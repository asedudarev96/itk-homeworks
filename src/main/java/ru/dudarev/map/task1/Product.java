package ru.dudarev.map.task1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class Product {

    private final String productId;
    private final String name;
    private final String category;
    private final String supplier;

    private BigDecimal price;
    private int quantity;
    private LocalDate expirationDate;
    private BigDecimal discountPercentage;

    public Product(
            String productId,
            String name,
            String category,
            double price,
            int quantity,
            LocalDate expirationDate,
            String supplier
    ) {
        this(
                productId,
                name,
                category,
                BigDecimal.valueOf(price),
                quantity,
                expirationDate,
                supplier
        );
    }

    public Product(
            String productId,
            String name,
            String category,
            BigDecimal price,
            int quantity,
            LocalDate expirationDate,
            String supplier
    ) {
        this.productId = validateText(productId, "ID товара");
        this.name = validateText(name, "Название товара");
        this.category = validateText(category, "Категория");
        this.supplier = validateText(supplier, "Поставщик");

        setPrice(price);
        setQuantity(quantity);
        setExpirationDate(expirationDate);

        this.discountPercentage = BigDecimal.ZERO.setScale(2);
    }

    private static String validateText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " не должно быть null");

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не должно быть пустым");
        }

        return trimmed;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getSupplier() {
        return supplier;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setPrice(BigDecimal price) {
        Objects.requireNonNull(price, "Цена не должна быть null");

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }

        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public void setPrice(double price) {
        setPrice(BigDecimal.valueOf(price));
    }

    void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Количество не может быть отрицательным"
            );
        }

        this.quantity = quantity;
    }

    void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        Objects.requireNonNull(discountPercentage, "Процент скидки не должен быть null");

        if (discountPercentage.compareTo(BigDecimal.ZERO) < 0 || discountPercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Скидка должна находиться в диапазоне от 0 до 100%");
        }

        this.discountPercentage = discountPercentage.setScale(2, RoundingMode.HALF_UP);
    }

    public void setDiscountPercentage(double discountPercentage) {
        setDiscountPercentage(BigDecimal.valueOf(discountPercentage));
    }

    public BigDecimal getDiscountedPrice() {
        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(discountPercentage.movePointLeft(2));

        return price.multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getInventoryValue() {
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getDiscountedInventoryValue() {
        return getDiscountedPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", expirationDate=" + expirationDate +
                ", supplier='" + supplier + '\'' +
                ", discountPercentage=" + discountPercentage +
                '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Product product)) {
            return false;
        }

        return productId.equals(product.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }
}
