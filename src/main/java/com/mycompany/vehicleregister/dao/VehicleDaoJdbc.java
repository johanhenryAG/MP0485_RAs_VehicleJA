package com.mycompany.vehicleregister.dao;

import com.mycompany.vehicleregister.model.Car;
import com.mycompany.vehicleregister.model.Motorbike;
import com.mycompany.vehicleregister.model.Vehicle;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehicleDaoJdbc implements VehicleDao {
    private static final String DATABASE = "MP0485_vehicle";
    private static final String COLUMNS = "brand, model, type, licenseplate, extra";
    private final String serverUrl;
    private final String user;
    private final String password;
    private boolean initialized;

    public VehicleDaoJdbc() {
        this(System.getenv().getOrDefault("VEHICLE_DB_SERVER", "jdbc:mysql://localhost:3306/"),
                System.getenv().getOrDefault("VEHICLE_DB_USER", "root"),
                System.getenv().getOrDefault("VEHICLE_DB_PASSWORD", ""));
    }

    public VehicleDaoJdbc(String serverUrl, String user, String password) {
        this.serverUrl = serverUrl.endsWith("/") ? serverUrl : serverUrl + "/";
        this.user = user;
        this.password = password;
    }

    private synchronized Connection connect() throws SQLException {
        if (!initialized) {
            try (Connection server = DriverManager.getConnection(serverUrl, user, password);
                    Statement statement = server.createStatement()) {
                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE
                        + " CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
            }
            try (Connection database = DriverManager.getConnection(serverUrl + DATABASE, user, password);
                    Statement statement = database.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS vehicles ("
                        + "licenseplate VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL PRIMARY KEY, "
                        + "brand VARCHAR(100) NOT NULL, model VARCHAR(100) NOT NULL, "
                        + "type VARCHAR(20) NOT NULL, extra INT NOT NULL)");
            }
            initialized = true;
        }
        return DriverManager.getConnection(serverUrl + DATABASE, user, password);
    }

    @Override
    public void add(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vehicle.getBrand());
            statement.setString(2, vehicle.getModel());
            statement.setString(3, vehicle.getType());
            statement.setString(4, vehicle.getLicenseplate());
            if (vehicle instanceof Car) {
                statement.setInt(5, ((Car) vehicle).getNumberSeats());
            } else if (vehicle instanceof Motorbike) {
                statement.setInt(5, ((Motorbike) vehicle).getMotorCylinders());
            } else {
                throw new IllegalArgumentException("Unsupported vehicle type");
            }
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<Vehicle> findByLicenseplate(String licenseplate) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM vehicles WHERE licenseplate = ?";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, licenseplate);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(readVehicle(result)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Vehicle> findByType(String type) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM vehicles WHERE type = ? ORDER BY licenseplate";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    vehicles.add(readVehicle(result));
                }
            }
        }
        return vehicles;
    }
    
    @Override
    public List<Vehicle> searchByBrand(String brand) throws SQLException {
        
        List<Vehicle> vehicles = new ArrayList<>();
        
        String sql = "SELECT " + COLUMNS + " FROM vehicles WHERE brand = ? ORDER BY licenseplate";
        
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, brand);
            
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    vehicles.add(readVehicle(result));
                }
            }
        }
        return vehicles;
    }
    
    @Override
    public boolean delete(String licenseplate) throws SQLException {
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM vehicles WHERE licenseplate = ?")) {
            statement.setString(1, licenseplate);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public void deleteAll() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM vehicles");
        }
    }

    private Vehicle readVehicle(ResultSet result) throws SQLException {
        String brand = result.getString("brand");
        String model = result.getString("model");
        String type = result.getString("type");
        String plate = result.getString("licenseplate");
        int extra = result.getInt("extra");
        if ("CAR".equalsIgnoreCase(type)) {
            return new Car(brand, model, type, plate, extra);
        }
        if ("MOTORBIKE".equalsIgnoreCase(type)) {
            return new Motorbike(brand, model, type, plate, extra);
        }
        throw new SQLException("Unknown vehicle type: " + type);
    }
}
