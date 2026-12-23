package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.User;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserRepositoryImpl implements UserRepository {
    private final DbConnection dbConnection;

    public UserRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(User user) {
        String sql = "INSERT INTO users (username, password, email, role) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getRole());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (save): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived " +
                "FROM users " +
                "WHERE username = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapUser(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findByUsername): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public boolean adminExists() {
        String sql = "SELECT COUNT(*) " +
                "FROM users " +
                "WHERE role = 'ADMIN' " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Missing aggregate result.");
                }
                return rows.getInt(1) > 0;
            }
        } catch (SQLException e) {
            String message = "Repository Error (adminExists): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived " +
                "FROM users " +
                "WHERE id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapUser(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findById): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<User> findAllActive() {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived " +
                "FROM users " +
                "WHERE is_archived = 0 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<User> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapUser(rows));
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
    public List<User> findAllArchived() {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived " +
                "FROM users " +
                "WHERE is_archived = 1 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<User> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapUser(rows));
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
    public boolean archiveById(int id) {
        String sql = "UPDATE users " +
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
        String sql = "UPDATE users " +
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

    private User mapUser(ResultSet rows) throws SQLException {
        return new User(
                rows.getInt("id"),
                rows.getString("username"),
                rows.getString("password"),
                rows.getString("email"),
                rows.getString("role"),
                rows.getTimestamp("created_at").toLocalDateTime(),
                rows.getBoolean("is_archived")
        );
    }
}
