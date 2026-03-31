package com.pollution.backend.model;
 
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
 
@Entity
@Table(name = "water_record")
public class WaterRecord {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    private Double ph;
    private Double turbidity;
    private Double dissolvedOxygen;
    private Double nitrates;
    private Double tds;
    private Double coliform;
    private LocalDateTime recordedAt;
 
    @ManyToOne
    @JoinColumn(name = "water_station_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private WaterStation station;
 
    public WaterRecord() {
        this.recordedAt = LocalDateTime.now();
    }
 
    public Long getId() {
        return id;
    }
 
    public Double getPh() {
        return ph;
    }
    public void setPh(Double ph) {
        this.ph = ph;
    }
 
    public Double getTurbidity() {
        return turbidity;
    }
    public void setTurbidity(Double turbidity) {
        this.turbidity = turbidity;
    }
 
    public Double getDissolvedOxygen() {
        return dissolvedOxygen;
    }
    public void setDissolvedOxygen(Double dissolvedOxygen) {
        this.dissolvedOxygen = dissolvedOxygen;
    }
 
    public Double getNitrates() {
        return nitrates;
    }
    public void setNitrates(Double nitrates) {
        this.nitrates = nitrates;
    }
 
    public Double getTds() {
        return tds;
    }
    public void setTds(Double tds) {
        this.tds = tds;
    }
 
    public Double getColiform() {
        return coliform;
    }
    public void setColiform(Double coliform) {
        this.coliform = coliform;
    }
 
    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
 
    public WaterStation getStation() {
        return station;
    }
    public void setStation(WaterStation station) {
        this.station = station;
    }
}
 