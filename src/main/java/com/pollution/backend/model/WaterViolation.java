package com.pollution.backend.model;
 
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
 
@Entity
@Table(name = "water_violation")
public class WaterViolation {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    private String  parameter;      // e.g. "pH", "Turbidity", "Nitrates"
    private Double  measuredValue;
    private Double  allowedLimit;
    private String  limitType;      // "MAX" or "MIN" (pH has both)
    private String  severity;       // "HIGH" or "MODERATE"
    private LocalDateTime timestamp;
 
    @ManyToOne
    @JoinColumn(name = "water_record_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "station"})
    private WaterRecord record;
 
    public WaterViolation() {
        this.timestamp = LocalDateTime.now();
    }
 
    public Long   getId()            { return id; }
 
    public String getParameter()     { return parameter; }
    public void   setParameter(String parameter) { this.parameter = parameter; }
 
    public Double getMeasuredValue() { return measuredValue; }
    public void   setMeasuredValue(Double measuredValue) { this.measuredValue = measuredValue; }
 
    public Double getAllowedLimit()   { return allowedLimit; }
    public void   setAllowedLimit(Double allowedLimit) { this.allowedLimit = allowedLimit; }
 
    public String getLimitType()     { return limitType; }
    public void   setLimitType(String limitType) { this.limitType = limitType; }
 
    public String getSeverity()      { return severity; }
    public void   setSeverity(String severity) { this.severity = severity; }
 
    public LocalDateTime getTimestamp() { return timestamp; }
 
    public WaterRecord getRecord()   { return record; }
    public void setRecord(WaterRecord record) { this.record = record; }
}