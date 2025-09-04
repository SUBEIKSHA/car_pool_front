package com.project.Car_pool.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.Car_pool.model.Role;
import com.project.Car_pool.model.User;

public interface UserRepository extends JpaRepository<User, Long>{
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
	User getUserById(Long id);
	Optional<User> findFirstByRole(Role role);
	List<User> findByRole(Role driver);
}
