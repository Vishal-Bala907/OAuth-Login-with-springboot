package com.learn.oauth.configs;

import java.util.Map;

//import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learn.oauth.models.User;
import com.learn.oauth.repos.UserRepository;

@RestController
@RequestMapping("/auth")
public class AuthController {
	@Autowired
	private JWTUtil jwtUtil;

	@Autowired
	private UserRepository userRepository;

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody User user) {
		user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
		user.setProvider("LOCAL");
		userRepository.save(user);
		return ResponseEntity.ok("User registered");
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody User user) {
		User dbUser = userRepository.findByEmail(user.getEmail())
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (new BCryptPasswordEncoder().matches(user.getPassword(), dbUser.getPassword())) {
			String token = jwtUtil.generateToken(user.getEmail());
			return ResponseEntity.ok(Map.of("token", token));
		} else {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
	}
}
