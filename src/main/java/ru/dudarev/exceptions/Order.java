package ru.dudarev.exceptions;

public class Order {

    private final String productId;
    private final double amount;

    public Order(String productId, double amount) {
        this.productId = productId;
        this.amount = amount;
    }

    public String getProductId() {
        return productId;
    }

    public double getAmount() {
        return amount;
    }
}
