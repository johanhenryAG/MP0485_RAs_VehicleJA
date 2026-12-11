package com.mycompany.vehicleregister.dao;

import com.mycompany.vehicleregister.model.Vehicle;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface VehicleDao {
    void add(Vehicle vehicle) throws SQLException;
    
    Optional<Vehicle> findByLicenseplate(String licenseplate) throws SQLException;
    
    List<Vehicle> findByType(String type) throws SQLException;
    
    boolean delete(String licenseplate) throws SQLException;
    
    void deleteAll() throws SQLException;
    
    List<Vehicle> searchByBrand(String brand) throws SQLException;
    
}
