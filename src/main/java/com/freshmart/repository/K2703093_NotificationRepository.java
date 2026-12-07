package com.freshmart.repository;

import com.freshmart.exception.K2703093_DataAccessException;
import com.freshmart.model.K2703093_Notification;
import com.freshmart.model.K2703093_OrderStatus;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Stores the in-app notifications written by the customer notification observer. */
public class K2703093_NotificationRepository {

    private final K2703093_DatabaseManager database;

    public K2703093_NotificationRepository(K2703093_DatabaseManager database) {
        this.database = database;
    }

    public void save(K2703093_Notification notification) {
        String sql = """
                INSERT INTO notifications (customer_nic, order_id, status, message, created_at)
                VALUES (?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, notification.customerNic());
            statement.setString(2, notification.orderId());
            statement.setString(3, notification.status().name());
            statement.setString(4, notification.message());
            statement.setString(5, notification.createdAt().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not save a notification", e);
        }
    }

    /** Newest first, so the latest news is at the top of the list. */
    public List<K2703093_Notification> findByCustomer(String customerNic) {
        List<K2703093_Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE customer_nic = ? ORDER BY notification_id DESC";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, customerNic);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    notifications.add(new K2703093_Notification(row.getLong("notification_id"),
                            row.getString("customer_nic"), row.getString("order_id"),
                            K2703093_OrderStatus.valueOf(row.getString("status")),
                            row.getString("message"), LocalDateTime.parse(row.getString("created_at"))));
                }
            }
            return notifications;
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not read notifications", e);
        }
    }
}
