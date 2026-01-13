package com.ashu.vhd.service.jpa;

import com.ashu.vhd.models.jpa.VehicleJpaEntity;
import com.ashu.vhd.repository.jpa.VehicleJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleJpaService {

    @Autowired
    private VehicleJpaRepository repo;

    public VehicleJpaEntity create(VehicleJpaEntity e) {
        return repo.save(e);
    }

    public List<VehicleJpaEntity> getAll() {
        return repo.findAll();
    }

    public VehicleJpaEntity getById(Long id) {
        return repo.findById(id).orElse(null);
    }
}
