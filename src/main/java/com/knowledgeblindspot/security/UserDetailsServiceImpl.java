package com.knowledgeblindspot.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.knowledgeblindspot.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserRepository userRepository;

	public UserDetailsServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		com.knowledgeblindspot.entity.User user = userRepository.findByEmailIgnoreCase(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		String[] authorities = user.getRoles().stream()
				.map(role -> role.getName().name())
				.toArray(String[]::new);
		return User.withUsername(user.getEmail())
				.password(user.getPasswordHash())
				.authorities(authorities)
				.disabled(!user.isEnabled())
				.build();
	}
}
