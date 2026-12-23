package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PaymentRepositoryImpl implements PaymentRepository {
    private final DbConnection dbConnection;

    public PaymentRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(Payment payment) {
        // Lock this order while rechecking the balance, in case two staff pay at once.
        try (Connection connection = dbConnection.connect()) {
            connection.setAutoCommit(false);
            try {
                if (!canAccept(connection, payment)) {
                    connection.rollback();
                    return false;
                }
                String sql = "INSERT INTO payments (order_id, user_id, amount) VALUES (?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, payment.getOrderId());
                    statement.setInt(2, payment.getUserId());
                    statement.setBigDecimal(3, payment.getAmount());
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    private boolean canAccept(Connection connection, Payment payment) throws SQLException {
        BigDecimal total;
        String lock = "SELECT total_amount FROM orders WHERE id = ? AND is_archived = 0 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(lock)) {
            statement.setInt(1, payment.getOrderId());
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) return false;
                total = rows.getBigDecimal(1);
            }
        }
        String sum = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE order_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sum)) {
            statement.setInt(1, payment.getOrderId());
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) return false;
                BigDecimal balance = total.subtract(rows.getBigDecimal(1));
                return payment.getAmount().signum() > 0 && payment.getAmount().compareTo(balance) <= 0;
            }
        }
    }

    @Override
    public List<Payment> findByOrderId(int orderId) {
        String sql = "SELECT id, order_id, user_id, amount, paid_at " +
                "FROM payments " +
                "WHERE order_id = ? " +
                "ORDER BY paid_at, id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                List<Payment> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapPayment(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findByOrderId): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public BigDecimal getTotalPaid(int orderId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) " +
                "FROM payments " +
                "WHERE order_id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getBigDecimal(1);
            }
        } catch (SQLException e) {
            String message = "Repository Error (getTotalPaid): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    private Payment mapPayment(ResultSet rows) throws SQLException {
        return new Payment(
                rows.getInt("id"),
                rows.getInt("order_id"),
                rows.getInt("user_id"),
                rows.getBigDecimal("amount"),
                rows.getTimestamp("paid_at").toLocalDateTime()
        );
    }
}
