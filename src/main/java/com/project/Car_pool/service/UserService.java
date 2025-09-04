package com.project.Car_pool.service;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.Car_pool.dto.AuthRequest;
import com.project.Car_pool.dto.UserDTO;
import com.project.Car_pool.dto.UserResponseDTO;
import com.project.Car_pool.jwt.JwtUtil;
import com.project.Car_pool.model.Role;
import com.project.Car_pool.model.User;
import com.project.Car_pool.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;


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
	
	public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }


    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing or invalid token");
        }

        String token = authHeader.substring(7);
        String email = jwtUtil.extractUsername(token);

        Optional<User> userOpt = userRepository.findByEmail(email);

	    if (userOpt.isPresent()) {
	        User user = userOpt.get();
	        UserResponseDTO dto = new UserResponseDTO(
	        		user.getId(),
	                user.getName(),
	                user.getEmail(),
	                user.getRole().name(),
	                user.getPhoneNumber()
	        );
	        return ResponseEntity.ok(dto);
	    } else {
	        return ResponseEntity.status(404).body("User not found");
	    }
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
