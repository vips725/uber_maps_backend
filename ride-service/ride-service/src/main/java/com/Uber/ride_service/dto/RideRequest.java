package com.Uber.ride_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class RideRequest {

    @NotNull(message = "Rider ID is required")
    private String riderId;

    @NotNull(message = "Pickup latitude is required")
    private double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    private double pickupLongitude;

    @Size(min = 3, max = 255, message = "Pickup address must be between 3 and 255 characters")
    private String pickupAddress;

    @NotNull(message = "Drop latitude is required")
    private double dropLatitude;

    @NotNull(message = "Drop longitude is required")
    private double dropLongitude;

    @Size(min = 3, max = 255, message = "Drop address must be between 3 and 255 characters")
    private String dropAddress;

    // getters and setters (or use Lombok @Data)
}
