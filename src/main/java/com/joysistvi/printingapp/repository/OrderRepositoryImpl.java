package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Order;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class OrderRepositoryImpl implements OrderRepository {
    private final DbConnection dbConnection;

    public OrderRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(Order order) {
        String sql = "INSERT INTO orders (customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id, quantity, unit_price, unit_cost, total_amount, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, order.getCustomerId());
            statement.setInt(2, order.getUserId());
            statement.setInt(3, order.getServiceId());
            statement.setInt(4, order.getSizeOptionId());
            statement.setInt(5, order.getMaterialOptionId());
            statement.setInt(6, order.getPrintOptionId());
            statement.setInt(7, order.getQuantity());
            statement.setBigDecimal(8, order.getUnitPrice());
            statement.setBigDecimal(9, order.getUnitCost());
            statement.setBigDecimal(10, order.getTotalAmount());
            statement.setString(11, order.getStatus());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (save): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public Order findById(int id) {
        String sql = "SELECT id, customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id, quantity, unit_price, unit_cost, total_amount, status, created_at, is_archived " +
                "FROM orders " +
                "WHERE id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapOrder(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findById): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<Order> findAllActive() {
        String sql = "SELECT id, customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id, quantity, unit_price, unit_cost, total_amount, status, created_at, is_archived " +
                "FROM orders " +
                "WHERE is_archived = 0 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<Order> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapOrder(rows));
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
    public List<Order> searchByCustomerName(String name) {
        String sql = "SELECT id, customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id, quantity, unit_price, unit_cost, total_amount, status, created_at, is_archived " +
                "FROM orders " +
                "WHERE is_archived = 0 " +
                "AND customer_id IN (SELECT id " +
                "FROM customers " +
                "WHERE name LIKE ?) " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + name + "%");
            try (ResultSet rows = statement.executeQuery()) {
                List<Order> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapOrder(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (searchByCustomerName): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE orders " +
                "SET status = ? " +
                "WHERE id = ? " +
                "AND is_archived = 0 AND status = ?";
        String previous = switch (status) {
            case "PRINTING" -> "PENDING";
            case "READY" -> "PRINTING";
            case "CLAIMED" -> "READY";
            default -> null;
        };
        if (previous == null) return false;
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, id);
            statement.setString(3, previous);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (updateStatus): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE orders " +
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
        String sql = "UPDATE orders " +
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

    private Order mapOrder(ResultSet rows) throws SQLException {
        return new Order(
                rows.getInt("id"),
                rows.getInt("customer_id"),
                rows.getInt("user_id"),
                rows.getInt("service_id"),
                rows.getInt("size_option_id"),
                rows.getInt("material_option_id"),
                rows.getInt("print_option_id"),
                rows.getInt("quantity"),
                rows.getBigDecimal("unit_price"),
                rows.getBigDecimal("unit_cost"),
                rows.getBigDecimal("total_amount"),
                rows.getString("status"),
                rows.getTimestamp("created_at").toLocalDateTime(),
                rows.getBoolean("is_archived")
        );
    }
}
