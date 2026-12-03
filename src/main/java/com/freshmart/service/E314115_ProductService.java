package com.freshmart.service;

import com.freshmart.exception.E314115_ValidationException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Product;
import com.freshmart.model.E314115_StockStatus;
import com.freshmart.repository.E314115_ProductRepository;
import com.freshmart.util.E314115_InputValidator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Product and inventory management (administrator functions) and product
 * browsing/searching (customer functions).
 *
 * All products are kept in a HashMap keyed by product ID, so "search by
 * product ID" and every look-up during ordering is a constant-time operation
 * instead of a database query. The database is written on every change, so
 * the map is only a fast copy of what is stored.
 */
public class E314115_ProductService {

    public static final int MAX_NAME_LENGTH = 60;
    public static final BigDecimal MAX_UNIT_PRICE = new BigDecimal("100000.00");
    public static final int MAX_STOCK_QUANTITY = 100000;

    private final E314115_ProductRepository productRepository;
    private final Map<String, E314115_Product> productsById = new HashMap<>();
    private Predicate<String> openOrderChecker = productId -> false;

    public E314115_ProductService(E314115_ProductRepository productRepository) {
        this.productRepository = productRepository;
        for (E314115_Product product : productRepository.findAll()) {
            productsById.put(product.getProductId(), product);
        }
    }

    /** Lets the order service tell us whether a product is in an order that is still open. */
    public void setOpenOrderChecker(Predicate<String> openOrderChecker) {
        this.openOrderChecker = openOrderChecker;
    }

    // ------------------------------------------------------------------ administrator functions

    public E314115_Product addProduct(String productId, String name, E314115_Category category,
                                      String unitPriceText, String quantityText, E314115_StockStatus status) {
        String id = productId == null ? "" : productId.trim().toUpperCase();
        E314115_InputValidator.require(E314115_InputValidator.isValidProductId(id),
                "Product ID must be 2-4 capital letters followed by 3 digits, e.g. VEG001.");
        E314115_InputValidator.require(!productsById.containsKey(id),
                "A product with ID " + id + " already exists. Product IDs must be unique.");
        validateName(name);
        E314115_InputValidator.require(category != null, "Please choose a category.");
        BigDecimal unitPrice = parsePrice(unitPriceText);
        int quantity = parseQuantity(quantityText);
        E314115_StockStatus finalStatus = resolveStatus(quantity, status);

        E314115_Product product = new E314115_Product(id, name.trim(), category, unitPrice, quantity, finalStatus);
        productRepository.save(product);
        productsById.put(id, product);
        return product;
    }

    /** Updates the descriptive details. The product ID is the key and never changes. */
    public void updateProduct(String productId, String name, E314115_Category category, String unitPriceText) {
        E314115_Product product = requireProduct(productId);
        validateName(name);
        E314115_InputValidator.require(category != null, "Please choose a category.");
        BigDecimal unitPrice = parsePrice(unitPriceText);
        product.setProductName(name.trim());
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
        productRepository.save(product);
    }

    /**
     * Updates stock quantity and stock status together. If no status is chosen,
     * the one that matches the quantity is used. A product with no units can
     * only be Out of Stock; the administrator may still mark a product with
     * units as Out of Stock (for example a damaged batch).
     */
    public void updateStock(String productId, String quantityText, E314115_StockStatus status) {
        E314115_Product product = requireProduct(productId);
        int quantity = parseQuantity(quantityText);
        product.setStockQuantity(quantity);
        product.setStockStatus(resolveStatus(quantity, status));
        productRepository.save(product);
    }

    public void removeProduct(String productId) {
        E314115_Product product = requireProduct(productId);
        E314115_InputValidator.require(!openOrderChecker.test(product.getProductId()),
                product.getProductName() + " is part of an order that has not been delivered yet, "
                        + "so it cannot be removed. Mark it Out of Stock instead.");
        productRepository.delete(product.getProductId());
        productsById.remove(product.getProductId());
    }

    /** Saves a stock change made by placing or cancelling an order. */
    public void saveStockChange(E314115_Product product) {
        productRepository.save(product);
    }

    /** View inventory by category: every category, with its products sorted by ID. */
    public Map<E314115_Category, List<E314115_Product>> getInventoryByCategory() {
        Map<E314115_Category, List<E314115_Product>> inventory = new EnumMap<>(E314115_Category.class);
        for (E314115_Category category : E314115_Category.values()) {
            inventory.put(category, new ArrayList<>());
        }
        for (E314115_Product product : getAllProducts()) {
            inventory.get(product.getCategory()).add(product);
        }
        return inventory;
    }

    // ------------------------------------------------------------------ customer functions

    public Optional<E314115_Product> findProduct(String productId) {
        if (productId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(productsById.get(productId.trim().toUpperCase()));
    }

    public List<E314115_Product> getAllProducts() {
        List<E314115_Product> products = new ArrayList<>(productsById.values());
        products.sort(Comparator.comparing(E314115_Product::getProductId));
        return products;
    }

    /** Browse products by category; a null category means "all categories". */
    public List<E314115_Product> browseByCategory(E314115_Category category) {
        List<E314115_Product> result = new ArrayList<>();
        for (E314115_Product product : getAllProducts()) {
            if (category == null || product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Search by product ID or name. An exact ID is found straight from the hash
     * map. Otherwise every product whose name (or ID) contains the text, ignoring
     * case, is returned - a linear search, which is fine for a catalogue of this size.
     */
    public List<E314115_Product> search(String query, E314115_Category category) {
        if (E314115_InputValidator.isBlank(query)) {
            return browseByCategory(category);
        }
        String text = query.trim().toLowerCase(Locale.ROOT);
        E314115_Product exact = productsById.get(query.trim().toUpperCase(Locale.ROOT));
        if (exact != null && (category == null || exact.getCategory() == category)) {
            return List.of(exact);
        }
        List<E314115_Product> result = new ArrayList<>();
        for (E314115_Product product : browseByCategory(category)) {
            if (product.getProductName().toLowerCase(Locale.ROOT).contains(text)
                    || product.getProductId().toLowerCase(Locale.ROOT).contains(text)) {
                result.add(product);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------ seed data

    /** Fills an empty catalogue with sample products so the program can be tried straight away. */
    public void seedDefaultProductsIfEmpty() {
        if (productRepository.count() > 0) {
            return;
        }
        seed("VEG001", "Carrots (1 kg)", E314115_Category.VEGETABLES, "480.00", 120);
        seed("VEG002", "Leeks (500 g)", E314115_Category.VEGETABLES, "260.00", 80);
        seed("VEG003", "Tomatoes (1 kg)", E314115_Category.VEGETABLES, "650.00", 60);
        seed("VEG004", "Green Beans (500 g)", E314115_Category.VEGETABLES, "390.00", 8);
        seed("VEG005", "Red Onions (1 kg)", E314115_Category.VEGETABLES, "720.00", 0);
        seed("FRU001", "Bananas - Ambul (1 kg)", E314115_Category.FRUITS, "420.00", 90);
        seed("FRU002", "Papaya (1 kg)", E314115_Category.FRUITS, "380.00", 45);
        seed("FRU003", "Pineapple (each)", E314115_Category.FRUITS, "550.00", 30);
        seed("FRU004", "Imported Apples (1 kg)", E314115_Category.FRUITS, "1450.00", 6);
        seed("DAI001", "Fresh Milk (1 L)", E314115_Category.DAIRY, "520.00", 150);
        seed("DAI002", "Curd - Buffalo (1 L pot)", E314115_Category.DAIRY, "850.00", 40);
        seed("DAI003", "Cheddar Cheese (200 g)", E314115_Category.DAIRY, "1250.00", 25);
        seed("DAI004", "Set Yoghurt (pack of 4)", E314115_Category.DAIRY, "380.00", 0);
        seed("HH001", "Dishwashing Liquid (500 ml)", E314115_Category.HOUSEHOLD_ESSENTIALS, "690.00", 70);
        seed("HH002", "Laundry Powder (1 kg)", E314115_Category.HOUSEHOLD_ESSENTIALS, "1150.00", 55);
        seed("HH003", "Toilet Tissue (pack of 10)", E314115_Category.HOUSEHOLD_ESSENTIALS, "1600.00", 35);
        seed("HH004", "Floor Cleaner (1 L)", E314115_Category.HOUSEHOLD_ESSENTIALS, "980.00", 9);
    }

    private void seed(String id, String name, E314115_Category category, String price, int quantity) {
        E314115_Product product = new E314115_Product(id, name, category, new BigDecimal(price), quantity,
                E314115_StockStatus.fromQuantity(quantity, E314115_Product.LOW_STOCK_THRESHOLD));
        productRepository.save(product);
        productsById.put(id, product);
    }

    // ------------------------------------------------------------------ helpers

    private E314115_Product requireProduct(String productId) {
        return findProduct(productId).orElseThrow(
                () -> new E314115_ValidationException("No product with ID " + productId + " was found."));
    }

    private static void validateName(String name) {
        E314115_InputValidator.require(!E314115_InputValidator.isBlank(name), "Please enter the product name.");
        E314115_InputValidator.require(name.trim().length() >= 2 && name.trim().length() <= MAX_NAME_LENGTH,
                "Product name must be 2 to " + MAX_NAME_LENGTH + " characters.");
    }

    /** Unit price must be a positive amount with at most two decimal places. */
    static BigDecimal parsePrice(String text) {
        E314115_InputValidator.require(!E314115_InputValidator.isBlank(text), "Please enter the unit price.");
        BigDecimal price;
        try {
            price = new BigDecimal(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new E314115_ValidationException("Unit price must be a number, e.g. 450.00.");
        }
        E314115_InputValidator.require(price.compareTo(BigDecimal.ZERO) > 0, "Unit price must be more than zero.");
        E314115_InputValidator.require(price.scale() <= 2, "Unit price can have at most two decimal places.");
        E314115_InputValidator.require(price.compareTo(MAX_UNIT_PRICE) <= 0,
                "Unit price cannot be more than LKR 100,000.00.");
        return price.setScale(2);
    }

    static int parseQuantity(String text) {
        E314115_InputValidator.require(!E314115_InputValidator.isBlank(text), "Please enter the stock quantity.");
        int quantity;
        try {
            quantity = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new E314115_ValidationException("Stock quantity must be a whole number.");
        }
        E314115_InputValidator.require(quantity >= 0, "Stock quantity cannot be negative.");
        E314115_InputValidator.require(quantity <= MAX_STOCK_QUANTITY, "Stock quantity is too large.");
        return quantity;
    }

    /** Picks the status to store and refuses combinations that cannot be true. */
    private static E314115_StockStatus resolveStatus(int quantity, E314115_StockStatus requested) {
        if (requested == null) {
            return E314115_StockStatus.fromQuantity(quantity, E314115_Product.LOW_STOCK_THRESHOLD);
        }
        E314115_InputValidator.require(quantity > 0 || requested == E314115_StockStatus.OUT_OF_STOCK,
                "A product with 0 units must be Out of Stock.");
        return requested;
    }
}
