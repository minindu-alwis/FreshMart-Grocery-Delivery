package com.freshmart.repository;

import com.freshmart.exception.E314115_DataAccessException;
import com.freshmart.model.E314115_Administrator;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores staff accounts in the "administrators" table. */
public class E314115_AdministratorRepository implements E314115_Repository<E314115_Administrator, String> {

    private final E314115_DatabaseManager database;

    public E314115_AdministratorRepository(E314115_DatabaseManager database) {
        this.database = database;
    }

    @Override
    public Optional<E314115_Administrator> findById(String username) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("SELECT * FROM administrators WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not read administrator " + username, e);
        }
    }

    @Override
    public List<E314115_Administrator> findAll() {
        List<E314115_Administrator> administrators = new ArrayList<>();
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("SELECT * FROM administrators ORDER BY username");
             ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                administrators.add(map(row));
            }
            return administrators;
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not read administrators", e);
        }
    }

    @Override
    public void save(E314115_Administrator administrator) {
        String sql = """
                INSERT OR REPLACE INTO administrators (username, password_hash, full_name, contact_number, email)
                VALUES (?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = database.getConnection().prepareStatement(sql)) {
            statement.setString(1, administrator.getUsername());
            statement.setString(2, administrator.getPasswordHash());
            statement.setString(3, administrator.getFullName());
            statement.setString(4, administrator.getContactNumber());
            statement.setString(5, administrator.getEmailAddress());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not save administrator", e);
        }
    }

    @Override
    public void delete(String username) {
        try (PreparedStatement statement = database.getConnection()
                .prepareStatement("DELETE FROM administrators WHERE username = ?")) {
            statement.setString(1, username);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new E314115_DataAccessException("Could not remove administrator", e);
        }
    }

    private E314115_Administrator map(ResultSet row) throws SQLException {
        return new E314115_Administrator(row.getString("username"), row.getString("password_hash"),
                row.getString("full_name"), row.getString("contact_number"), row.getString("email"));
    }
}
