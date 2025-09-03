package com.project.Car_pool.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.Car_pool.dto.BookingRequestDTO;
import com.project.Car_pool.dto.BookingResponseDTO;
import com.project.Car_pool.model.Booking;
import com.project.Car_pool.model.BookingStatus;
import com.project.Car_pool.model.Ride;
import com.project.Car_pool.model.Role;
import com.project.Car_pool.model.User;
import com.project.Car_pool.repository.BookingRepository;
import com.project.Car_pool.repository.RideRepository;
import com.project.Car_pool.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class BookingService {
	@Autowired
	 private BookingRepository bookingRepository;
	@Autowired
	    private RideRepository rideRepository;
	@Autowired
	    private UserRepository userRepository;
	 
	   
	 
	    @Transactional
	    public BookingResponseDTO createBooking(BookingRequestDTO request) {
	        Ride ride = rideRepository.findById(request.getRideId())
	                .orElseThrow(() -> new RuntimeException("Ride not found with ID: " + request.getRideId()));
	 
	        if (!ride.isActive()) {
	            throw new RuntimeException("This ride is no longer active.");
	        }
	 
	        User passenger = userRepository.findById(request.getPassengerId())
	                .orElseThrow(() -> new RuntimeException("Passenger not found with ID: " + request.getPassengerId()));
	 
	        if (passenger.getRole() != Role.PASSENGER) {
	            throw new RuntimeException("Only users with PASSENGER role can book rides.");
	        }
	 
	        int seatsRequested = (request.getSeatsRequested() == null || request.getSeatsRequested() < 1) ? 1 : request.getSeatsRequested();
	 
	        if (ride.getAvailableSeats() < seatsRequested) {
	            throw new RuntimeException("Not enough seats available. Available: " + ride.getAvailableSeats());
	        }
	 
	        // decrement seats and save ride
	        ride.setAvailableSeats(ride.getAvailableSeats() - seatsRequested);
	        rideRepository.save(ride);
	 
	        Booking booking = new Booking(ride, passenger, seatsRequested, BookingStatus.CONFIRMED);
	        Booking saved = bookingRepository.save(booking);
	 
	        BookingResponseDTO resp = new BookingResponseDTO();
	        resp.setBookingId(saved.getId());
	        resp.setRideId(ride.getId());
	        resp.setPassengerId(passenger.getId());
	        resp.setSeatsBooked(saved.getSeatsBooked());
	        resp.setStatus(saved.getStatus().name());
	 
	        return resp;
	    }
	    
	    public List<Booking> getAllBookings() {
	        return bookingRepository.findAll();
	    }

	    public List<Booking> getBookingsByPassenger(Long passengerId) {
	        return bookingRepository.findByPassengerId(passengerId);
	    }

	    @Transactional
	    public Booking updateBookingSeats(Long bookingId, int newSeats) {
	        Booking booking = bookingRepository.findById(bookingId)
	                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

	        Ride ride = booking.getRide();

	        int seatsDifference = newSeats - booking.getSeatsBooked();
	        if (seatsDifference > 0 && ride.getAvailableSeats() < seatsDifference) {
	            throw new RuntimeException("Not enough seats available to increase booking. Available: " + ride.getAvailableSeats());
	        }

	        // Update available seats in ride
	        ride.setAvailableSeats(ride.getAvailableSeats() - seatsDifference);
	        rideRepository.save(ride);

	        booking.setSeatsBooked(newSeats);
	        return bookingRepository.save(booking);
	    }

	    @Transactional
	    public void deleteBooking(Long bookingId) {
	        Booking booking = bookingRepository.findById(bookingId)
	                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

	        // Return booked seats to ride
	        Ride ride = booking.getRide();
	        ride.setAvailableSeats(ride.getAvailableSeats() + booking.getSeatsBooked());
	        rideRepository.save(ride);

	        bookingRepository.deleteById(bookingId);
	    }

}
