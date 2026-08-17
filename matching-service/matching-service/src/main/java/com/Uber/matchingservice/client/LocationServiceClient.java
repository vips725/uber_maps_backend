package com.Uber.matchingservice.client;


import com.Uber.matchingservice.dto.NearByDriverResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

@FeignClient(name = "Location-Service" , url = "${location.service.url}")
public class LocationServiceClient {

    @GetMapping("/api/v1/locations/drivers/nearby")
    public List<NearByDriverResponse> getNearByDrivers(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam double radius
    ) {
        return null;
    }
}
