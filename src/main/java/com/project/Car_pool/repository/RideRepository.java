package com.project.Car_pool.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.project.Car_pool.model.Ride;
import com.project.Car_pool.model.User;

public interface RideRepository extends JpaRepository<Ride, Long> {

	List<Ride> findByActiveTrue();
	
	@Query("SELECT r.driver FROM Ride r WHERE r.active = true")
	List<User> findDriversWithActiveRides();

}
