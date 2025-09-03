package com.project.Car_pool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.Car_pool.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long>{

	List<Booking> findByPassengerId(Long passengerId);
	
}
