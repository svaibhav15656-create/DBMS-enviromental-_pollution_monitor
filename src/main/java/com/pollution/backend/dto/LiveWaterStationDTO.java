package com.pollution.backend.dto;
 
import java.time.LocalDateTime;
 
public class LiveWaterStationDTO {
 
    public Long   id;
    public String name;
    public String city;
    public String sourceType;
    public Double latitude;
    public Double longitude;
 
    // Water quality parameters
    public Double ph;
    public Double turbidity;
    public Double dissolvedOxygen;
    public Double nitrates;
    public Double tds;
    public Double coliform;
 
    // Overall safety status: "safe", "warning", "critical"
    public String status;
    public String safetyLabel;   // human-readable: "Safe to Drink", "Use with Caution", "Unsafe"
 
    public LocalDateTime lastUpdated;
}
 