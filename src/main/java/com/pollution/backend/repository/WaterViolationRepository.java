package com.pollution.backend.repository;
 
import com.pollution.backend.model.WaterViolation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
@Repository
public interface WaterViolationRepository extends JpaRepository<WaterViolation, Long> {
}
 