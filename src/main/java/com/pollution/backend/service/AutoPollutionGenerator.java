package com.pollution.backend.service;

import com.pollution.backend.model.MonitoringStation;
import com.pollution.backend.model.PollutionRecord;
import com.pollution.backend.repository.MonitoringStationRepository;
import com.pollution.backend.repository.PollutionRecordRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class AutoPollutionGenerator {

    @Autowired
    private MonitoringStationRepository stationRepository;

    @Autowired
    private PollutionRecordRepository recordRepository;

    private final Random random = new Random();

    // Runs every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void generateLiveData() {

        List<MonitoringStation> stations = stationRepository.findAll();

        for (MonitoringStation station : stations) {

            PollutionRecord record = new PollutionRecord();

            // generate realistic pollution values
            double pm25 = 40 + random.nextDouble() * 120;

            record.setPm25(pm25);
            record.setPm10(pm25 + random.nextDouble() * 30);
            record.setCo(0.5 + random.nextDouble() * 3);
            record.setNo2(20 + random.nextDouble() * 80);
            record.setSo2(10 + random.nextDouble() * 50);

            record.setStation(station);

            recordRepository.save(record);
        }

        System.out.println("Live pollution data generated");
    }
}