package com.pollution.backend.repository;
 
import com.pollution.backend.model.WaterStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
@Repository
public interface WaterStationRepository extends JpaRepository<WaterStation, Long> {
}
 