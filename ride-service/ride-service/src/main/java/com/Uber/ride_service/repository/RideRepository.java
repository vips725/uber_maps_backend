package com.Uber.ride_service.repository;

import com.Uber.ride_service.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride,String> {

    List<Ride> findByIdOrderByCreatedAtDesc(String rideId);


}
