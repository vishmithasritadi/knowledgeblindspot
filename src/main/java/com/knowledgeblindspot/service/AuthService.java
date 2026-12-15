package com.knowledgeblindspot.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.knowledgeblindspot.dto.AuthResponse;
import com.knowledgeblindspot.dto.LoginRequest;
import com.knowledgeblindspot.dto.RegisterRequest;
import com.knowledgeblindspot.dto.UserResponse;
import com.knowledgeblindspot.entity.Role;
import com.knowledgeblindspot.entity.RoleName;
import com.knowledgeblindspot.entity.User;
import com.knowledgeblindspot.exception.ApiException;
import com.knowledgeblindspot.repository.RoleRepository;
import com.knowledgeblindspot.repository.UserRepository;
import com.knowledgeblindspot.security.JwtService;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			UserRepository userRepository,
			RoleRepository roleRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService
	) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
		}

		Role learnerRole = roleRepository.findByName(RoleName.ROLE_LEARNER)
				.orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_LEARNER)));

		User user = new User();
		user.setEmail(email);
		user.setDisplayName(request.displayName().trim());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.getRoles().add(learnerRole);
		User saved = userRepository.save(user);
		return authenticateUser(saved);
	}

	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						request.email().trim().toLowerCase(),
						request.password()
				)
		);
		User user = userRepository.findByEmailIgnoreCase(request.email().trim())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
		return authenticateUser(user);
	}

	private AuthResponse authenticateUser(User user) {
		String token = jwtService.generateToken(user.getEmail());
		Set<String> roles = user.getRoles().stream()
				.map(role -> role.getName().name())
				.collect(Collectors.toSet());
		UserResponse response = new UserResponse(
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				roles
		);
		return new AuthResponse(token, "Bearer", response);
	}
}
