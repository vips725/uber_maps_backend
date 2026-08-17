package com.Uber.ride_service.dto;

import com.Uber.ride_service.model.RideStatus;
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
    private String pickupLongitude;
    private String pickupLatitude;
    private String dropAddress;
    private String dropLongitude;
    private String dropLatitude;
    private double estimatedFare;
    private double actualFare;
    private String status;   // or use RideStatus enum directly
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public RideResponse(String id, String riderId, double pickupLatitude, double pickupLongitude, String pickupAddress, String dropAddress, double dropLatitude, double dropLongitude, RideStatus status, double estimatedFare) {
    }

    // getters and setters (or use Lombok @Data)
}
