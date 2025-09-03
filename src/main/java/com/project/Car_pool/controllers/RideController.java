package com.project.Car_pool.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.Car_pool.dto.RideRequestDTO;
import com.project.Car_pool.dto.RideResponseDTO;
import com.project.Car_pool.model.Ride;
import com.project.Car_pool.service.RideService;

@RestController
@RequestMapping("/api/rides")
@CrossOrigin(origins = "http://localhost:5173")
public class RideController {
	@Autowired
    private RideService rideService;
 
 
    @PostMapping("/create")
    public ResponseEntity<?> createRide(@RequestBody RideRequestDTO rideRequest) {
        try {
            Ride savedRide = rideService.createRide(rideRequest);
            return ResponseEntity.ok(savedRide);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
}
    @GetMapping("/active")
    public ResponseEntity<List<RideResponseDTO>> getAllActiveRides() {
        return ResponseEntity.ok(rideService.getAllActiveRides());
    }
    
    @GetMapping("/search")
    public ResponseEntity<?> searchRides(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(required = false) String date) {
 
        try {
            LocalDate localDate = null;
            if (date != null && !date.trim().isEmpty()) {
                localDate = LocalDate.parse(date);
            }
            List<RideResponseDTO> results = rideService.searchRides(start, end, localDate);
            return ResponseEntity.ok(results);
        } catch (DateTimeParseException dtpe) {
            return ResponseEntity.badRequest().body("Invalid date format. Use yyyy-MM-dd");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRide(@PathVariable Long id, @RequestBody RideRequestDTO rideRequest) {
        try {
            Ride updatedRide = rideService.updateRide(id, rideRequest);
            return ResponseEntity.ok(updatedRide);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRide(@PathVariable Long id) {
        try {
            rideService.deleteRide(id);
            return ResponseEntity.ok("Ride deleted successfully");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

}
