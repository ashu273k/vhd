package com.ashu.vhd.controller.v1;

import com.ashu.vhd.models.Vehicle;
import com.ashu.vhd.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleControllerV1 {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping("/")
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAll();
    }

    @GetMapping("/{id}")
    private ResponseEntity<Vehicle> getVehicleById(@PathVariable String id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(vehicle);
    }

    @PostMapping()
    public ResponseEntity<Vehicle> saveVehicle(@RequestBody Vehicle vehicle) {
        Vehicle savedVehicle = vehicleService.create(vehicle);
        return ResponseEntity.ok(savedVehicle);
    }
}
