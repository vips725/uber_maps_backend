package com.Uber.matchingservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class RideRequestedEvent {

    private String rideId;
    private String riderId;

    private double pickupAddress;
    private double pickupLongitude;
    private double pickupLatitude;


    private String dropAddress;
    private String dropLongitude;
    private String dropLatitude;

}
