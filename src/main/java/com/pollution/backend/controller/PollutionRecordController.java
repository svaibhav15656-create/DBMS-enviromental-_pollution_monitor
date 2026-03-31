//PollutionRecordController
package com.pollution.backend.controller;

import com.pollution.backend.model.Violation;
import com.pollution.backend.repository.ViolationRepository;

import com.pollution.backend.model.MonitoringStation;
import com.pollution.backend.model.PollutionRecord;
import com.pollution.backend.repository.MonitoringStationRepository;
import com.pollution.backend.repository.PollutionRecordRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = "*")
public class PollutionRecordController {

    @Autowired
    private PollutionRecordRepository recordRepository;

    @Autowired
    private MonitoringStationRepository stationRepository;

    @Autowired
    private ViolationRepository violationRepository;

    // NEW API — get latest record per station
    @GetMapping("/latest")
    public List<PollutionRecord> getLatestRecords() {

        return recordRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        r -> r.getStation().getId(),
                        r -> r,
                        (oldValue, newValue) -> newValue
                ))
                .values()
                .stream()
                .toList();
    }

    // Add pollution record
    @PostMapping("/{stationId}")
    public PollutionRecord addRecord(@PathVariable Long stationId,
                                     @RequestBody PollutionRecord record) {

        MonitoringStation station = stationRepository.findById(stationId)
                .orElseThrow(() -> new RuntimeException("Station not found"));

        record.setStation(station);

        PollutionRecord savedRecord = recordRepository.save(record);

        checkViolation("PM2.5", record.getPm25(), 60.0, savedRecord);
        checkViolation("PM10", record.getPm10(), 100.0, savedRecord);
        checkViolation("CO", record.getCo(), 2.0, savedRecord);
        checkViolation("NO2", record.getNo2(), 80.0, savedRecord);
        checkViolation("SO2", record.getSo2(), 80.0, savedRecord);

        return savedRecord;
    }

    // Get all records
    @GetMapping
    public List<PollutionRecord> getAllRecords() {
        return recordRepository.findAll();
    }

    // Violation checker
    private void checkViolation(String pollutant,
                                Double value,
                                Double limit,
                                PollutionRecord record) {

        if (value != null && value > limit) {

            Violation violation = new Violation();
            violation.setPollutantType(pollutant);
            violation.setMeasuredValue(value);
            violation.setAllowedLimit(limit);
            violation.setRecord(record);

            if (value > limit * 1.5) {
                violation.setSeverity("HIGH");
            } else {
                violation.setSeverity("MODERATE");
            }

            violationRepository.save(violation);
        }
    }
}