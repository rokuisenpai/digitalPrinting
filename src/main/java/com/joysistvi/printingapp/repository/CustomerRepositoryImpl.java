package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Customer;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CustomerRepositoryImpl implements CustomerRepository {
    private final DbConnection dbConnection;

    public CustomerRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(Customer customer) {
        String sql = "INSERT INTO customers (name, contact_number) " +
                "VALUES (?, ?)";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getContactNumber());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (save): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE customers " +
                "SET name = ?, contact_number = ? " +
                "WHERE id = ? " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getContactNumber());
            statement.setInt(3, customer.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (update): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public Customer findById(int id) {
        String sql = "SELECT id, name, contact_number, is_archived " +
                "FROM customers " +
                "WHERE id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapCustomer(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findById): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<Customer> findAllActive() {
        String sql = "SELECT id, name, contact_number, is_archived " +
                "FROM customers " +
                "WHERE is_archived = 0 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<Customer> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapCustomer(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findAllActive): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<Customer> findAllArchived() {
        String sql = "SELECT id, name, contact_number, is_archived " +
                "FROM customers " +
                "WHERE is_archived = 1 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<Customer> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapCustomer(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findAllArchived): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<Customer> searchByName(String name) {
        String sql = "SELECT id, name, contact_number, is_archived " +
                "FROM customers " +
                "WHERE is_archived = 0 " +
                "AND name LIKE ? " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + name + "%");
            try (ResultSet rows = statement.executeQuery()) {
                List<Customer> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapCustomer(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (searchByName): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE customers " +
                "SET is_archived = 1 " +
                "WHERE id = ? " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (archiveById): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE customers " +
                "SET is_archived = 0 " +
                "WHERE id = ? " +
                "AND is_archived = 1";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (restoreById): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    private Customer mapCustomer(ResultSet rows) throws SQLException {
        return new Customer(
                rows.getInt("id"),
                rows.getString("name"),
                rows.getString("contact_number"),
                rows.getBoolean("is_archived")
        );
    }
}
