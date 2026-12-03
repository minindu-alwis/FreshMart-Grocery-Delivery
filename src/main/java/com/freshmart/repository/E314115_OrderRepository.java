package com.freshmart.repository;

import com.freshmart.exception.E314115_DataAccessException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_DeliveryTimeSlot;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.state.E314115_OrderState;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Stores orders and their lines. Only the status <i>name</i> is saved; when an
 * order is read back, {@link E314115_OrderState#forStatus} turns it into the
 * matching state object again.
 */
public class E314115_OrderRepository implements E314115_Repository<E314115_Order, String> {

    private final E314115_DatabaseManager database;
    private final Function<String, Optional<E314115_Customer>> customerLookup;

    public E314115_OrderRepository(E314115_DatabaseManager database,
                                   Function<String, Optional<E314115_Customer>> customerLookup) {
        this.database = database;
        this.customerLookup = customerLookup;
    }

    @Override
    public Optional<E314115_Order> findById(String orderId) {
        for (E314115_Order order : findAll()) {
            if (order.getOrderId().equals(orderId)) {
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    /** Reads all orders with two queries (orders, then all lines) instead of one query per order. */
    @Override
    public List<E314115_Order> findAll() {
        Connection connection = database.getConnection();
        try {
            Map<String, List<E314115_OrderLine>> linesByOrder = new HashMap<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT * FROM order_lines ORDER BY order_id, line_no");
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    linesByOrder.computeIfAbsent(row.getString("order_id"), key -> new ArrayList<>())
                            .add(new E314115_OrderLine(row.getString("product_id"), row.getString("product_name"),
                                    E314115_Category.valueOf(row.getString("category")),
                                    new BigDecimal(row.getString("unit_price")), row.getInt("quantity")));
                }
            }
            List<E314115_Order> orders = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM orders ORDER BY order_id");
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    String orderId = row.getString("order_id");
                    E314115_Customer customer = customerLookup.apply(row.getString("customer_nic")).orElse(null);
                    if (customer == null) {
                        continue; // should not happen because of the foreign key
                    }
                    orders.add(new E314115_Order(orderId, customer,
                            linesByOrder.getOrDefault(orderId, List.of()),
                            LocalDate.parse(row.getString("delivery_date")),
                            E314115_DeliveryTimeSlot.valueOf(row.getString("time_slot")),
                            LocalDateTime.parse(row.getString("placed_at")),
                            E314115_OrderState.forStatus(E314115_OrderStatus.valueOf(row.getString("status")))));
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not read orders", e);
        }
    }

    /** Saves a new order and all of its lines in one transaction (all or nothing). */
    @Override
    public void save(E314115_Order order) {
        Connection connection = database.getConnection();
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO orders (order_id, customer_nic, delivery_date, time_slot, status, placed_at)
                    VALUES (?, ?, ?, ?, ?, ?)""")) {
                statement.setString(1, order.getOrderId());
                statement.setString(2, order.getCustomer().getNic());
                statement.setString(3, order.getDeliveryDate().toString());
                statement.setString(4, order.getTimeSlot().name());
                statement.setString(5, order.getStatus().name());
                statement.setString(6, order.getPlacedAt().toString());
                statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO order_lines (order_id, line_no, product_id, product_name, category, unit_price, quantity)
                    VALUES (?, ?, ?, ?, ?, ?, ?)""")) {
                int lineNo = 1;
                for (E314115_OrderLine line : order.getLines()) {
                    statement.setString(1, order.getOrderId());
                    statement.setInt(2, lineNo++);
                    statement.setString(3, line.productId());
                    statement.setString(4, line.productName());
                    statement.setString(5, line.category().name());
                    statement.setString(6, line.unitPrice().toPlainString());
                    statement.setInt(7, line.quantity());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
            connection.commit();
        } catch (SQLException e) {
            rollback(connection);
            throw new E314115_DataAccessException("Could not save order " + order.getOrderId(), e);
        } finally {
            restoreAutoCommit(connection);
        }
    }

    /** Saves a status change made through the State pattern. */
    public void updateStatus(E314115_Order order) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
            statement.setString(1, order.getStatus().name());
            statement.setString(2, order.getOrderId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not update order " + order.getOrderId(), e);
        }
    }

    @Override
    public void delete(String orderId) {
        Connection connection = database.getConnection();
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement lines = connection.prepareStatement("DELETE FROM order_lines WHERE order_id = ?");
                 PreparedStatement orders = connection.prepareStatement("DELETE FROM orders WHERE order_id = ?")) {
                lines.setString(1, orderId);
                lines.executeUpdate();
                orders.setString(1, orderId);
                orders.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            rollback(connection);
            throw new E314115_DataAccessException("Could not remove order " + orderId, e);
        } finally {
            restoreAutoCommit(connection);
        }
    }

    /** Next reference in the ORD00001 series. */
    public String nextOrderId() {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("SELECT MAX(order_id) FROM orders");
             ResultSet row = statement.executeQuery()) {
            String last = row.next() ? row.getString(1) : null;
            int next = last == null ? 1 : Integer.parseInt(last.substring(3)) + 1;
            return String.format("ORD%05d", next);
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not create an order number", e);
        }
    }

    private static void rollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // the original error is the one worth reporting
        }
    }

    private static void restoreAutoCommit(Connection connection) {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
            // connection already unusable; the next call will reopen it
        }
    }
}
