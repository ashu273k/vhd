package com.ashu.vhd.repository.jpa;

import com.ashu.vhd.models.jpa.VehicleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleJpaRepository extends JpaRepository<VehicleJpaEntity, Long> {
}
