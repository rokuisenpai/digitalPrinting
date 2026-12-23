package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportRepositoryImpl implements ReportRepository {
    private final DbConnection dbConnection;

    public ReportRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public int countOrders() {
        String sql = "SELECT COUNT(*) " +
                "FROM orders o " +
                "WHERE o.is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getInt(1);
            }
        } catch (SQLException e) {
            String message = "Repository Error (countOrders): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public BigDecimal sumSales() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) " +
                "FROM orders o " +
                "WHERE o.is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getBigDecimal(1);
            }
        } catch (SQLException e) {
            String message = "Repository Error (sumSales): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public BigDecimal sumPayments() {
        String sql = "SELECT COALESCE(SUM(p.amount), 0) " +
                "FROM orders o " +
                "JOIN payments p ON p.order_id = o.id " +
                "WHERE o.is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getBigDecimal(1);
            }
        } catch (SQLException e) {
            String message = "Repository Error (sumPayments): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public BigDecimal sumEstimatedCost() {
        String sql = "SELECT COALESCE(SUM(unit_cost * quantity), 0) " +
                "FROM orders o " +
                "WHERE o.is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getBigDecimal(1);
            }
        } catch (SQLException e) {
            String message = "Repository Error (sumEstimatedCost): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }
}
