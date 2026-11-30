package com.freshmart.repository;

import com.freshmart.exception.E314115_DataAccessException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Product;
import com.freshmart.model.E314115_StockStatus;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores products in the "products" table. Prices are saved as text to keep BigDecimal exact. */
public class E314115_ProductRepository implements E314115_Repository<E314115_Product, String> {

    private final E314115_DatabaseManager database;

    public E314115_ProductRepository(E314115_DatabaseManager database) {
        this.database = database;
    }

    @Override
    public Optional<E314115_Product> findById(String productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, productId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not read product " + productId, e);
        }
    }

    @Override
    public List<E314115_Product> findAll() {
        List<E314115_Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                products.add(map(row));
            }
            return products;
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not read the product list", e);
        }
    }

    @Override
    public void save(E314115_Product product) {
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
            throw new E314115_DataAccessException("Could not save product " + product.getProductId(), e);
        }
    }

    @Override
    public void delete(String productId) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            statement.setString(1, productId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not remove product " + productId, e);
        }
    }

    public int count() {
        try (PreparedStatement statement = database.getConnection().prepareStatement("SELECT COUNT(*) FROM products");
             ResultSet row = statement.executeQuery()) {
            return row.next() ? row.getInt(1) : 0;
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not count products", e);
        }
    }

    private E314115_Product map(ResultSet row) throws SQLException {
        return new E314115_Product(
                row.getString("product_id"),
                row.getString("product_name"),
                E314115_Category.valueOf(row.getString("category")),
                new BigDecimal(row.getString("unit_price")),
                row.getInt("stock_quantity"),
                E314115_StockStatus.valueOf(row.getString("stock_status")));
    }
}
