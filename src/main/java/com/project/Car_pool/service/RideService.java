package com.project.Car_pool.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.Car_pool.dto.RideRequestDTO;
import com.project.Car_pool.dto.RideResponseDTO;
import com.project.Car_pool.model.Ride;
import com.project.Car_pool.model.Role;
import com.project.Car_pool.model.User;
import com.project.Car_pool.repository.RideRepository;
import com.project.Car_pool.repository.UserRepository;
@Service
public class RideService {
	@Autowired
	private RideRepository rideRepository;
	@Autowired
    private UserRepository userRepository;
 
	public Ride createRide(RideRequestDTO rideRequest) {
	    Optional<User> userOpt = userRepository.findById(rideRequest.getDriverId());
	    if (userOpt.isEmpty()) {
	        throw new RuntimeException("User not found with ID: " + rideRequest.getDriverId());
	    }

	    User user = userOpt.get();

	    if (user.getRole() == Role.DRIVER) {
	        // Normal flow: driver creates their own ride
	        Ride ride = new Ride();
	        ride.setOrigin(rideRequest.getOrigin());
	        ride.setDestination(rideRequest.getDestination());
	        ride.setRideTime(rideRequest.getRideTime());
	        ride.setAvailableSeats(rideRequest.getAvailableSeats());
	        ride.setDriver(user);
	        ride.setActive(true);
	        return rideRepository.save(ride);
	    } 
	    else if (user.getRole() == Role.PASSENGER) {
	        // Find all drivers
	        List<User> drivers = userRepository.findByRole(Role.DRIVER);

	        // Find drivers who already have active rides
	        List<User> busyDrivers = rideRepository.findDriversWithActiveRides();

	        // Filter out busy drivers
	        List<User> availableDrivers = drivers.stream()
	                .filter(d -> !busyDrivers.contains(d))
	                .toList();

	        if (availableDrivers.isEmpty()) {
	            throw new RuntimeException("No drivers available right now.");
	        }

	        // Pick the first available driver (could add logic to pick nearest, etc.)
	        User assignedDriver = availableDrivers.get(0);

	        Ride ride = new Ride();
	        ride.setOrigin(rideRequest.getOrigin());
	        ride.setDestination(rideRequest.getDestination());
	        ride.setRideTime(rideRequest.getRideTime());
	        ride.setAvailableSeats(rideRequest.getAvailableSeats());
	        ride.setDriver(assignedDriver);
	        ride.setActive(true);

	        return rideRepository.save(ride);
	    }

	    throw new RuntimeException("Invalid user role.");
	}

	
	 public List<RideResponseDTO> getAllActiveRides() {
		 List<Ride> rides = rideRepository.findByActiveTrue();

		    rides.forEach(ride -> {
		        if (ride.getRideTime().isBefore(LocalDateTime.now()) || ride.getAvailableSeats() <= 0) {
		            ride.setActive(false);
		            rideRepository.save(ride);
		        }
		    });

		    return rides.stream()
		            .filter(Ride::isActive) // ensure only still-active rides are returned
		            .map(this::toDTO)
		            .collect(Collectors.toList());
	 }
	 
	 private RideResponseDTO toDTO(Ride ride) {
	        RideResponseDTO dto = new RideResponseDTO();
	        dto.setId(ride.getId());
	        dto.setOrigin(ride.getOrigin());
	        dto.setDestination(ride.getDestination());
	        dto.setAvailableSeats(ride.getAvailableSeats());
	        dto.setDriverId(ride.getDriver().getId());
	        dto.setActive(ride.isActive());
	        return dto;
	    }
	 
	 
	 public List<RideResponseDTO> searchRides(String start, String end, LocalDate date) {
	        List<Ride> active = rideRepository.findByActiveTrue();
	 
	        return active.stream()
	                .filter(r -> {
	                    boolean ok = true;
	                    if (start != null && !start.trim().isEmpty()) {
	                        ok &= r.getOrigin().toLowerCase().contains(start.toLowerCase());
	                    }
	                    if (end != null && !end.trim().isEmpty()) {
	                        ok &= r.getDestination().toLowerCase().contains(end.toLowerCase());
	                    }
	                    if (date != null) {
	                        LocalDate rideDate = r.getRideTime().toLocalDate();
	                        ok &= rideDate.equals(date);
	                    }
	                    return ok;
	                })
	                .map(this::toDTO)
	                .collect(Collectors.toList());
	    }
	 
	 public Ride updateRide(Long id, RideRequestDTO rideRequest) {
		    Ride ride = rideRepository.findById(id)
		            .orElseThrow(() -> new RuntimeException("Ride not found with id: " + id));

		    // Update ride fields
		    ride.setOrigin(rideRequest.getOrigin());
		    ride.setDestination(rideRequest.getDestination());
		    ride.setRideTime(rideRequest.getRideTime());
		    ride.setAvailableSeats(rideRequest.getAvailableSeats());

		    return rideRepository.save(ride);
		}

		public void deleteRide(Long id) {
		    if (!rideRepository.existsById(id)) {
		        throw new RuntimeException("Ride not found with id: " + id);
		    }
		    rideRepository.deleteById(id);
		}

}
