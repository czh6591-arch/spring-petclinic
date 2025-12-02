package org.springframework.samples.petclinic.system;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the Petclinic application.
 *
 * @author AI Assistant
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(
				authorize -> authorize.requestMatchers("/", "/welcome", "/owners/find", "/owners", "/vets", "/oups")
					.permitAll()
					.requestMatchers("/owners/**/pets/**/health/**")
					.authenticated()
					.requestMatchers("/owners/**/pets/**/visits/**")
					.authenticated()
					.requestMatchers("/owners/**/pets/**/edit")
					.authenticated()
					.requestMatchers("/owners/**/edit")
					.authenticated()
					.requestMatchers("/owners/**/pets/new")
					.authenticated()
					.anyRequest()
					.authenticated())
			.formLogin(form -> form.loginPage("/login").permitAll())
			.logout(logout -> logout.permitAll())
			.csrf(csrf -> csrf.disable());

		return http.build();
	}

	@Bean
	public UserDetailsService userDetailsService() {
		// In-memory user details for demonstration purposes
		// In a real application, this would be replaced with a database-backed service
		UserDetails user = User.withUsername("owner")
			.password(passwordEncoder().encode("password"))
			.roles("OWNER")
			.build();

		return new InMemoryUserDetailsManager(user);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}