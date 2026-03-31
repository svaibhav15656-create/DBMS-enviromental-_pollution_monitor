package com.pollution.backend.service;
 
import com.pollution.backend.model.WaterRecord;
import com.pollution.backend.model.WaterStation;
import com.pollution.backend.model.WaterViolation;
import com.pollution.backend.repository.WaterRecordRepository;
import com.pollution.backend.repository.WaterStationRepository;
import com.pollution.backend.repository.WaterViolationRepository;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
 
import java.util.List;
import java.util.Random;
 
@Component
public class AutoWaterGenerator {
 
    @Autowired private WaterStationRepository   stationRepository;
    @Autowired private WaterRecordRepository    recordRepository;
    @Autowired private WaterViolationRepository violationRepository;
 
    private final Random random = new Random();
 
    @Scheduled(fixedRate = 5000)
    public void generateWaterData() {
 
        List<WaterStation> stations = stationRepository.findAll();
        if (stations.isEmpty()) return;
 
        for (WaterStation station : stations) {
 
            WaterRecord record = new WaterRecord();
 
            // pH: normal 6.8-7.8, occasionally out of safe range
            double ph = 6.5 + random.nextDouble() * 2.5;
            if (random.nextDouble() < 0.15) ph = random.nextDouble() < 0.5
                    ? 5.0 + random.nextDouble() * 1.4
                    : 8.6 + random.nextDouble() * 1.4;
 
            // Turbidity: normally low, occasional spikes
            double turbidity = random.nextDouble() * 0.8;
            if (random.nextDouble() < 0.2) turbidity = 1.0 + random.nextDouble() * 12.0;
 
            // Dissolved Oxygen: normally 7-9 mg/L
            double dissolvedOxygen = 6.5 + random.nextDouble() * 3.0;
            if (random.nextDouble() < 0.15) dissolvedOxygen = 2.0 + random.nextDouble() * 3.5;
 
            // Nitrates: normally low
            double nitrates = random.nextDouble() * 8.0;
            if (random.nextDouble() < 0.2) nitrates = 10.0 + random.nextDouble() * 15.0;
 
            // TDS: normally 150-400 mg/L
            double tds = 150.0 + random.nextDouble() * 300.0;
            if (random.nextDouble() < 0.15) tds = 500.0 + random.nextDouble() * 600.0;
 
            // Coliform: should be 0, occasionally contaminated
            double coliform = 0.0;
            if (random.nextDouble() < 0.25) coliform = random.nextDouble() * 15.0;
 
            record.setPh(              (double) Math.round(ph              * 100) / 100 );
            record.setTurbidity(       (double) Math.round(turbidity       * 100) / 100 );
            record.setDissolvedOxygen( (double) Math.round(dissolvedOxygen * 100) / 100 );
            record.setNitrates(        (double) Math.round(nitrates        * 100) / 100 );
            record.setTds(             (double) Math.round(tds             *  10) /  10 );
            record.setColiform(        (double) Math.round(coliform        * 100) / 100 );
            record.setStation(station);
 
            WaterRecord saved = recordRepository.save(record);
            checkViolation(saved);
        }
 
        System.out.println("Water quality data generated for " + stations.size() + " stations");
    }
 
    private void checkViolation(WaterRecord r) {
        if (r.getPh() != null) {
            if (r.getPh() < 6.5) save("pH", r.getPh(), 6.5, "MIN", r);
            if (r.getPh() > 8.5) save("pH", r.getPh(), 8.5, "MAX", r);
        }
        if (r.getTurbidity()       != null && r.getTurbidity()       >   1.0) save("Turbidity",        r.getTurbidity(),        1.0,  "MAX", r);
        if (r.getDissolvedOxygen() != null && r.getDissolvedOxygen() <   6.0) save("Dissolved Oxygen", r.getDissolvedOxygen(),  6.0,  "MIN", r);
        if (r.getNitrates()        != null && r.getNitrates()        >  10.0) save("Nitrates",         r.getNitrates(),        10.0,  "MAX", r);
        if (r.getTds()             != null && r.getTds()             > 500.0) save("TDS",              r.getTds(),            500.0,  "MAX", r);
        if (r.getColiform()        != null && r.getColiform()        >   0.0) save("Coliform",         r.getColiform(),         0.0,  "MAX", r);
    }
 
    // FIX: value was incorrectly typed as Object — must be Double
    // so that > and / operators work on it
    private void save(String parameter, Double value, Double limit,
                      String limitType, WaterRecord record) {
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