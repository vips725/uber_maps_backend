package com.Uber.locationservice.controller;

import com.Uber.locationservice.dto.DriverLocationRequest;
import com.Uber.locationservice.dto.NearByDriverResonponse;
import com.Uber.locationservice.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@Slf4j
@RequiredArgsConstructor


public class LocationController {
    private final LocationService locationService;
    //driver phone call this every 3 second
    @PostMapping("/drivers/update")
    public ResponseEntity<String> updateDriverLocation(@RequestBody DriverLocationRequest driverLocationRequest){
        locationService.updateDriverLocation(driverLocationRequest);
        return ResponseEntity.ok("Driver location updated");
    }
    //when ride is requested matching service is called
    @GetMapping("/drivers/nearby")
    public ResponseEntity<List<NearByDriverResonponse>> getNearByDivers(
        @RequestParam double latitude,
        @RequestParam double longitude,
        @RequestParam (defaultValue = "5.0") double radius){

            return ResponseEntity.ok(locationService.findNearbyDrivers(latitude , longitude ,radius));
    }
    //when driver is offline
    @DeleteMapping("/drivers/{driverID}")
    public ResponseEntity<String> removeDriver(@PathVariable String driverID){
            locationService.removeDriver(driverID);
            return ResponseEntity.ok("Driver removed");
    }
}
