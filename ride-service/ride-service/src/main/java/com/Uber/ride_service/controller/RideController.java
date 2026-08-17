package com.Uber.ride_service.controller;
import com.Uber.ride_service.dto.RideRequest;
import com.Uber.ride_service.dto.RideResponse;
import com.Uber.ride_service.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
@Slf4j
@RequiredArgsConstructor

public class RideController {

    private final RideService rideService;
    @PostMapping("/request")
    public ResponseEntity<RideResponse> requestRide(
            @Valid @RequestBody RideRequest rideRequest){
        log.info("Ride request received from rider:{}",rideRequest.getRiderId());
        return ResponseEntity.status(HttpStatus.CREATED).body(rideService.requestRide(rideRequest));
    }
    @GetMapping("/rider/{riderId}")
    public ResponseEntity<RideResponse> getRideById(
            @PathVariable String rideId){
        return ResponseEntity.ok(rideService.getRideById(rideId));
    }
    @GetMapping("/rider/{riderId}/rides")
    public ResponseEntity<List<RideResponse>> getRidesByRiderId(@PathVariable String riderId) {
        List<RideResponse> responses = rideService.getRidesByRiderId(riderId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{rideId}/start")
    public ResponseEntity<RideResponse> startRide(
            @PathVariable String rideId){
        return ResponseEntity.ok(rideService.startRide(rideId));
    }
    @PutMapping("/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(
            @PathVariable String rideId){
        return ResponseEntity.ok(rideService.completeRide(rideId));
    }
    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponse> cancelRide(
            @PathVariable String rideId){
        return ResponseEntity.ok(rideService.cancelRide(rideId));
    }
}

