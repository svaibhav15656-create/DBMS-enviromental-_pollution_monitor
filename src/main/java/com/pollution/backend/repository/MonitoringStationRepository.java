package com.pollution.backend.repository;

import com.pollution.backend.model.MonitoringStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoringStationRepository 
        extends JpaRepository<MonitoringStation, Long> {
}