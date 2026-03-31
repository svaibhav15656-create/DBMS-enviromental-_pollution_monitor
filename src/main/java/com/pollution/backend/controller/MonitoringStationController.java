//MonitoringStationController
package com.pollution.backend.controller;

import com.pollution.backend.model.MonitoringStation;
import com.pollution.backend.model.PollutionRecord;
import com.pollution.backend.repository.MonitoringStationRepository;
import com.pollution.backend.repository.PollutionRecordRepository;
import com.pollution.backend.dto.LiveStationDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@CrossOrigin(origins = "*")
public class MonitoringStationController {

    @Autowired
    private MonitoringStationRepository stationRepository;

    @Autowired
    private PollutionRecordRepository recordRepository;

    // -----------------------------
    // Add new station
    // -----------------------------
    @PostMapping
    public MonitoringStation addStation(@RequestBody MonitoringStation station) {
        return stationRepository.save(station);
    }

    // -----------------------------
    // Get all stations (basic info)
    // -----------------------------
    @GetMapping
    public List<MonitoringStation> getAllStations() {
        return stationRepository.findAll();
    }

    // -----------------------------
    // LIVE stations API
    // station + latest pollution
    // -----------------------------
    @GetMapping("/live")
    public List<LiveStationDTO> getLiveStations() {

        List<MonitoringStation> stations = stationRepository.findAll();

        return stations.stream().map(station -> {

            LiveStationDTO dto = new LiveStationDTO();

            dto.id = station.getId();
            dto.name = station.getName();
            dto.city = station.getCity();
            dto.latitude = station.getLatitude();
            dto.longitude = station.getLongitude();

            // Find latest pollution record
            PollutionRecord latest = recordRepository.findAll()
                    .stream()
                    .filter(r -> r.getStation().getId().equals(station.getId()))
                    .reduce((first, second) -> second)
                    .orElse(null);

            if (latest != null) {
                dto.pm25 = latest.getPm25();
                dto.lastUpdated = latest.getRecordedAt();

                // Status based on PM2.5
                if (dto.pm25 <= 60) dto.status = "safe";
                else if (dto.pm25 <= 100) dto.status = "warning";
                else dto.status = "critical";

            } else {
                dto.pm25 = 0.0;
                dto.status = "safe";
                dto.lastUpdated = null;
            }

            return dto;

        }).toList();
    }
}