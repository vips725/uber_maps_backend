package com.Uber.locationservice.service;

import com.Uber.locationservice.dto.DriverLocationRequest;
import com.Uber.locationservice.dto.NearByDriverResonponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.connection.RedisGeoCommands;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String DRIVERS_GEO_KEY = "drivers_locations";

    public void updateDriverLocation(DriverLocationRequest driverLocationRequest) {
        log.info("Updating location for driver: {}", driverLocationRequest.getDriverId());

        Point driverPoint = new Point(
                driverLocationRequest.getLongitude(),
                driverLocationRequest.getLatitude()
        );

        redisTemplate.opsForGeo().add(
                DRIVERS_GEO_KEY,
                driverPoint,
                driverLocationRequest.getDriverId()
        );

        log.info("Updated location of driver: {}", driverLocationRequest.getDriverId());
    }

    // Finds nearby drivers, calls matching drivers
    public List<NearByDriverResonponse> findNearbyDrivers(double latitude, double longitude, double radiusInKm) {
        log.info("Finding drivers near lat: {} long: {} within {} Km", latitude, longitude, radiusInKm);

        Circle searchArea = new Circle(
                new Point(longitude, latitude),
                new Distance(radiusInKm, Metrics.KILOMETERS)
        );

        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs
                .newGeoRadiusArgs()
                .includeCoordinates()
                .includeDistance()
                .sortAscending()
                .limit(10);

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(DRIVERS_GEO_KEY, searchArea, args);

        // Convert results into your DTO list
        return results.getContent().stream()
                .map(r -> new NearByDriverResonponse(
                        r.getContent().getName(),
                        r.getDistance().getValue(),
                        r.getContent().getPoint().getX(),
                        r.getContent().getPoint().getY()
                ))
                .collect(Collectors.toList());


    }
    public void removeDriver(String driverId){
        log.info("Removing Driver: {}" , driverId);
        redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY , driverId);
        
    }
}
