package com.digital_lending.risk_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.risk_service.entity.RiskEntity;

public interface RiskRepository extends JpaRepository<RiskEntity, Long> {
    
}
