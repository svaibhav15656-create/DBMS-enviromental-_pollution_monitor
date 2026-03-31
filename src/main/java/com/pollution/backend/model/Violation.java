package com.pollution.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "violation")
public class Violation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pollutantType;
    private Double measuredValue;
    private Double allowedLimit;
    private String severity;

    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "record_id", nullable = false)
    private PollutionRecord record;

    public Violation() {
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public String getPollutantType() {
        return pollutantType;
    }

    public void setPollutantType(String pollutantType) {
        this.pollutantType = pollutantType;
    }

    public Double getMeasuredValue() {
        return measuredValue;
    }

    public void setMeasuredValue(Double measuredValue) {
        this.measuredValue = measuredValue;
    }

    public Double getAllowedLimit() {
        return allowedLimit;
    }

    public void setAllowedLimit(Double allowedLimit) {
        this.allowedLimit = allowedLimit;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public PollutionRecord getRecord() {
        return record;
    }

    public void setRecord(PollutionRecord record) {
        this.record = record;
    }
}  