package com.freshmart.repository;

import com.freshmart.exception.K2703093_DataAccessException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Product;
import com.freshmart.model.K2703093_StockStatus;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores products in the "products" table. Prices are saved as text to keep BigDecimal exact. */
public class K2703093_ProductRepository implements K2703093_Repository<K2703093_Product, String> {

    private final K2703093_DatabaseManager database;

    public K2703093_ProductRepository(K2703093_DatabaseManager database) {
        this.database = database;
    }

    @Override
    public Optional<K2703093_Product> findById(String productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, productId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not read product " + productId, e);
        }
    }

    @Override
    public List<K2703093_Product> findAll() {
        List<K2703093_Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                products.add(map(row));
            }
            return products;
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not read the product list", e);
        }
    }

    @Override
    public void save(K2703093_Product product) {
        String sql = """
                INSERT INTO products (product_id, product_name, category, unit_price, stock_quantity, stock_status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(product_id) DO UPDATE SET
                    product_name = excluded.product_name,
                    category = excluded.category,
                    unit_price = excluded.unit_price,
                    stock_quantity = excluded.stock_quantity,
                    stock_status = excluded.stock_status""";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, product.getProductId());
            statement.setString(2, product.getProductName());
            statement.setString(3, product.getCategory().name());
            statement.setString(4, product.getUnitPrice().toPlainString());
            statement.setInt(5, product.getStockQuantity());
            statement.setString(6, product.getStockStatus().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not save product " + product.getProductId(), e);
        }
    }

    @Override
    public void delete(String productId) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            statement.setString(1, productId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not remove product " + productId, e);
        }
    }

    public int count() {
        try (PreparedStatement statement = database.getConnection().prepareStatement("SELECT COUNT(*) FROM products");
             ResultSet row = statement.executeQuery()) {
            return row.next() ? row.getInt(1) : 0;
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not count products", e);
        }
    }

    private K2703093_Product map(ResultSet row) throws SQLException {
        return new K2703093_Product(
                row.getString("product_id"),
                row.getString("product_name"),
                K2703093_Category.valueOf(row.getString("category")),
                new BigDecimal(row.getString("unit_price")),
                row.getInt("stock_quantity"),
                K2703093_StockStatus.valueOf(row.getString("stock_status")));
    }
}
