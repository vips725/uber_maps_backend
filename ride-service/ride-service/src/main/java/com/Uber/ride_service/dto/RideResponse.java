package com.Uber.ride_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class RideResponse {

    private String id;
    private String riderId;
    private String driverId;
    private String pickupAddress;
    private String dropAddress;
    private double estimatedFare;
    private double actualFare;
    private String status;   // or use RideStatus enum directly
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    // getters and setters (or use Lombok @Data)
}
