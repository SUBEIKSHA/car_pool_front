package com.project.Car_pool.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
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

import com.project.Car_pool.dto.AuthRequest;
import com.project.Car_pool.dto.AuthResponse;
import com.project.Car_pool.dto.UserDTO;
import com.project.Car_pool.jwt.JwtUtil;
import com.project.Car_pool.model.User;
import com.project.Car_pool.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/users/")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController{

	@Autowired
	private UserService userService;
	
	@PostMapping("/register")
	public  ResponseEntity<User> register(@Valid @RequestBody UserDTO dto){
		User reg=userService.register(dto);
		return ResponseEntity.ok(reg); 
	}
	
	 private final AuthenticationManager authenticationManager;
	   private final JwtUtil jwtUtil;

	    public UserController(AuthenticationManager authenticationManager,
	                          JwtUtil jwtUtil) {
	        this.authenticationManager = authenticationManager;
	        this.jwtUtil = jwtUtil;
	    }

	    @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
	        // Authenticate user
	        Authentication auth = authenticationManager.authenticate(
	                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
	        );

	        // Generate JWT
	        String token = jwtUtil.generateToken(auth.getName());

	        // Fetch user details
	        User user = userService.findByEmail(request.getEmail())
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        return ResponseEntity.ok(Map.of(
	                "token", token,
	                "user", user
	        ));
	    }

	    @GetMapping("/me")
	    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
	        return userService.getCurrentUser(request);
	    }

	    
	    @PutMapping("{id}/change-password")
	    public ResponseEntity<?> changePassword(
	            @PathVariable Long id,
	            @RequestParam String oldPassword,
	            @RequestParam String newPassword) {
	        return userService.changePassword(id, oldPassword, newPassword);
	    }
	
	@PutMapping("{id}")
	public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
	    return userService.updateUser(id, dto);
	}

	@DeleteMapping("{id}")
	public ResponseEntity<?> deleteUser(@PathVariable Long id) {
	    return userService.deleteUser(id);
	}

	@PutMapping("{id}/role")
	public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestParam String role) {
	    return userService.changeRole(id, role);
	}
	
	@GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminEndpoint() {
        return "Hello Admin!";
    }

    // 🔹 Passenger-only endpoint
    @GetMapping("/passenger")
    @PreAuthorize("hasRole('PASSENGER')")
    public String passengerEndpoint() {
        return "Hello Passenger!";
    }
}
	

	
