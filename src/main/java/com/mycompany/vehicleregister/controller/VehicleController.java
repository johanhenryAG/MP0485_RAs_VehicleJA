package com.mycompany.vehicleregister.controller;

import com.mycompany.vehicleregister.dao.VehicleDao;
import com.mycompany.vehicleregister.dao.VehicleDaoJdbc;
import com.mycompany.vehicleregister.model.Vehicle;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VehicleController {
    private final VehicleDao dao;

    public VehicleController() {
        this(new VehicleDaoJdbc());
    }

    public VehicleController(VehicleDao dao) {
        this.dao = dao;
    }

    public void add(Vehicle vehicle) throws SQLException {
        dao.add(vehicle);
    }

    public Optional<Vehicle> findByLicenseplate(String licenseplate) throws SQLException {
        return dao.findByLicenseplate(licenseplate);
    }

    public List<Vehicle> findByType(String type) throws SQLException {
        return dao.findByType(type);
    }
    
    public List<Vehicle> searchByBrand(String brand) throws SQLException {
        return dao.searchByBrand(brand);
    }

    public boolean delete(String licenseplate) throws SQLException {
        return dao.delete(licenseplate);
    }

    public void deleteAll() throws SQLException {
        dao.deleteAll();
    }
}
