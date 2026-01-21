package com.example.spring01.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.spring01.services.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

	private final CustomUserDetailsService userDetailsService;

	public SecurityConfig(CustomUserDetailsService userDetailsService) {
		this.userDetailsService = userDetailsService;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				// Usi il mio UserDetailsService personalizzato
				.userDetailsService(userDetailsService)
				// regole di autorizzazione
				.authorizeHttpRequests(auth -> auth
						// risorse pubbliche
						.requestMatchers("/", "/login", "/css/**", "/js/**").permitAll()
						// Profilo e modifica del proprio profilo
						.requestMatchers("/profilo", "/modifica").hasAnyAuthority("GUEST", "ADMIN")
						// operazioni solo ADMIN
						.requestMatchers("/new", "/gestione/**", "/modifica/**", "/elimina/**").hasAuthority("ADMIN")
						// TUTTO IL RESTO RICHIEDE AUTENTICAZIONE
						.anyRequest().authenticated())
				// LOGIN PERSONALIZZATO
				.formLogin(form -> form.loginPage("/login").usernameParameter("login") // campo comune per email o
																						// username
						.passwordParameter("password").defaultSuccessUrl("/home", true).permitAll())
				// LOGOUT
				.logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());

		return http.build();
	}
	// Encoder password (BCrypt)

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
