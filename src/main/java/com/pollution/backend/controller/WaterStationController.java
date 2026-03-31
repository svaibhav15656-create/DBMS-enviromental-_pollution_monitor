//WaterStationController
package com.pollution.backend.controller;
 
import com.pollution.backend.dto.LiveWaterStationDTO;
import com.pollution.backend.model.WaterRecord;
import com.pollution.backend.model.WaterStation;
import com.pollution.backend.model.WaterViolation;
import com.pollution.backend.repository.WaterRecordRepository;
import com.pollution.backend.repository.WaterStationRepository;
import com.pollution.backend.repository.WaterViolationRepository;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
 
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
 
@RestController
@RequestMapping("/api/water-stations")
@CrossOrigin(origins = "*")
public class WaterStationController {
 
    @Autowired private WaterStationRepository   stationRepository;
    @Autowired private WaterRecordRepository    recordRepository;
    @Autowired private WaterViolationRepository violationRepository;
 
    // Add new water station
    @PostMapping
    public WaterStation addStation(@RequestBody WaterStation station) {
        return stationRepository.save(station);
    }
 
    // Get all water stations (basic)
    @GetMapping
    public List<WaterStation> getAllStations() {
        return stationRepository.findAll();
    }
 
    // LIVE water stations — station + latest water record
    @GetMapping("/live")
    public List<LiveWaterStationDTO> getLiveStations() {
        try {
            List<WaterStation> stations = stationRepository.findAll();
 
            // FIX: wrap in try-catch so if water_record table doesn't exist yet,
            // we still return station list with default values instead of 500 error
            Map<Long, WaterRecord> latestByStation;
            try {
                latestByStation = recordRepository.findAll()
                        .stream()
                        .collect(Collectors.toMap(
                                r -> r.getStation().getId(),
                                r -> r,
                                (a, b) -> b.getRecordedAt().isAfter(a.getRecordedAt()) ? b : a
                        ));
            } catch (Exception e) {
                // Table doesn't exist yet — return stations with no readings
                latestByStation = new java.util.HashMap<>();
            }
 
            final Map<Long, WaterRecord> finalMap = latestByStation;
 
            return stations.stream().map(station -> {
                LiveWaterStationDTO dto = new LiveWaterStationDTO();
                dto.id         = station.getId();
                dto.name       = station.getName();
                dto.city       = station.getCity();
                dto.sourceType = station.getSourceType();
                dto.latitude   = station.getLatitude();
                dto.longitude  = station.getLongitude();
 
                WaterRecord latest = finalMap.get(station.getId());
 
                if (latest != null) {
                    dto.ph              = latest.getPh();
                    dto.turbidity       = latest.getTurbidity();
                    dto.dissolvedOxygen = latest.getDissolvedOxygen();
                    dto.nitrates        = latest.getNitrates();
                    dto.tds             = latest.getTds();
                    dto.coliform        = latest.getColiform();
                    dto.lastUpdated     = latest.getRecordedAt();
                    dto.status          = calculateStatus(latest);
 
                } else {
                    dto.ph              = null;
                    dto.turbidity       = null;
                    dto.dissolvedOxygen = null;
                    dto.nitrates        = null;
                    dto.tds             = null;
                    dto.coliform        = null;
                    dto.status          = "safe";
 
                    dto.lastUpdated     = null;
                }
 
                return dto;
            }).toList();
 
        } catch (Exception e) {
            // Return empty list instead of 500
            return new ArrayList<>();
        }
    }
 
    // Get all water violations
    @GetMapping("/violations")
    public List<WaterViolation> getAllViolations() {
        try {
            return violationRepository.findAll()
                    .stream()
                    .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                    .toList();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
 
    // Manual add water record
    @PostMapping("/records/{stationId}")
    public WaterRecord addRecord(@PathVariable Long stationId,
                                 @RequestBody WaterRecord record) {
        WaterStation station = stationRepository.findById(stationId)
                .orElseThrow(() -> new RuntimeException("Water station not found: " + stationId));
        record.setStation(station);
        WaterRecord saved = recordRepository.save(record);
        checkAllViolations(saved);
        return saved;
    }
 
    /* -------- STATUS -------- */
 
    private String calculateStatus(WaterRecord r) {
        if (r.getPh()             != null && (r.getPh() < 6.0 || r.getPh() > 9.0))  return "critical";
        if (r.getTurbidity()      != null && r.getTurbidity()      > 10.0)           return "critical";
        if (r.getDissolvedOxygen()!= null && r.getDissolvedOxygen() < 4.0)           return "critical";
        if (r.getNitrates()       != null && r.getNitrates()       > 20.0)           return "critical";
        if (r.getTds()            != null && r.getTds()            > 1000.0)         return "critical";
        if (r.getColiform()       != null && r.getColiform()       > 10.0)           return "critical";
 
        if (r.getPh()             != null && (r.getPh() < 6.5 || r.getPh() > 8.5))  return "warning";
        if (r.getTurbidity()      != null && r.getTurbidity()      > 1.0)            return "warning";
        if (r.getDissolvedOxygen()!= null && r.getDissolvedOxygen() < 6.0)           return "warning";
        if (r.getNitrates()       != null && r.getNitrates()       > 10.0)           return "warning";
        if (r.getTds()            != null && r.getTds()            > 500.0)          return "warning";
        if (r.getColiform()       != null && r.getColiform()       > 0.0)            return "warning";
 
        return "safe";
    }
 
    private String getSafetyLabel(String status) {
        return switch (status) {
            case "critical" -> "Unsafe to Drink";
            case "warning"  -> "Use with Caution";
            default         -> "Safe to Drink";
        };
    }
 
    /* -------- VIOLATIONS -------- */
 
    private void checkAllViolations(WaterRecord r) {
        if (r.getPh() != null) {
            if (r.getPh() < 6.5) saveViolation("pH", r.getPh(), 6.5, "MIN", r);
            if (r.getPh() > 8.5) saveViolation("pH", r.getPh(), 8.5, "MAX", r);
        }
        if (r.getTurbidity()       != null && r.getTurbidity()       >   1.0) saveViolation("Turbidity",        r.getTurbidity(),        1.0,  "MAX", r);
        if (r.getDissolvedOxygen() != null && r.getDissolvedOxygen() <   6.0) saveViolation("Dissolved Oxygen", r.getDissolvedOxygen(),  6.0,  "MIN", r);
        if (r.getNitrates()        != null && r.getNitrates()        >  10.0) saveViolation("Nitrates",         r.getNitrates(),        10.0,  "MAX", r);
        if (r.getTds()             != null && r.getTds()             > 500.0) saveViolation("TDS",              r.getTds(),            500.0,  "MAX", r);
        if (r.getColiform()        != null && r.getColiform()        >   0.0) saveViolation("Coliform",         r.getColiform(),         0.0,  "MAX", r);
    }
 
    private void saveViolation(String parameter, Double value,
                               Double limit, String limitType,
                               WaterRecord record) {
        WaterViolation v = new WaterViolation();
        v.setParameter(parameter);
        v.setMeasuredValue(value);
        v.setAllowedLimit(limit);
        v.setLimitType(limitType);
        v.setRecord(record);
        double ratio = limitType.equals("MAX") ? value / limit : limit / value;
        v.setSeverity(ratio > 1.5 ? "HIGH" : "MODERATE");
        violationRepository.save(v);
    }
}