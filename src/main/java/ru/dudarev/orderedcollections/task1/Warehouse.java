package ru.dudarev.orderedcollections.task1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class Warehouse {

    private final ArrayList<Product> products;

    public Warehouse() {
        this.products = new ArrayList<>();
    }

    public Warehouse(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная емкость не должна быть отрицательной");
        }

        this.products = new ArrayList<>(initialCapacity);
    }

    public Warehouse(ArrayList<Product> initialProducts) {
        if (initialProducts == null) {
            throw new IllegalArgumentException("Список товаров не должен быть null");
        }

        if (initialProducts.contains(null)) {
           throw new IllegalArgumentException("Список не должен содержать null");
        }

        this.products = new ArrayList<>(initialProducts);
    }

    public void addProduct(Product product) {
        validateProduct(product);
        products.add(product);
    }

    public void addProduct(int index, Product product) {
        validateProduct(product);
        products.add(index, product);
    }

    public void addAllProducts(ArrayList<Product> newProducts) {
        if (newProducts == null) {
            throw new IllegalArgumentException("Список товаров не должен быть null");
        }

        if (newProducts.contains(null)) {
            throw new IllegalArgumentException("Список не должен содержать null");
        }

        products.addAll(newProducts);
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не должен быть null");
        }
    }

    public boolean removeProductByName(String productName) {
        if (productName == null || productName.isBlank()) {
            return false;
        }

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getName().equals(productName)) {
                products.remove(i);
                return true;
            }
        }

        return false;
    }

    public Product removeProductByIndex(int index) {
        return products.remove(index);
    }

    public void clearWarehouse() {
        products.clear();
    }

    public Product findProductByName(String productName) {
        if (productName == null || productName.isBlank()) {
            return null;
        }

        for (Product product : products) {
            if (product.getName().equals(productName)) {
                return product;
            }
        }

        return null;
    }

    public Product getProduct(int index) {
        return products.get(index);
    }

    public boolean containsProduct(String productName) {
        return findProductByName(productName) != null;
    }

    public int getTotalProductCount() {
        return products.size();
    }

    public long getTotalQuantity() {
        long total = 0;

        for (Product product : products) {
            total += product.getQuantity();
        }

        return total;
    }

    public boolean updateProductPrice(String productName, double newPrice) {
        validatePrice(newPrice);

        Product product = findProductByName(productName);

        if (product == null) {
            return false;
        }

        product.setPrice(newPrice);

        return true;
    }

    public boolean updateProductQuantity(String productName, int newQuantity) {
        validateQuantity(newQuantity);

        Product product = findProductByName(productName);

        if (product == null) {
            return false;
        }

        product.setQuantity(newQuantity);

        return true;
    }


    public ArrayList<Product> getLowStockProducts(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Порог количества не должен быть отрицательным");
        }

        ArrayList<Product> result = new ArrayList<>();

        for (Product product : products) {
            if (product.getQuantity() < threshold) {
                result.add(product);
            }
        }

        return result;
    }

    public ArrayList<Product> getProductsInPriceRange(double minPrice, double maxPrice) {
        validatePriceRange(minPrice, maxPrice);

        ArrayList<Product> result = new ArrayList<>();

        for (Product product : products) {
            if (product.getPrice() >= minPrice && product.getPrice() <= maxPrice) {
                result.add(product);
            }
        }

        return result;
    }

    public Warehouse copyWarehouse() {
        ArrayList<Product> copiedProducts = new ArrayList<>();

        for (Product product : products) {
            copiedProducts.add(product.copy());
        }

        return new Warehouse(copiedProducts);
    }

    public String[] getProductNames() {
        String[] names = new String[products.size()];

        for (int i = 0; i < products.size(); i++) {
            names[i] = products.get(i).getName();
        }

        return names;
    }

    public String getInventoryList() {
        if (products.isEmpty()) {
            return "Склад пуст";
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < products.size(); i++) {
            result.append(i + 1)
                    .append(". ")
                    .append(products.get(i))
                    .append(System.lineSeparator());
        }

        return result.toString();
    }

    public void sortProductsByPrice() {
        products.sort(Comparator.comparingDouble(Product::getPrice)
        );
    }

    public Product getMostExpensiveProduct() {
        if (products.isEmpty()) {
            return null;
        }

        Product mostExpensive = products.get(0);

        for (Product product : products) {
            if (product.getPrice() > mostExpensive.getPrice()) {
                mostExpensive = product;
            }
        }

        return mostExpensive;
    }


    public Product getCheapestProduct() {
        if (products.isEmpty()) {
            return null;
        }

        Product cheapest = products.get(0);

        for (Product product : products) {
            if (product.getPrice() < cheapest.getPrice()) {
                cheapest = product;
            }
        }

        return cheapest;
    }

    public double getTotalInventoryValue() {
        double total = 0;

        for (Product product : products) {
            total += product.getPrice() * product.getQuantity();
        }

        if (!Double.isFinite(total)) {
            throw new ArithmeticException("Общая стоимость склада выходит за допустимый диапазон");
        }

        return total;
    }

    public ArrayList<Product> filterProducts(double minPrice, double maxPrice, int minQuantity) {
        validatePriceRange(minPrice, maxPrice);
        validateQuantity(minQuantity);

        ArrayList<Product> result = new ArrayList<>();

        for (Product product : products) {
            if (product.getPrice() >= minPrice && product.getPrice() <= maxPrice && product.getQuantity() >= minQuantity){

                result.add(product);
            }
        }

        return result;
    }

    public boolean applyDiscount(
            String productName,
            double discountPercent
    ) {
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Скидка должна быть от 0 до 100 процентов");
        }

        Product product = findProductByName(productName);

        if (product == null) {
            return false;
        }

        double discountedPrice = product.getPrice() * (1 - discountPercent / 100);

        product.setPrice(discountedPrice);

        return true;
    }

    public int getWarehouseSize() {
        return products.size();
    }

    private void validatePriceRange(
            double minPrice,
            double maxPrice
    ) {
        if (!Double.isFinite(minPrice)
                || !Double.isFinite(maxPrice)
                || minPrice < 0
                || maxPrice < minPrice) {
            throw new IllegalArgumentException("Некорректный ценовой диапазон");
        }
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

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" СИСТЕМА УПРАВЛЕНИЯ СКЛАДОМ");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ СКЛАДОВ");

        Warehouse warehouse = new Warehouse();

        Warehouse warehouseWithCapacity = new Warehouse(20);

        ArrayList<Product> initialProducts = new ArrayList<>();

        initialProducts.add(new Product("Монитор", 25000, 10));
        initialProducts.add(new Product("Клавиатура", 3500, 25));

        Warehouse warehouseFromCollection = new Warehouse(initialProducts);

        System.out.println("Пустой склад: " + warehouse.getTotalProductCount());

        System.out.println("Склад с начальной емкостью: " + warehouseWithCapacity.getTotalProductCount());

        System.out.println("Склад из коллекции: " + warehouseFromCollection.getTotalProductCount() + " товара");

        System.out.println("\n2. ДОБАВЛЕНИЕ ТОВАРОВ");

        Product laptop = new Product("Ноутбук", 85000, 5);
        Product mouse = new Product("Мышь", 1500, 40);
        Product keyboard = new Product("Клавиатура", 3500, 25);
        Product headphones = new Product("Наушники", 7000, 8);
        Product phone = new Product("Телефон", 60000, 12);
        Product monitor = new Product("Монитор", 25000, 10);

        warehouse.addProduct(laptop);
        warehouse.addProduct(mouse);

        System.out.println("Добавлены ноутбук и мышь");

        warehouse.addProduct(1, keyboard);

        System.out.println("Клавиатура добавлена на позицию 1");

        ArrayList<Product> additionalProducts = new ArrayList<>(Arrays.asList(headphones, phone, monitor));

        warehouse.addAllProducts(additionalProducts);

        System.out.println("Добавлены дополнительные товары");

        System.out.println(warehouse.getInventoryList());


        System.out.println("\n3. УДАЛЕНИЕ ТОВАРОВ");

        System.out.println("Удаление мыши: " + warehouse.removeProductByName("Мышь"));

        Product removedProduct = warehouse.removeProductByIndex(0);

        System.out.println("Удален товар по индексу 0: " + removedProduct);

        System.out.println("Количество товаров после удаления: " + warehouse.getTotalProductCount());


        System.out.println("\n4. ПОИСК И ПОЛУЧЕНИЕ ТОВАРОВ");

        System.out.println("Найден товар: " + warehouse.findProductByName("Телефон"));

        System.out.println("Товар на позиции 0: " + warehouse.getProduct(0));

        System.out.println("Есть ли ноутбук: " + warehouse.containsProduct("Ноутбук"));

        System.out.println("Есть ли планшет: " + warehouse.containsProduct("Планшет"));

        System.out.println("Всего записей о товарах: " + warehouse.getTotalProductCount());

        System.out.println("Всего физических единиц: " + warehouse.getTotalQuantity());

        System.out.println("\n5. МОДИФИКАЦИЯ ТОВАРОВ");

        System.out.println("Изменение цены телефона: "
                + warehouse.updateProductPrice("Телефон", 55000));

        System.out.println("Изменение количества телефона: "
                + warehouse.updateProductQuantity("Телефон", 20));

        System.out.println("Телефон после изменений: "
                + warehouse.findProductByName("Телефон"));

        System.out.println("Изменение несуществующего товара: "
                + warehouse.updateProductPrice("Планшет", 30000));


        System.out.println("\n6. РАБОТА С ПОДМНОЖЕСТВАМИ");

        System.out.println("Товары с количеством меньше 10:");

        for (Product product : warehouse.getLowStockProducts(10)) {
            System.out.println(product);
        }

        System.out.println("\nТовары стоимостью от 5000 до 60000:");

        for (Product product : warehouse.getProductsInPriceRange(5000, 60000)) {
            System.out.println(product);
        }


        System.out.println("\n7. КОПИРОВАНИЕ СКЛАДА");

        Warehouse copiedWarehouse = warehouse.copyWarehouse();

        System.out.println("Количество товаров в оригинале: " + warehouse.getTotalProductCount());

        System.out.println("Количество товаров в копии: " + copiedWarehouse.getTotalProductCount());

        System.out.println("Списки независимы: " + (warehouse != copiedWarehouse));

        System.out.println("Объекты товаров независимы: " + (warehouse.getProduct(0)
                != copiedWarehouse.getProduct(0)));

        copiedWarehouse.getProduct(0).setPrice(1);

        System.out.println("Цена первого товара в оригинале: " + warehouse.getProduct(0).getPrice());

        System.out.println("Цена первого товара в копии: " + copiedWarehouse.getProduct(0).getPrice());

        System.out.println("\n8. ПРЕОБРАЗОВАНИЕ ДАННЫХ");

        System.out.println("Массив названий: " + Arrays.toString(warehouse.getProductNames()));

        System.out.println("\nСписок товаров:");

        System.out.println(warehouse.getInventoryList());

        System.out.println("\n9. СОРТИРОВКА ПО ЦЕНЕ");

        warehouse.sortProductsByPrice();

        System.out.println(warehouse.getInventoryList());

        System.out.println("\n10. САМЫЙ ДОРОГОЙ И ДЕШЕВЫЙ ТОВАР");

        System.out.println("Самый дорогой товар: " + warehouse.getMostExpensiveProduct());

        System.out.println("Самый дешевый товар: " + warehouse.getCheapestProduct());


        System.out.println("\n11. ОБЩАЯ СТОИМОСТЬ СКЛАДА");

        System.out.printf("Общая стоимость товаров: %.2f%n", warehouse.getTotalInventoryValue());


        System.out.println("\n12. РАСШИРЕННАЯ ФИЛЬТРАЦИЯ");

        System.out.println("Товары стоимостью от 5000 до 60000 " + "с количеством не менее 10:");

        for (Product product : warehouse.filterProducts(5000, 60000, 10)) {
            System.out.println(product);
        }

        System.out.println("\n13. СИСТЕМА СКИДОК");

        System.out.println("Цена телефона до скидки: " + warehouse.findProductByName("Телефон").getPrice());

        System.out.println("Применение скидки 10%: " + warehouse.applyDiscount("Телефон", 10));

        System.out.println("Телефон после скидки: " + warehouse.findProductByName("Телефон"));

        System.out.println("Скидка для отсутствующего товара: "
                + warehouse.applyDiscount("Планшет", 10));

        System.out.println("\n14. ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ");

        System.out.println("Поиск отсутствующего товара: " + warehouse.findProductByName("Планшет"));

        System.out.println("Удаление отсутствующего товара: " + warehouse.removeProductByName("Планшет"));

        System.out.println("Изменение количества отсутствующего товара: "
                + warehouse.updateProductQuantity("Планшет", 10));

        try {
            warehouse.getProduct(100);
        } catch (IndexOutOfBoundsException exception) {
            System.out.println("Неверный индекс: " + exception.getClass().getSimpleName());
        }

        try {
            warehouse.addProduct(null);
        } catch (IllegalArgumentException exception) {
            System.out.println("Добавление null: " + exception.getMessage());
        }

        try {
            new Product("Некорректный товар", -100, 5);
        } catch (IllegalArgumentException exception) {
            System.out.println("Отрицательная цена: " + exception.getMessage());
        }

        try {
            new Product("Некорректный товар", 100, -5);
        } catch (IllegalArgumentException exception) {
            System.out.println("Отрицательное количество: " + exception.getMessage());
        }

        try {
            warehouse.applyDiscount("Телефон", 150);
        } catch (IllegalArgumentException exception) {
            System.out.println("Некорректная скидка: " + exception.getMessage());
        }

        try {
            warehouse.getProductsInPriceRange(10000, 5000);
        } catch (IllegalArgumentException exception) {
            System.out.println("Некорректный диапазон: " + exception.getMessage());
        }

        System.out.println("\n15. ОЧИСТКА СКЛАДА");

        System.out.println("Количество товаров до очистки: " + warehouse.getTotalProductCount());

        warehouse.clearWarehouse();

        System.out.println("Количество товаров после очистки: " + warehouse.getTotalProductCount());

        System.out.println("Склад пуст: " + (warehouse.getTotalProductCount() == 0));

        System.out.println("\n========================================");
        System.out.println(" ПРОВЕРКА ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}
