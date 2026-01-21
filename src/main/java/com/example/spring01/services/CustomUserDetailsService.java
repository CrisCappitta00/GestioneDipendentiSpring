package com.example.spring01.services;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.spring01.entities.User;
import com.example.spring01.repositories.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepo;

	public CustomUserDetailsService(UserRepository userRepo) {
		this.userRepo = userRepo;
	}

	// Ora posso fare login con email o username, e UserDetails.getUsername()
	// restituirà sempre lo username effettivo.
	@Override
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		User user = userRepo.findByUsername(login);
		if (user == null)
			user = userRepo.findByEmail(login);
		if (user == null)
			throw new UsernameNotFoundException("Utente non trovato");

		return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
				.password(user.getPassword()).authorities(user.getPermission().getPermissionType().name()).build();
	}

}
