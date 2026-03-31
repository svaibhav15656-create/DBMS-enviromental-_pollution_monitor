package com.pollution.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pollution_record")
public class PollutionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double pm25;
    private Double pm10;
    private Double co;
    private Double no2;
    private Double so2;

    private LocalDateTime recordedAt;

    // Many records belong to ONE station
    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private MonitoringStation station;

    public PollutionRecord() {
        this.recordedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public Double getPm25() {
        return pm25;
    }

    public void setPm25(Double pm25) {
        this.pm25 = pm25;
    }

    public Double getPm10() {
        return pm10;
    }

    public void setPm10(Double pm10) {
        this.pm10 = pm10;
    }

    public Double getCo() {
        return co;
    }

    public void setCo(Double co) {
        this.co = co;
    }

    public Double getNo2() {
        return no2;
    }

    public void setNo2(Double no2) {
        this.no2 = no2;
    }

    public Double getSo2() {
        return so2;
    }

    public void setSo2(Double so2) {
        this.so2 = so2;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public MonitoringStation getStation() {
        return station;
    }

    public void setStation(MonitoringStation station) {
        this.station = station;
    }
}