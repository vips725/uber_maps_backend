package com.Uber.ride_service.event;


// event published to kafka
//matching service consumes the event Topic ride.requested

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RideRequestedEvent {

    private String rideId;
    private String riderId;

    private String pickupAddress;
    private String pickupLongitude;
    private String pickupLatitude;


    private String dropAddress;
    private String dropLongitude;
    private String dropLatitude;


    public RideRequestedEvent(String id, String riderId, double pickupLatitude, double pickupLongitude, String pickupAddress, String dropAddress, double dropLatitude, double dropLongitude) {
    }
}
