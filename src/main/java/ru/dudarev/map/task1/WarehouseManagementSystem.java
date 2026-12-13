package ru.dudarev.map.task1;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

public class WarehouseManagementSystem {

    private final HashMap<String, Product> productsById = new HashMap<>();
    private final HashMap<String, List<Product>> productsByCategory = new HashMap<>();
    private final HashMap<String, List<Product>> productsBySupplier = new HashMap<>();
    private final HashMap<LocalDate, List<Product>> expiringProducts = new HashMap<>();
    private final HashMap<String, List<MovementRecord>> movementHistory = new HashMap<>();
    private final List<Notification> notifications = new ArrayList<>();
    private final Set<String> lowStockProductIds = new HashSet<>();

    private int lowStockThreshold = 10;
    private long nextNotificationId = 1;

    private static final int FILE_MAGIC = 0x57485231;
    private static final int FILE_VERSION = 2;
    private static final int MAX_FILE_ITEMS = 1_000_000;

    public static class MovementRecord {

        private final LocalDateTime timestamp;
        private final String productId;
        private final String action;
        private final int quantity;
        private final String details;

        public MovementRecord(
                LocalDateTime timestamp,
                String productId,
                String action,
                int quantity,
                String details
        ) {
            this.timestamp = Objects.requireNonNull(timestamp);
            this.productId = Objects.requireNonNull(productId);
            this.action = Objects.requireNonNull(action);
            this.quantity = quantity;
            this.details = Objects.requireNonNull(details);
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getProductId() {
            return productId;
        }

        public String getAction() {
            return action;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getDetails() {
            return details;
        }

        @Override
        public String toString() {
            return "MovementRecord{" +
                    "timestamp=" + timestamp +
                    ", productId='" + productId + '\'' +
                    ", action='" + action + '\'' +
                    ", quantity=" + quantity +
                    ", details='" + details + '\'' +
                    '}';
        }
    }

    public static class Notification {

        private final long id;
        private final LocalDateTime timestamp;
        private final String message;
        private boolean read;

        public Notification(long id, LocalDateTime timestamp, String message, boolean read) {
            if (id <= 0) {
                throw new IllegalArgumentException("Notification ID must be positive");
            }

            this.id = id;
            this.timestamp = Objects.requireNonNull(timestamp);
            this.message = Objects.requireNonNull(message);
            this.read = read;
        }

        public long getId() {
            return id;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getMessage() {
            return message;
        }

        public boolean isRead() {
            return read;
        }

        public void markAsRead() {
            read = true;
        }

        @Override
        public String toString() {
            return "Notification{" +
                    "id=" + id +
                    ", timestamp=" + timestamp +
                    ", message='" + message + '\'' +
                    ", read=" + read +
                    '}';
        }
    }

    public boolean addProduct(Product product) {
        Objects.requireNonNull(product, "Product must not be null");

        String productId = product.getProductId();

        if (productsById.containsKey(productId)) {
            return false;
        }

        productsById.put(productId, product);

        addToIndex(productsByCategory, product.getCategory(), product);

        addToIndex(productsBySupplier, product.getSupplier(), product);

        if (product.getExpirationDate() != null) {
            addToIndex(expiringProducts, product.getExpirationDate(), product);
        }

        recordMovement(product, "ADD", product.getQuantity(), "Товар добавлен на склад");

        checkLowStock(product);

        return true;
    }

    public boolean addProducts(List<Product> products) {
        Objects.requireNonNull(products, "Products list must not be null");

        Set<String> incomingIds = new HashSet<>();

        for (Product product : products) {
            Objects.requireNonNull(product, "Product must not be null");

            String id = product.getProductId();

            if (productsById.containsKey(id) || !incomingIds.add(id)) {
                return false;
            }
        }

        for (Product product : products) {
            addProduct(product);
        }

        return true;
    }

    public boolean removeProduct(String productId) {
        Product product = productsById.remove(productId);

        if (product == null) {
            return false;
        }

        removeFromIndex(productsByCategory, product.getCategory(), product);

        removeFromIndex(productsBySupplier, product.getSupplier(), product);

        if (product.getExpirationDate() != null) {
            removeFromIndex(expiringProducts, product.getExpirationDate(), product);
        }

        lowStockProductIds.remove(productId);

        recordMovement(product, "REMOVE", product.getQuantity(), "Товар удалён со склада");

        return true;
    }

    private <K> void addToIndex(HashMap<K, List<Product>> index, K key, Product product) {
        index.computeIfAbsent(key, ignored -> new ArrayList<>()).add(product);
    }

    private <K> void removeFromIndex(HashMap<K, List<Product>> index, K key, Product product) {
        List<Product> products = index.get(key);

        if (products == null) {
            return;
        }

        products.remove(product);

        if (products.isEmpty()) {
            index.remove(key);
        }
    }

    public boolean updateProductQuantity(
            String productId,
            int newQuantity
    ) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }

        Product product = productsById.get(productId);

        if (product == null) {
            return false;
        }

        int oldQuantity = product.getQuantity();

        if (oldQuantity == newQuantity) {
            return true;
        }

        product.setQuantity(newQuantity);

        recordMovement(product, "UPDATE_QUANTITY", newQuantity - oldQuantity,
                "Количество изменено: " + oldQuantity + " -> " + newQuantity);

        checkLowStock(product);

        return true;
    }

    public boolean updateProductExpirationDate(String productId, LocalDate newExpirationDate) {
        Product product = productsById.get(productId);

        if (product == null) {
            return false;
        }

        LocalDate oldDate = product.getExpirationDate();

        if (Objects.equals(oldDate, newExpirationDate)) {
            return true;
        }

        if (oldDate != null) {
            removeFromIndex(expiringProducts, oldDate, product);
        }

        product.setExpirationDate(newExpirationDate);

        if (newExpirationDate != null) {
            addToIndex(expiringProducts, newExpirationDate, product);
        }

        recordMovement(product, "UPDATE_EXPIRATION_DATE", 0, "Срок годности изменён: "
                        + oldDate + " -> " + newExpirationDate);

        return true;
    }

    public Product findProductById(String productId) {
        return productsById.get(productId);
    }

    public List<Product> getProductsByCategory(String category) {
        return new ArrayList<>(productsByCategory.getOrDefault(category, List.of()));
    }

    public List<Product> getProductsBySupplier(String supplier) {
        return new ArrayList<>(productsBySupplier.getOrDefault(supplier, List.of()));
    }

    public List<Product> searchProductsByName(String searchText) {
        if (searchText == null || searchText.isBlank()) {
            return new ArrayList<>();
        }

        String search = searchText.toLowerCase(Locale.ROOT);

        return productsById.values()
                .stream()
                .filter(product ->
                        product.getName()
                                .toLowerCase(Locale.ROOT)
                                .contains(search)
                )
                .toList();
    }

    public boolean sellProduct(
            String productId,
            int quantity
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Sell quantity must be greater than zero");
        }

        Product product = productsById.get(productId);

        if (product == null || product.getQuantity() < quantity) {
            return false;
        }

        product.setQuantity(product.getQuantity() - quantity);

        recordMovement(product, "SELL", -quantity, "Продано товаров: " + quantity);

        checkLowStock(product);

        return true;
    }

    public boolean restockProduct(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be greater than zero");
        }

        Product product = productsById.get(productId);

        if (product == null) {
            return false;
        }

        int newQuantity = Math.addExact(product.getQuantity(), quantity);

        product.setQuantity(newQuantity);

        recordMovement(product, "RESTOCK", quantity, "Поступило товаров: " + quantity);

        checkLowStock(product);

        return true;
    }

    public List<Product> getLowStockProducts() {
        return productsById.values()
                .stream()
                .filter(product ->
                        product.getQuantity() <= lowStockThreshold
                )
                .sorted(
                        Comparator.comparingInt(Product::getQuantity)
                )
                .toList();
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold must not be negative");
        }

        lowStockThreshold = threshold;

        for (Product product : productsById.values()) {
            checkLowStock(product);
        }
    }

    private void checkLowStock(Product product) {
        String productId = product.getProductId();

        boolean isLowStock = product.getQuantity() <= lowStockThreshold;

        if (!isLowStock) {
            lowStockProductIds.remove(productId);
            return;
        }

        boolean enteredLowStockState =
                lowStockProductIds.add(productId);

        if (!enteredLowStockState) {
            return;
        }

        String message = "Низкий запас: " + product.getName() + " (ID: " + productId + "), " +
                "остаток: " + product.getQuantity();

        notifications.add(new Notification(nextNotificationId++, LocalDateTime.now(), message, false));

        recordMovement(product, "LOW_STOCK_NOTIFICATION", product.getQuantity(),
                "Создано уведомление о низком запасе");
    }

    public List<Product> getExpiringProducts(LocalDate untilDate) {
        return getExpiringProducts(LocalDate.now(), untilDate);
    }

    public List<Product> getExpiringProducts(LocalDate fromDate, LocalDate untilDate) {
        Objects.requireNonNull(fromDate);
        Objects.requireNonNull(untilDate);

        if (untilDate.isBefore(fromDate)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }

        return expiringProducts.entrySet()
                .stream()
                .filter(entry ->
                        !entry.getKey().isBefore(fromDate)
                                && !entry.getKey().isAfter(untilDate)
                )
                .flatMap(entry -> entry.getValue().stream())
                .sorted(
                        Comparator.comparing(Product::getExpirationDate)
                )
                .toList();
    }

    public List<Product> getExpiredProducts() {
        return getExpiredProducts(LocalDate.now());
    }

    public List<Product> getExpiredProducts(LocalDate date) {
        Objects.requireNonNull(date);

        return expiringProducts.entrySet()
                .stream()
                .filter(entry ->
                        entry.getKey().isBefore(date)
                )
                .flatMap(entry -> entry.getValue().stream())
                .sorted(
                        Comparator.comparing(Product::getExpirationDate)
                )
                .toList();
    }

    public int removeExpiredProducts() {
        return removeExpiredProducts(LocalDate.now());
    }

    public int removeExpiredProducts(LocalDate date) {
        List<String> expiredIds = getExpiredProducts(date)
                .stream()
                .map(Product::getProductId)
                .toList();

        int removed = 0;

        for (String id : expiredIds) {
            if (removeProduct(id)) {
                removed++;
            }
        }

        return removed;
    }

    public Map<String, Object> getWarehouseStatistics() {
        long totalQuantity = 0;

        BigDecimal totalValue = BigDecimal.ZERO;

        int productsWithExpirationDate = 0;

        for (Product product : productsById.values()) {
            totalQuantity += product.getQuantity();

            totalValue = totalValue.add(
                    product.getInventoryValue()
            );

            if (product.getExpirationDate() != null) {
                productsWithExpirationDate++;
            }
        }

        long unreadNotifications = notifications.stream()
                .filter(notification -> !notification.isRead())
                .count();

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("totalProducts", productsById.size());
        statistics.put("totalQuantity", totalQuantity);
        statistics.put("totalCategories", productsByCategory.size());
        statistics.put("totalSuppliers", productsBySupplier.size());

        statistics.put("productsWithExpirationDate", productsWithExpirationDate);

        statistics.put("totalNotifications", notifications.size());

        statistics.put("unreadNotifications", unreadNotifications);

        statistics.put("totalInventoryValue", totalValue.setScale(2, RoundingMode.HALF_UP));

        return statistics;
    }

    public Map<String, BigDecimal> getInventoryValueByCategory() {
        Map<String, BigDecimal> result = new TreeMap<>();

        for (Map.Entry<String, List<Product>> entry : productsByCategory.entrySet()) {

            BigDecimal categoryValue = entry.getValue()
                    .stream()
                    .map(Product::getInventoryValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.put(entry.getKey(), categoryValue.setScale(2, RoundingMode.HALF_UP));
        }

        return result;
    }

    public List<Product> getMostExpensiveProducts(int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Limit must not be negative");
        }

        return productsById.values()
                .stream()
                .sorted(
                        Comparator.comparing(Product::getPrice)
                                .reversed()
                )
                .limit(limit)
                .toList();
    }

    public Set<String> getAllSuppliers() {
        return new HashSet<>(productsBySupplier.keySet());
    }

    public Set<String> getAllCategories() {
        return new HashSet<>(productsByCategory.keySet());
    }

    public List<Product> getProductsInPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null || maxPrice == null
                || minPrice.compareTo(BigDecimal.ZERO) < 0
                || maxPrice.compareTo(minPrice) < 0) {

            throw new IllegalArgumentException("Invalid price range");
        }

        return productsById.values()
                .stream()
                .filter(product ->
                        product.getPrice().compareTo(minPrice) >= 0
                                && product.getPrice().compareTo(maxPrice) <= 0
                )
                .sorted(
                        Comparator.comparing(Product::getPrice)
                )
                .toList();
    }

    public int updatePricesForCategory(String category, BigDecimal percentage) {
        Objects.requireNonNull(percentage, "Percentage must not be null");

        if (percentage.compareTo(BigDecimal.valueOf(-100)) <= 0) {
            throw new IllegalArgumentException("Price change percentage must be greater than -100");
        }

        List<Product> products = productsByCategory.get(category);

        if (products == null) {
            return 0;
        }

        BigDecimal multiplier = BigDecimal.ONE.add(percentage.movePointLeft(2));

        for (Product product : products) {
            BigDecimal newPrice = product.getPrice().multiply(multiplier);

            product.setPrice(newPrice);

            recordMovement(product, "UPDATE_PRICE", 0, "Цена изменена на " + percentage + "%");
        }

        return products.size();
    }

    public int clearZeroQuantityProducts() {
        List<String> zeroQuantityIds = productsById.values()
                .stream()
                .filter(product ->
                        product.getQuantity() == 0
                )
                .map(Product::getProductId)
                .toList();

        int removed = 0;

        for (String id : zeroQuantityIds) {
            if (removeProduct(id)) {
                removed++;
            }
        }

        return removed;
    }

    public boolean applyDiscount(String productId, BigDecimal discountPercentage) {
        Product product = productsById.get(productId);

        if (product == null) {
            return false;
        }

        product.setDiscountPercentage(discountPercentage);

        recordMovement(product, "APPLY_DISCOUNT", 0,
                "Установлена скидка: " + discountPercentage + "%");

        return true;
    }

    public boolean removeDiscount(String productId) {
        Product product = productsById.get(productId);

        if (product == null) {
            return false;
        }

        product.setDiscountPercentage(BigDecimal.ZERO);

        recordMovement(product, "REMOVE_DISCOUNT", 0, "Скидка отменена");

        return true;
    }

    public BigDecimal getDiscountedInventoryValue() {
        return productsById.values()
                .stream()
                .map(Product::getDiscountedInventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void recordMovement(Product product, String action, int quantity, String details) {
        MovementRecord record = new MovementRecord(LocalDateTime.now(), product.getProductId(),
                action, quantity, details);

        movementHistory
                .computeIfAbsent(
                        product.getProductId(),
                        ignored -> new ArrayList<>()
                )
                .add(record);
    }

    public List<MovementRecord> getMovementHistory(String productId) {
        return new ArrayList<>(movementHistory.getOrDefault(productId, List.of()));
    }

    public Map<String, List<MovementRecord>> getAllMovementHistory() {
        Map<String, List<MovementRecord>> result = new HashMap<>();

        movementHistory.forEach(
                (id, records) -> result.put(id, new ArrayList<>(records)));

        return result;
    }

    private Notification copyNotification(Notification source) {
        return new Notification(source.getId(), source.getTimestamp(), source.getMessage(), source.isRead());
    }

    public List<Notification> getNotifications() {
        return notifications.stream()
                .map(this::copyNotification)
                .toList();
    }

    public List<Notification> getUnreadLowStockNotifications() {
        return notifications.stream()
                .filter(notification -> !notification.isRead())
                .map(this::copyNotification)
                .toList();
    }

    public boolean markNotificationAsRead(long notificationId) {
        for (Notification notification : notifications) {
            if (notification.getId() == notificationId) {
                notification.markAsRead();
                return true;
            }
        }

        return false;
    }

    public void markAllNotificationsAsRead() {
        notifications.forEach(Notification::markAsRead);
    }

    public void clearNotifications() {
        notifications.clear();
    }

    public boolean validateDataIntegrity() {

        if (lowStockThreshold < 0 || nextNotificationId < 1) {
            return false;
        }

        Set<String> categoryIndexedIds = new HashSet<>();
        Set<String> supplierIndexedIds = new HashSet<>();
        Set<String> expirationIndexedIds = new HashSet<>();

        for (Map.Entry<String, Product> entry : productsById.entrySet()) {

            Product product = entry.getValue();

            if (product == null || !entry.getKey().equals(product.getProductId())) {
                return false;
            }

            List<Product> categoryProducts = productsByCategory.get(product.getCategory());

            if (categoryProducts == null || !containsSameObject(categoryProducts, product)) {
                return false;
            }

            List<Product> supplierProducts = productsBySupplier.get(product.getSupplier());

            if (supplierProducts == null || !containsSameObject(supplierProducts, product)) {
                return false;
            }

            if (product.getExpirationDate() != null) {
                List<Product> dateProducts = expiringProducts.get(product.getExpirationDate());

                if (dateProducts == null || !containsSameObject(dateProducts, product)) {
                    return false;
                }
            }
        }

        for (Map.Entry<String, List<Product>> entry : productsByCategory.entrySet()) {

            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }

            Set<String> bucketIds = new HashSet<>();

            for (Product product : entry.getValue()) {
                if (product == null
                        || !entry.getKey().equals(product.getCategory())
                        || productsById.get(product.getProductId()) != product
                        || !bucketIds.add(product.getProductId())) {
                    return false;
                }

                categoryIndexedIds.add(product.getProductId());
            }
        }

        for (Map.Entry<String, List<Product>> entry : productsBySupplier.entrySet()) {

            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }

            Set<String> bucketIds = new HashSet<>();

            for (Product product : entry.getValue()) {
                if (product == null
                        || !entry.getKey().equals(product.getSupplier())
                        || productsById.get(product.getProductId()) != product
                        || !bucketIds.add(product.getProductId())) {
                    return false;
                }

                supplierIndexedIds.add(product.getProductId());
            }
        }

        for (Map.Entry<LocalDate, List<Product>> entry : expiringProducts.entrySet()) {

            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }

            Set<String> bucketIds = new HashSet<>();

            for (Product product : entry.getValue()) {
                if (product == null
                        || !entry.getKey().equals(product.getExpirationDate())
                        || productsById.get(product.getProductId()) != product
                        || !bucketIds.add(product.getProductId())) {
                    return false;
                }

                expirationIndexedIds.add(product.getProductId());
            }
        }

        if (categoryIndexedIds.size() != productsById.size() || supplierIndexedIds.size() != productsById.size()) {
            return false;
        }

        long productsWithExpiration = productsById.values()
                .stream()
                .filter(product ->
                        product.getExpirationDate() != null)
                .count();

        if (expirationIndexedIds.size() != productsWithExpiration) {
            return false;
        }

        for (Map.Entry<String, List<MovementRecord>> entry
                : movementHistory.entrySet()) {

            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }

            for (MovementRecord record : entry.getValue()) {
                if (record == null
                        || !entry.getKey().equals(record.getProductId())) {
                    return false;
                }
            }
        }

        Set<Long> notificationIds = new HashSet<>();

        long maxNotificationId = 0;

        for (Notification notification : notifications) {
            if (notification == null || notification.getId() <= 0 || !notificationIds.add(notification.getId())) {
                return false;
            }

            maxNotificationId = Math.max(maxNotificationId, notification.getId());
        }

        if (nextNotificationId <= maxNotificationId) {
            return false;
        }

        for (String productId : lowStockProductIds) {
            Product product = productsById.get(productId);

            if (product == null || product.getQuantity() > lowStockThreshold) {
                return false;
            }
        }

        for (Product product : productsById.values()) {
            boolean shouldBeLowStock = product.getQuantity() <= lowStockThreshold;

            boolean isMarkedLowStock = lowStockProductIds.contains(product.getProductId());

            if (shouldBeLowStock != isMarkedLowStock) {
                return false;
            }
        }

        return true;
    }

    private boolean containsSameObject(List<Product> products, Product target) {
        return products.stream().anyMatch(product -> product == target);
    }

    public Map<String, List<Product>> findDuplicateProducts() {

        Map<String, Map<String, List<Product>>> grouped = new HashMap<>();

        for (Product product : productsById.values()) {
            grouped.computeIfAbsent(product.getName(), ignored -> new HashMap<>())
                    .computeIfAbsent(product.getCategory(),
                            ignored -> new ArrayList<>()).add(product);
        }

        Map<String, List<Product>> duplicates = new LinkedHashMap<>();

        grouped.forEach((name, categories) ->
                categories.forEach((category, products) -> {
                    if (products.size() > 1) {

                        String key = name.length() + ":" + name + category.length() + ":"
                                + category;duplicates.put(key, new ArrayList<>(products));
                    }
                })
        );

        return duplicates;
    }

    public void exportToFile(String filePath) throws IOException {
        Objects.requireNonNull(filePath);

        try (DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(filePath)))) {

            output.writeInt(FILE_MAGIC);
            output.writeInt(FILE_VERSION);

            output.writeInt(productsById.size());

            for (Product product : productsById.values()) {writeProduct(output, product);
            }

            output.writeInt(lowStockThreshold);
            output.writeLong(nextNotificationId);

            int historyCount = movementHistory.values()
                    .stream()
                    .mapToInt(List::size)
                    .sum();

            output.writeInt(historyCount);

            for (List<MovementRecord> records : movementHistory.values()) {

                for (MovementRecord record : records) {
                    output.writeUTF(record.getTimestamp().toString());

                    output.writeUTF(record.getProductId());
                    output.writeUTF(record.getAction());
                    output.writeInt(record.getQuantity());
                    output.writeUTF(record.getDetails());
                }
            }

            output.writeInt(notifications.size());

            for (Notification notification : notifications) {
                output.writeLong(notification.getId());

                output.writeUTF(notification.getTimestamp().toString());

                output.writeUTF(notification.getMessage());
                output.writeBoolean(notification.isRead());
            }

            output.writeInt(lowStockProductIds.size());

            for (String productId : lowStockProductIds) {
                output.writeUTF(productId);
            }
        }
    }

    public void importFromFile(String filePath) throws IOException {
        Objects.requireNonNull(filePath);

        WarehouseManagementSystem imported = new WarehouseManagementSystem();

        try (DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(filePath)))) {

            int magic = input.readInt();
            int version = input.readInt();

            if (magic != FILE_MAGIC || version != FILE_VERSION) {
                throw new IOException("Invalid file format or version");
            }

            int productCount = readCount(input);

            for (int i = 0; i < productCount; i++) {
                Product product = readProduct(input);

                if (!imported.addProduct(product)) {throw new IOException("Duplicate product ID in file");
                }
            }
            imported.movementHistory.clear();
            imported.notifications.clear();
            imported.lowStockProductIds.clear();

            imported.lowStockThreshold = input.readInt();
            imported.nextNotificationId = input.readLong();

            if (imported.lowStockThreshold < 0 || imported.nextNotificationId < 1) {
                throw new IOException("Invalid warehouse settings");
            }

            int historyCount = readCount(input);

            for (int i = 0; i < historyCount; i++) {
                MovementRecord record = new MovementRecord(
                        LocalDateTime.parse(input.readUTF()),
                        input.readUTF(),
                        input.readUTF(),
                        input.readInt(),
                        input.readUTF()
                );

                imported.movementHistory
                        .computeIfAbsent(record.getProductId(), ignored -> new ArrayList<>()).add(record);
            }

            int notificationCount = readCount(input);

            for (int i = 0; i < notificationCount; i++) {
                imported.notifications.add(new Notification(
                        input.readLong(),
                        LocalDateTime.parse(input.readUTF()),
                        input.readUTF(),
                        input.readBoolean()
                ));
            }

            int lowStockCount = readCount(input);

            for (int i = 0; i < lowStockCount; i++) {
                String productId = input.readUTF();

                if (!imported.lowStockProductIds.add(productId)) {
                    throw new IOException("Duplicate low stock product ID");
                }
            }

            if (input.read() != -1) {
                throw new IOException("Unexpected data after file contents");
            }

        } catch (IllegalArgumentException | DateTimeParseException | EOFException exception) {

            throw new IOException("Invalid or corrupted warehouse file", exception);
        }

        if (!imported.validateDataIntegrity()) {
            throw new IOException("Imported warehouse data is inconsistent");
        }

        replaceState(imported);
    }

    private int readCount(DataInputStream input) throws IOException {
        int count = input.readInt();

        if (count < 0 || count > MAX_FILE_ITEMS) {
            throw new IOException("Invalid collection size: " + count);
        }

        return count;
    }

    private void writeProduct(DataOutputStream output, Product product) throws IOException {

        output.writeUTF(product.getProductId());
        output.writeUTF(product.getName());
        output.writeUTF(product.getCategory());

        output.writeUTF(product.getPrice().toPlainString());

        output.writeInt(product.getQuantity());

        output.writeBoolean(product.getExpirationDate() != null);

        if (product.getExpirationDate() != null) {
            output.writeUTF(product.getExpirationDate().toString());
        }

        output.writeUTF(product.getSupplier());

        output.writeUTF(product.getDiscountPercentage().toPlainString());
    }

    private Product readProduct(DataInputStream input) throws IOException {

        String id = input.readUTF();
        String name = input.readUTF();
        String category = input.readUTF();

        BigDecimal price = new BigDecimal(input.readUTF());

        int quantity = input.readInt();

        LocalDate expirationDate = null;

        if (input.readBoolean()) {
            expirationDate = LocalDate.parse(input.readUTF());
        }

        String supplier = input.readUTF();

        BigDecimal discount = new BigDecimal(input.readUTF());

        Product product = new Product(id, name, category, price, quantity, expirationDate, supplier);

        product.setDiscountPercentage(discount);

        return product;
    }

    private void replaceState(WarehouseManagementSystem source) {
        productsById.clear();
        productsByCategory.clear();
        productsBySupplier.clear();
        expiringProducts.clear();
        movementHistory.clear();
        notifications.clear();
        lowStockProductIds.clear();


        for (Product product : source.productsById.values()) {
            productsById.put(product.getProductId(), product);

            addToIndex(productsByCategory, product.getCategory(), product);

            addToIndex(productsBySupplier, product.getSupplier(), product);

            if (product.getExpirationDate() != null) {
                addToIndex(expiringProducts, product.getExpirationDate(), product);
            }
        }

        source.movementHistory.forEach(
                (id, records) -> movementHistory.put(id, new ArrayList<>(records)));

        for (Notification notification : source.notifications) {
            notifications.add(copyNotification(notification));
        }

        lowStockProductIds.addAll(source.lowStockProductIds);

        lowStockThreshold = source.lowStockThreshold;
        nextNotificationId = source.nextNotificationId;
    }

    public void createBackup(String backupPath) throws IOException {
        exportToFile(backupPath);
    }

    public void restoreFromBackup(String backupPath) throws IOException {
        importFromFile(backupPath);
    }

    public int getTotalProducts() {
        return productsById.size();
    }

    public boolean isEmpty() {
        return productsById.isEmpty();
    }

    public static void main(String[] args) throws IOException {

        WarehouseManagementSystem warehouse = new WarehouseManagementSystem();

        LocalDate today = LocalDate.now();

        System.out.println("========================================");
        System.out.println(" СИСТЕМА УПРАВЛЕНИЯ СКЛАДОМ");
        System.out.println("========================================");

        System.out.println("\n1. ДОБАВЛЕНИЕ ТОВАРОВ");

        List<Product> initialProducts = List.of(
                new Product(
                        "P001", "Молоко", "Молочные продукты",
                        new BigDecimal("85.50"), 100,
                        today.plusDays(5), "Молочный завод"
                ),

                new Product(
                        "P002", "Йогурт", "Молочные продукты",
                        new BigDecimal("65.00"), 30,
                        today.minusDays(2), "Молочный завод"
                ),

                new Product(
                        "P003", "Сыр", "Молочные продукты",
                        new BigDecimal("750.00"), 15,
                        today.plusDays(30), "Сырный завод"
                ),

                new Product(
                        "P004", "Кефир", "Молочные продукты",
                        new BigDecimal("90.00"), 8,
                        today.plusDays(3), "Молочный завод"
                ),

                new Product(
                        "P005", "Сок", "Напитки",
                        new BigDecimal("120.00"), 50,
                        today.plusDays(6), "Соковый завод"
                ),

                new Product(
                        "P006", "Вода", "Напитки",
                        new BigDecimal("50.00"), 100,
                        today.plusDays(100), "Водный завод"
                ),

                new Product(
                        "P007", "Молоко", "Молочные продукты",
                        new BigDecimal("90.00"), 20,
                        today.plusDays(10), "Фермерское хозяйство"
                ),

                new Product(
                        "P008", "Хлеб", "Хлебобулочные изделия",
                        new BigDecimal("75.00"), 0,
                        today.plusDays(1), "Хлебозавод"
                )
        );

        System.out.println("Пакетное добавление: " + warehouse.addProducts(initialProducts));

        System.out.println("Повторное добавление P001: " + warehouse.addProduct(initialProducts.get(0)));

        System.out.println("Количество товаров: " + warehouse.getTotalProducts());

        System.out.println("\n2. ПОИСК ТОВАРОВ");

        System.out.println("Поиск P001: " + warehouse.findProductById("P001"));

        System.out.println("По категории: " + warehouse.getProductsByCategory("Молочные продукты"));

        System.out.println("По поставщику: " + warehouse.getProductsBySupplier("Молочный завод"));

        System.out.println("По названию 'мол': " + warehouse.searchProductsByName("мол"));

        System.out.println("\n3. УПРАВЛЕНИЕ ЗАПАСАМИ");

        System.out.println("Продажа P001 (10 шт.): " + warehouse.sellProduct("P001", 10));

        System.out.println("Остаток P001: " + warehouse.findProductById("P001").getQuantity());

        System.out.println("Продажа P001 (1000 шт.): " + warehouse.sellProduct("P001", 1000));

        System.out.println("Пополнение P004 (20 шт.): " + warehouse.restockProduct("P004", 20));

        System.out.println("Изменение количества P004 до 8: "
                + warehouse.updateProductQuantity("P004", 8));

        System.out.println("Товары с низким запасом: " + warehouse.getLowStockProducts());


        System.out.println("\n4. СРОКИ ГОДНОСТИ");

        System.out.println("Истекают в течение 7 дней: " + warehouse.getExpiringProducts(today.plusDays(7)));

        System.out.println("Просроченные товары: " + warehouse.getExpiredProducts());

        System.out.println("Изменение срока P001: "
                + warehouse.updateProductExpirationDate("P001", today.plusDays(20)));

        System.out.println("Удаление просроченных товаров: " + warehouse.removeExpiredProducts());


        System.out.println("\n5. СТАТИСТИКА");

        System.out.println(warehouse.getWarehouseStatistics());

        System.out.println("Стоимость по категориям: " + warehouse.getInventoryValueByCategory());

        System.out.println("Три самых дорогих товара: " + warehouse.getMostExpensiveProducts(3));

        System.out.println("\n6. ПОСТАВЩИКИ И КАТЕГОРИИ");

        System.out.println("Поставщики: " + warehouse.getAllSuppliers());

        System.out.println("Категории: " + warehouse.getAllCategories());

        System.out.println(
                "Ценовой диапазон 50-150: "
                        + warehouse.getProductsInPriceRange(
                        new BigDecimal("50"),
                        new BigDecimal("150")
                )
        );

        System.out.println("\n7. ПАКЕТНЫЕ ОПЕРАЦИИ");

        System.out.println("Изменено цен напитков: "
                + warehouse.updatePricesForCategory("Напитки", new BigDecimal("10")));

        System.out.println("Удалено товаров с нулевым остатком: " + warehouse.clearZeroQuantityProducts());

        System.out.println("\n8. СКИДКИ");

        System.out.println("Установка скидки 15%: " + warehouse.applyDiscount("P001", new BigDecimal("15")));

        Product discountedProduct = warehouse.findProductById("P001");

        System.out.println("Обычная цена: " + discountedProduct.getPrice());

        System.out.println("Цена со скидкой: " + discountedProduct.getDiscountedPrice());

        System.out.println("Стоимость запасов со скидкой: " + warehouse.getDiscountedInventoryValue());

        System.out.println("Отмена скидки: " + warehouse.removeDiscount("P001"));

        System.out.println("\n9. ИСТОРИЯ ДВИЖЕНИЙ");

        System.out.println("История P001: " + warehouse.getMovementHistory("P001"));

        System.out.println("Вся история: " + warehouse.getAllMovementHistory());

        System.out.println("\n10. УВЕДОМЛЕНИЯ");

        System.out.println("Все уведомления: " + warehouse.getNotifications());

        System.out.println("Непрочитанные: " + warehouse.getUnreadLowStockNotifications());

        List<Notification> unread = warehouse.getUnreadLowStockNotifications();

        if (!unread.isEmpty()) {
            System.out.println("Отметка уведомления прочитанным: "
                    + warehouse.markNotificationAsRead(unread.get(0).getId()));
        }

        System.out.println("Непрочитанные после изменения: " + warehouse.getUnreadLowStockNotifications());

        warehouse.markAllNotificationsAsRead();

        System.out.println("После прочтения всех: " + warehouse.getUnreadLowStockNotifications());

        System.out.println("\n11. ПРОВЕРКА ДАННЫХ");

        System.out.println("Целостность индексов: " + warehouse.validateDataIntegrity());

        System.out.println("Дубликаты: " + warehouse.findDuplicateProducts());

        System.out.println("\n12. ЭКСПОРТ И РЕЗЕРВНОЕ КОПИРОВАНИЕ");

        String exportPath = "warehouse-export.dat";
        String backupPath = "warehouse-backup.dat";

        warehouse.exportToFile(exportPath);

        System.out.println("Экспорт выполнен: " + exportPath);

        warehouse.createBackup(backupPath);

        System.out.println("Резервная копия создана: " + backupPath);

        System.out.println("\n13. ВОССТАНОВЛЕНИЕ");

        warehouse.removeProduct("P003");
        warehouse.clearNotifications();

        System.out.println("Количество после изменения: " + warehouse.getTotalProducts());

        warehouse.restoreFromBackup(backupPath);

        System.out.println("Количество после восстановления: " + warehouse.getTotalProducts());

        System.out.println("История P001 после восстановления: " + warehouse.getMovementHistory("P001"));

        System.out.println("Уведомления после восстановления: " + warehouse.getNotifications());

        System.out.println("Целостность после восстановления: " + warehouse.validateDataIntegrity());

        System.out.println("\n14. ИМПОРТ");

        WarehouseManagementSystem importedWarehouse = new WarehouseManagementSystem();

        importedWarehouse.importFromFile(exportPath);

        System.out.println("Импортировано товаров: " + importedWarehouse.getTotalProducts());

        System.out.println("Целостность импортированного склада: " + importedWarehouse.validateDataIntegrity());

        System.out.println("\n15. НАСТРОЙКИ");

        warehouse.setLowStockThreshold(5);

        System.out.println("Новый порог: " + warehouse.getLowStockThreshold());

        warehouse.clearNotifications();

        System.out.println("Уведомления после очистки: " + warehouse.getNotifications());

        System.out.println("\n16. ПРОВЕРКА ПЕРЕХОДОВ НИЗКОГО ЗАПАСА");

        WarehouseManagementSystem testWarehouse = new WarehouseManagementSystem();

        Product testProduct = new Product(
                "TEST001",
                "Тестовый товар",
                "Тестовая категория",
                new BigDecimal("100"),
                8,
                today.plusDays(30),
                "Тестовый поставщик"
        );

        testWarehouse.addProduct(testProduct);

        System.out.println("После добавления с остатком 8: " + testWarehouse.getNotifications().size());

        testWarehouse.restockProduct("TEST001", 1);

        System.out.println("После пополнения до 9: " + testWarehouse.getNotifications().size());

        testWarehouse.restockProduct("TEST001", 2);

        System.out.println("После пополнения до 11: " + testWarehouse.getNotifications().size());

        testWarehouse.sellProduct("TEST001", 2);

        System.out.println("После продажи и снижения до 9: " + testWarehouse.getNotifications().size());

        testWarehouse.sellProduct("TEST001", 5);

        System.out.println("После повторной продажи и снижения до 4: " + testWarehouse.getNotifications().size());

        testWarehouse.restockProduct("TEST001", 7);

        System.out.println("После выхода выше порога (остаток 11): " + testWarehouse.getNotifications().size());

        testWarehouse.setLowStockThreshold(12);

        System.out.println("После повышения порога до 12: " + testWarehouse.getNotifications().size());

        testWarehouse.restockProduct("TEST001", 2);

        System.out.println("После выхода выше нового порога (остаток 13): " + testWarehouse.getNotifications().size());

        testWarehouse.sellProduct("TEST001", 3);

        System.out.println("После повторного перехода ниже порога (остаток 10): " + testWarehouse.getNotifications().size());

        System.out.println("Целостность тестового склада: " + testWarehouse.validateDataIntegrity());


        System.out.println("\n17. ГРАНИЧНЫЕ СЛУЧАИ");

        System.out.println("Неизвестный ID: " + warehouse.findProductById("UNKNOWN"));

        System.out.println("Удаление неизвестного товара: " + warehouse.removeProduct("UNKNOWN"));

        System.out.println("Продажа неизвестного товара: " + warehouse.sellProduct("UNKNOWN", 1));

        System.out.println(
                "Повторное добавление P001: "
                        + warehouse.addProduct(
                                new Product("P001", "Другой товар", "Тест",
                                new BigDecimal("100"), 1, null, "Тестовый поставщик")));

        try {
            warehouse.sellProduct("P001", -1);
        } catch (IllegalArgumentException exception) {
            System.out.println("Отрицательная продажа: " + exception.getMessage());
        }

        try {
            warehouse.restockProduct("P001", 0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Пополнение нулевым количеством: " + exception.getMessage());
        }

        try {
            warehouse.getProductsInPriceRange(new BigDecimal("200"), new BigDecimal("100"));
        } catch (IllegalArgumentException exception) {
            System.out.println("Некорректный диапазон цен: " + exception.getMessage());
        }

        try {
            warehouse.addProduct(null);
        } catch (NullPointerException exception) {
            System.out.println("Добавление null: " + exception.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println(" ФИНАЛЬНОЕ СОСТОЯНИЕ СКЛАДА");
        System.out.println("========================================");

        System.out.println("Количество товаров: " + warehouse.getTotalProducts());

        System.out.println("Склад пустой: " + warehouse.isEmpty());

        System.out.println("Целостность данных: " + warehouse.validateDataIntegrity());

        System.out.println("Статистика: " + warehouse.getWarehouseStatistics());

        System.out.println("\nРабота программы завершена.");
    }
}
