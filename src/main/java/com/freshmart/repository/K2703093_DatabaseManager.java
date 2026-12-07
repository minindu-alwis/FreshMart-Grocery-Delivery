package com.freshmart.repository;

import com.freshmart.exception.K2703093_DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the single SQLite connection used by the application (Singleton).
 *
 * SQLite is an embedded, file-based database, so nothing has to be installed:
 * the whole database lives in "freshmart.db" next to the program and is
 * created automatically on first run. A desktop program used by one person at
 * a time needs only one connection, and the singleton makes every repository
 * share it.
 */
public final class K2703093_DatabaseManager {

    public static final String DEFAULT_URL = "jdbc:sqlite:freshmart.db";

    private static K2703093_DatabaseManager instance;

    private final String url;
    private Connection connection;

    private K2703093_DatabaseManager(String url) {
        this.url = url;
    }

    /** Returns the shared instance, creating it with the default database file. */
    public static synchronized K2703093_DatabaseManager getInstance() {
        if (instance == null) {
            instance = new K2703093_DatabaseManager(DEFAULT_URL);
        }
        return instance;
    }

    /**
     * Replaces the shared instance with one that points at another database.
     * Tests use "jdbc:sqlite::memory:" so they never touch the real data file.
     */
    public static synchronized K2703093_DatabaseManager initialise(String url) {
        if (instance != null) {
            instance.close();
        }
        instance = new K2703093_DatabaseManager(url);
        return instance;
    }

    /** Opens the connection on first use and creates the tables if they are missing. */
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(url);
                try (Statement statement = connection.createStatement()) {
                    // SQLite leaves foreign keys off unless asked
                    statement.execute("PRAGMA foreign_keys = ON");
                }
                createSchema();
            }
            return connection;
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not open the database: " + e.getMessage(), e);
        }
    }

    private void createSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS products (
                        product_id     TEXT PRIMARY KEY,
                        product_name   TEXT NOT NULL,
                        category       TEXT NOT NULL,
                        unit_price     TEXT NOT NULL,
                        stock_quantity INTEGER NOT NULL,
                        stock_status   TEXT NOT NULL
                    )""");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS customers (
                        nic              TEXT PRIMARY KEY,
                        full_name        TEXT NOT NULL,
                        contact_number   TEXT NOT NULL,
                        delivery_address TEXT NOT NULL,
                        email            TEXT NOT NULL UNIQUE,
                        password_hash    TEXT NOT NULL,
                        registered_on    TEXT NOT NULL
                    )""");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS administrators (
                        username       TEXT PRIMARY KEY,
                        password_hash  TEXT NOT NULL,
                        full_name      TEXT NOT NULL,
                        contact_number TEXT NOT NULL,
                        email          TEXT NOT NULL
                    )""");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS orders (
                        order_id      TEXT PRIMARY KEY,
                        customer_nic  TEXT NOT NULL REFERENCES customers(nic),
                        delivery_date TEXT NOT NULL,
                        time_slot     TEXT NOT NULL,
                        status        TEXT NOT NULL,
                        placed_at     TEXT NOT NULL
                    )""");
            // product details are copied into each line so old invoices keep the price that was paid
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS order_lines (
                        order_id     TEXT NOT NULL REFERENCES orders(order_id),
                        line_no      INTEGER NOT NULL,
                        product_id   TEXT NOT NULL,
                        product_name TEXT NOT NULL,
                        category     TEXT NOT NULL,
                        unit_price   TEXT NOT NULL,
                        quantity     INTEGER NOT NULL,
                        PRIMARY KEY (order_id, line_no)
                    )""");
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS notifications (
                        notification_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_nic    TEXT NOT NULL,
                        order_id        TEXT NOT NULL,
                        status          TEXT NOT NULL,
                        message         TEXT NOT NULL,
                        created_at      TEXT NOT NULL
                    )""");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_nic)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_notifications_customer ON notifications(customer_nic)");
        }
    }

    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            // closing on exit - nothing useful can be done, so it is ignored
        }
        connection = null;
    }
}
