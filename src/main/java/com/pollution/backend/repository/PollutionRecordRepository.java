package com.pollution.backend.repository;

import com.pollution.backend.model.PollutionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PollutionRecordRepository 
        extends JpaRepository<PollutionRecord, Long> {
}