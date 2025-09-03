package com.project.Car_pool.service;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.Car_pool.dto.UserDTO;
import com.project.Car_pool.dto.loginDTO;
import com.project.Car_pool.jwt.JwtUtil;
import com.project.Car_pool.model.Role;
import com.project.Car_pool.model.User;
import com.project.Car_pool.repository.UserRepository;


@Service
public class UserService implements UserDetailsService{
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	 @Autowired
	    private BCryptPasswordEncoder passwordEncoder;

	 
	
	 @Override
	    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
	        return userRepository.findByEmail(email)
	                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
	    }
	
	public boolean validateStepOne(UserDTO dto) {
        return userRepository.findByEmail(dto.getEmail()).isEmpty();
    }
	public User register(UserDTO dto) {
		if(userRepository.existsByEmail(dto.getEmail())) {
			throw new RuntimeException("Email already exists");
		}
		 if (!dto.getPassword().equals(dto.getConfirmPassword())) {
	            throw new IllegalArgumentException("Passwords do not match");}
		User user=new User();
		user.setName(dto.getName());
		user.setEmail(dto.getEmail());
		Role roleEnum = Role.valueOf(dto.getRole().toUpperCase());
		user.setRole(roleEnum);
		user.setPhoneNumber(dto.getPhoneNumber());
		 user.setPassword(passwordEncoder.encode(dto.getPassword()));
		return userRepository.save(user);
	}
	
	public ResponseEntity<?> login(loginDTO dto) {
	    Optional<User> userlist = userRepository.findByEmail(dto.getEmail());
	    if (userlist.isEmpty()) {
	        return ResponseEntity.status(404).body("User not found");
	    }
	    User user = userlist.get();
	    if (!user.getPassword().equals(dto.getPassword())) {
	        return ResponseEntity.status(401).body("Invalid credentials");
	    }
	    String token = jwtUtil.generateToken(user.getEmail());
	    return ResponseEntity.ok(Map.of("token", token, "user", user.getRole()));
	}

	public ResponseEntity<?> changePassword(Long id, String oldPassword, String newPassword) {
	    User user = userRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // Check old password
	    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
	        return ResponseEntity.status(401).body("Old password is incorrect");
	    }

	    // Encode new password before saving
	    user.setPassword(passwordEncoder.encode(newPassword));
	    userRepository.save(user);
	    return ResponseEntity.ok("Password changed successfully");
	}
	
	public ResponseEntity<?> updateUser(Long id, UserDTO dto) {
	    Optional<User> opt = userRepository.findById(id);
	    if (opt.isEmpty()) {
	        return ResponseEntity.status(404).body("User not found");
	    }
	    User user = opt.get();
	    user.setName(dto.getName());
	    user.setPhoneNumber(dto.getPhoneNumber());
	    user.setRole(Role.valueOf(dto.getRole().toUpperCase()));
	    return ResponseEntity.ok(userRepository.save(user));
	}

	public ResponseEntity<?> deleteUser(Long id) {
	    if (!userRepository.existsById(id)) {
	        return ResponseEntity.status(404).body("User not found");
	    }
	    userRepository.deleteById(id);
	    return ResponseEntity.ok("User deleted successfully");
	}

	public ResponseEntity<?> changeRole(Long id, String role) {
	    Optional<User> opt = userRepository.findById(id);
	    if (opt.isEmpty()) {
	        return ResponseEntity.status(404).body("User not found");
	    }
	    User user = opt.get();
	    user.setRole(Role.valueOf(role.toUpperCase()));
	    userRepository.save(user);
	    return ResponseEntity.ok("Role updated successfully");
	}
}
