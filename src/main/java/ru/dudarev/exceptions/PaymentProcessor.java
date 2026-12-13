package ru.dudarev.exceptions;

public class PaymentProcessor {

    public PaymentResult processOrder(Order order) {
        PaymentResult result = new PaymentResult();

        try {
            try {
                checkProductAvailable(order);
            } catch (ProductNotFoundException e) {
                result.setSuccess(false);
                result.setMessage("Товар не найден: " + e.getMessage());
                return result;
            }

            try {
                processPayment(order);
            } catch (PaymentException e) {
                result.setSuccess(false);
                result.setMessage("Ошибка оплаты: " + e.getMessage());
                return result;
            }

            try {
                updateInventory(order);
            } catch (InventoryException e) {
                result.addWarning("Инвентарь не обновлен: " + e.getMessage());
            }

            try {
                sendReceipt(order);
            } catch (ReceiptException e) {
                result.addWarning("Чек не отправлен: " + e.getMessage());
            }

            result.setSuccess(true);
            result.setMessage("Заказ успешно обработан");

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Системная ошибка: " + e.getMessage());
        }

        return result;
    }

    private void checkProductAvailable(Order order)
            throws ProductNotFoundException {

        if (order == null || order.getProductId() == null || order.getProductId().isBlank()) {
            throw new ProductNotFoundException("Не указан товар");
        }

        if (order.getProductId().equals("invalid_product")) {
            throw new ProductNotFoundException(
                    "Товар с таким идентификатором отсутствует"
            );
        }

        System.out.println("Товар найден: " + order.getProductId());
    }

    private void processPayment(Order order)
            throws PaymentException {

        if (order.getAmount() <= 0) {
            throw new PaymentException("Некорректная сумма оплаты");
        }

        if (order.getAmount() > 1000) {
            throw new PaymentException(
                    "Превышен допустимый лимит оплаты"
            );
        }

        System.out.println("Оплата успешно выполнена: "
                + order.getAmount());
    }

    private void updateInventory(Order order)
            throws InventoryException {

        if (order.getProductId().equals("out-of-stock")) {
            throw new InventoryException(
                    "Не удалось обновить остатки товара на складе"
            );
        }

        System.out.println("Инвентарь успешно обновлен");
    }

    private void sendReceipt(Order order)
            throws ReceiptException {

        if (order.getProductId().equals("receipt-error")) {
            throw new ReceiptException(
                    "Сервис отправки чеков временно недоступен"
            );
        }

        System.out.println("Чек успешно отправлен");
    }
}
