package com.pollution.backend.model;
 
import jakarta.persistence.*;
 
@Entity
@Table(name = "water_station")
public class WaterStation {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false)
    private String name;
 
    private String location;
    private String city;
    private String state;
    private String sourceType; // e.g. "River", "Reservoir", "Groundwater", "Tap"
 
    private Double latitude;
    private Double longitude;
 
    public WaterStation() {}
 
    public WaterStation(String name, String location, String city,
                        String state, String sourceType,
                        Double latitude, Double longitude) {
        this.name       = name;
        this.location   = location;
        this.city       = city;
        this.state      = state;
        this.sourceType = sourceType;
        this.latitude   = latitude;
        this.longitude  = longitude;
    }
 
    public Long   getId()          { return id; }
    public String getName()        { return name; }
    public void   setName(String name) { this.name = name; }
 
    public String getLocation()    { return location; }
    public void   setLocation(String location) { this.location = location; }
 
    public String getCity()        { return city; }
    public void   setCity(String city) { this.city = city; }
 
    public String getState()       { return state; }
    public void   setState(String state) { this.state = state; }
 
    public String getSourceType()  { return sourceType; }
    public void   setSourceType(String sourceType) { this.sourceType = sourceType; }
 
    public Double getLatitude()    { return latitude; }
    public void   setLatitude(Double latitude) { this.latitude = latitude; }
 
    public Double getLongitude()   { return longitude; }
    public void   setLongitude(Double longitude) { this.longitude = longitude; }
}