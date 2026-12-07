package com.freshmart.repository;

import com.freshmart.exception.K2703093_DataAccessException;
import com.freshmart.model.K2703093_Customer;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores customer accounts in the "customers" table. */
public class K2703093_CustomerRepository implements K2703093_Repository<K2703093_Customer, String> {

    private final K2703093_DatabaseManager database;

    public K2703093_CustomerRepository(K2703093_DatabaseManager database) {
        this.database = database;
    }

    @Override
    public Optional<K2703093_Customer> findById(String nic) {
        String sql = "SELECT * FROM customers WHERE nic = ?";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, nic);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not read customer " + nic, e);
        }
    }

    @Override
    public List<K2703093_Customer> findAll() {
        List<K2703093_Customer> customers = new ArrayList<>();
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("SELECT * FROM customers ORDER BY full_name");
             ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                customers.add(map(row));
            }
            return customers;
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not read the customer list", e);
        }
    }

    @Override
    public void save(K2703093_Customer customer) {
        String sql = """
                INSERT INTO customers (nic, full_name, contact_number, delivery_address, email, password_hash, registered_on)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(nic) DO UPDATE SET
                    full_name = excluded.full_name,
                    contact_number = excluded.contact_number,
                    delivery_address = excluded.delivery_address,
                    email = excluded.email,
                    password_hash = excluded.password_hash""";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, customer.getNic());
            statement.setString(2, customer.getFullName());
            statement.setString(3, customer.getContactNumber());
            statement.setString(4, customer.getDeliveryAddress());
            statement.setString(5, customer.getEmailAddress());
            statement.setString(6, customer.getPasswordHash());
            statement.setString(7, customer.getRegisteredOn().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not save customer " + customer.getNic(), e);
        }
    }

    @Override
    public void delete(String nic) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("DELETE FROM customers WHERE nic = ?")) {
            statement.setString(1, nic);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new K2703093_DataAccessException("Could not remove customer " + nic, e);
        }
    }

    private K2703093_Customer map(ResultSet row) throws SQLException {
        return new K2703093_Customer(
                row.getString("nic"),
                row.getString("full_name"),
                row.getString("contact_number"),
                row.getString("delivery_address"),
                row.getString("email"),
                row.getString("password_hash"),
                LocalDate.parse(row.getString("registered_on")));
    }
}
