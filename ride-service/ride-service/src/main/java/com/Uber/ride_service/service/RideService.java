package com.Uber.ride_service.service;

import com.Uber.ride_service.dto.RideRequest;
import com.Uber.ride_service.dto.RideResponse;
import com.Uber.ride_service.event.RideRequestedEvent;
import com.Uber.ride_service.model.Ride;
import com.Uber.ride_service.model.RideStatus;
import com.Uber.ride_service.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RideService {

    private final RideRepository rideRepository;
    private final KafkaTemplate<String, RideRequestedEvent> kafkaTemplate;

    private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

    // Create ride in DB with REQUESTED status
    public RideResponse requestRide(RideRequest request) {
        log.info("New ride request from rider: {}", request.getRiderId());

        // Step 1: Build Ride entity from request
        Ride ride = new Ride();
        ride.setRiderId(request.getRiderId());
        ride.setPickupLongitude(request.getPickupLongitude());
        ride.setPickupLatitude(request.getPickupLatitude());
        ride.setPickupAddress(request.getPickupAddress());
        ride.setDropAddress(request.getDropAddress());
        ride.setDropLatitude(request.getDropLatitude());
        ride.setDropLongitude(request.getDropLongitude());
        ride.setStatus(RideStatus.REQUESTED);
        ride.setEstimatedFare(calculateEstimateFare(request));

        // Step 2: Save to DB
        Ride savedRide = rideRepository.save(ride);

        // Step 3: Publish event to Kafka
        RideRequestedEvent event = new RideRequestedEvent(
                savedRide.getId(),
                savedRide.getRiderId(),
                savedRide.getPickupLatitude(),
                savedRide.getPickupLongitude(),
                savedRide.getPickupAddress(),
                savedRide.getDropAddress(),
                savedRide.getDropLatitude(),
                savedRide.getDropLongitude()
        );

        kafkaTemplate.send(RIDE_REQUESTED_TOPIC, savedRide.getId(), event);
        log.info("Ride Requested event published to Kafka for ride: {}", savedRide.getId());

        // Step 4: Update status to MATCHING and save again
        savedRide.setStatus(RideStatus.MATCHING);
        rideRepository.save(savedRide);

        // Step 5: Return response DTO
        return mapToResponse(savedRide);
    }
    public void updateRideWithDriver(String rideId , String driverId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(()->new RuntimeException("Ride not Found"));
        ride.setDriverId((driverId));
        ride.setStatus(RideStatus.ACCEPTED);
        rideRepository.save(ride);
    }

    public RideResponse startRide(String rideId){
        Ride ride = rideRepository.findById(rideId).orElseThrow(()->new RuntimeException("Ride not Found, current status is:"));
        if(ride.getStatus()!=RideStatus.ACCEPTED){
            throw new RuntimeException("Ride cannot be started"+ride.getStatus());
        }
        ride.setStatus((RideStatus.RIDE_STARTED));
        ride.setStartedAt(LocalDateTime.now());
        rideRepository.save(ride);

        return mapToResponse(ride);
    }

    public RideResponse completeRide(String rideId){
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(()-> new RuntimeException("Ride not Found"));
        if(ride.getStatus()!=RideStatus.RIDE_STARTED){
            throw new RuntimeException("Rided cannot be completed , Current status"+ride.getStatus());
        }
        ride.setStatus(RideStatus.COMPLETED);
        ride.setStartedAt(LocalDateTime.now());
        ride.setActualFare(ride.getEstimatedFare());
        rideRepository.save(ride);

        return mapToResponse(ride);
    }
    public RideResponse cancelRide(String rideId){
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(()-> new RuntimeException("Ride not Found"));
        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);

        return mapToResponse(ride);
    }

    public RideResponse getRideById(String rideId){
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(()->new RuntimeException("Ride not found"));
        return mapToResponse(ride);
    }

    public List<RideResponse> getRidesByRider(String rideId) {
        return rideRepository.findByIdOrderByCreatedAtDesc(rideId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    // Helper method to convert Ride entity to RideResponse DTO
    private RideResponse mapToResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getRiderId(),
                ride.getPickupLatitude(),
                ride.getPickupLongitude(),
                ride.getPickupAddress(),
                ride.getDropAddress(),
                ride.getDropLatitude(),
                ride.getDropLongitude(),
                ride.getStatus(),
                ride.getEstimatedFare()
        );
    }

    // Dummy fare calculation method (implement your logic here)
    private double calculateEstimateFare(RideRequest request) {
        // Simplified Haversine distance calculation
        double lat1 = Math.toRadians(request.getPickupLatitude());
        double lon1 = Math.toRadians(request.getPickupLongitude());
        double lat2 = Math.toRadians(request.getDropLatitude());
        double lon2 = Math.toRadians(request.getDropLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(a));
        double distanceKm = 6371 * c; // Earth radius in km

        // Base fare: 50Rs + 12Rs per km
        double fare = 50 + (distanceKm * 12);

        // Round to 2 decimal places
        return Math.round(fare * 100.0) / 100.0;
    }

}
