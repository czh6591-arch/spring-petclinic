/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.samples.petclinic.owner.OwnerUserDetailsService;

/**
 * Spring Security configuration for the Petclinic application.
 *
 * @author AI Assistant
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

	private final OwnerUserDetailsService ownerUserDetailsService;

	public SecurityConfiguration(OwnerUserDetailsService ownerUserDetailsService) {
		this.ownerUserDetailsService = ownerUserDetailsService;
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.userDetailsService(ownerUserDetailsService)
			.authorizeHttpRequests(
					authz -> authz.requestMatchers("/", "/welcome", "/resources/**", "/webjars/**", "/login")
						.permitAll()
						.anyRequest()
						.authenticated())
			.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/owners/my", true).permitAll())
			.logout(logout -> logout.logoutUrl("/logout")
				.logoutSuccessUrl("/")
				.permitAll());

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
