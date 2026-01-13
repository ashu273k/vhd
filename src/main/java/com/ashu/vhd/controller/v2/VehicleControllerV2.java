package com.ashu.vhd.controller.v2;

import com.ashu.vhd.dto.VehicleRequestDTO;
import com.ashu.vhd.dto.VehicleResponseDTO;
import com.ashu.vhd.mapper.VehicleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ashu.vhd.service.VehicleService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v2/vehicles")
public class VehicleControllerV2 {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<VehicleResponseDTO>> getAllVehicles() {

        List<VehicleResponseDTO> list = vehicleService.getAll().stream().map(VehicleMapper::toDTO).collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> createVehicle(@RequestBody VehicleRequestDTO vehicleRequestDTO) {
        var entity = VehicleMapper.toEntity(vehicleRequestDTO); // DTO and converting it to vehicle entity
        var created = vehicleService.create(entity); // entity to vehicleService
        var response = VehicleMapper.toDTO(created);

        return ResponseEntity.ok(response);

    }


}
