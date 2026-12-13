package ru.dudarev.orderedcollections.task1;

import java.util.Objects;

public class Product {

    private final String name;
    private double price;
    private int quantity;

    public Product(String name, double price, int quantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название товара не должно быть пустым");
        }

        validatePrice(price);
        validateQuantity(quantity);

        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setPrice(double price) {
        validatePrice(price);
        this.price = price;
    }

    public void setQuantity(int quantity) {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    private void validatePrice(double price) {
        if (price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Цена должна быть неотрицательной и конечной");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Количество не должно быть отрицательным");
        }
    }

    public Product copy() {
        return new Product(name, price, quantity);
    }

    @Override
    public String toString() {
        return String.format(
                "Товар: %s, Цена: %.2f, Количество: %d",
                name,
                price,
                quantity
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Product product = (Product) obj;

        return name.equals(product.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
