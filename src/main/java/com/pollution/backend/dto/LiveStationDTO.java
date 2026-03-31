//LiveStationDTO
package com.pollution.backend.dto;

import java.time.LocalDateTime;

public class LiveStationDTO {

    public Long id;
    public String name;
    public String city;
    public Double latitude;
    public Double longitude;

    public Double pm25;
    public String status;
    public LocalDateTime lastUpdated;
}