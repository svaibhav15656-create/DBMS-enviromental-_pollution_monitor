package com.pollution.backend.repository;
 
import com.pollution.backend.model.WaterRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
@Repository
public interface WaterRecordRepository extends JpaRepository<WaterRecord, Long> {
}
 