package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ServiceRepositoryImpl implements ServiceRepository {
    private final DbConnection dbConnection;

    public ServiceRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean saveService(Service service) {
        String sql = "INSERT INTO services (name, base_price, base_cost) " +
                "VALUES (?, ?, ?)";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, service.getName());
            statement.setBigDecimal(2, service.getBasePrice());
            statement.setBigDecimal(3, service.getBaseCost());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (saveService): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean updateService(Service service) {
        String sql = "UPDATE services " +
                "SET name = ?, base_price = ?, base_cost = ? " +
                "WHERE id = ? " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, service.getName());
            statement.setBigDecimal(2, service.getBasePrice());
            statement.setBigDecimal(3, service.getBaseCost());
            statement.setInt(4, service.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (updateService): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public Service findServiceById(int id) {
        String sql = "SELECT id, name, base_price, base_cost, is_archived " +
                "FROM services " +
                "WHERE id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapService(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findServiceById): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<Service> findAllActive() {
        String sql = "SELECT id, name, base_price, base_cost, is_archived " +
                "FROM services " +
                "WHERE is_archived = 0 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet rows = statement.executeQuery()) {
                List<Service> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapService(rows));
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
    public boolean archiveService(int id) {
        String sql = "UPDATE services " +
                "SET is_archived = 1 " +
                "WHERE id = ? " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (archiveService): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean restoreService(int id) {
        String sql = "UPDATE services " +
                "SET is_archived = 0 " +
                "WHERE id = ? " +
                "AND is_archived = 1";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (restoreService): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean saveOption(ServiceOption serviceOption) {
        String sql = "INSERT INTO service_options (service_id, option_type, name, add_price, add_cost) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, serviceOption.getServiceId());
            statement.setString(2, serviceOption.getOptionType());
            statement.setString(3, serviceOption.getName());
            statement.setBigDecimal(4, serviceOption.getAddPrice());
            statement.setBigDecimal(5, serviceOption.getAddCost());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (saveOption): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean updateOption(ServiceOption serviceOption) {
        String sql = "UPDATE service_options " +
                "SET name = ?, add_price = ?, add_cost = ? " +
                "WHERE id = ? " +
                "AND is_archived = 0 " +
                "AND service_id = ? " +
                "AND option_type = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, serviceOption.getName());
            statement.setBigDecimal(2, serviceOption.getAddPrice());
            statement.setBigDecimal(3, serviceOption.getAddCost());
            statement.setInt(4, serviceOption.getId());
            statement.setInt(5, serviceOption.getServiceId());
            statement.setString(6, serviceOption.getOptionType());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (updateOption): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public ServiceOption findOptionById(int id) {
        String sql = "SELECT id, service_id, option_type, name, add_price, add_cost, is_archived " +
                "FROM service_options " +
                "WHERE id = ?";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapServiceOption(rows) : null;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findOptionById): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public List<ServiceOption> findOptionsByServiceAndType(int serviceId, String type) {
        String sql = "SELECT id, service_id, option_type, name, add_price, add_cost, is_archived " +
                "FROM service_options " +
                "WHERE service_id = ? " +
                "AND option_type = ? " +
                "AND is_archived = 0 " +
                "ORDER BY id";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, serviceId);
            statement.setString(2, type);
            try (ResultSet rows = statement.executeQuery()) {
                List<ServiceOption> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(mapServiceOption(rows));
                }
                return results;
            }
        } catch (SQLException e) {
            String message = "Repository Error (findOptionsByServiceAndType): " + e.getMessage();
            System.out.println(message);
            throw new IllegalStateException(message, e);
        }
    }

    @Override
    public boolean archiveOption(int id) {
        String sql = "UPDATE service_options " +
                "SET is_archived = 1 " +
                "WHERE id = ? " +
                "AND is_archived = 0";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (archiveOption): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    @Override
    public boolean restoreOption(int id) {
        String sql = "UPDATE service_options " +
                "SET is_archived = 0 " +
                "WHERE id = ? " +
                "AND is_archived = 1";
        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            String message = "Repository Error (restoreOption): " + e.getMessage();
            System.out.println(message);
            return false;
        }
    }

    private Service mapService(ResultSet rows) throws SQLException {
        return new Service(
                rows.getInt("id"),
                rows.getString("name"),
                rows.getBigDecimal("base_price"),
                rows.getBigDecimal("base_cost"),
                rows.getBoolean("is_archived")
        );
    }

    private ServiceOption mapServiceOption(ResultSet rows) throws SQLException {
        return new ServiceOption(
                rows.getInt("id"),
                rows.getInt("service_id"),
                rows.getString("option_type"),
                rows.getString("name"),
                rows.getBigDecimal("add_price"),
                rows.getBigDecimal("add_cost"),
                rows.getBoolean("is_archived")
        );
    }
}
