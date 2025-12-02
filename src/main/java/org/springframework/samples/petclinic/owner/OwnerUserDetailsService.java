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
package org.springframework.samples.petclinic.owner;

import java.util.Collections;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * UserDetailsService implementation for loading owner users from the database.
 *
 * @author AI Assistant
 */
@Service
public class OwnerUserDetailsService implements UserDetailsService {

	private final OwnerRepository ownerRepository;

	public OwnerUserDetailsService(OwnerRepository ownerRepository) {
		this.ownerRepository = ownerRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return this.ownerRepository.findAll()
			.stream()
			.filter(owner -> owner.getUsername().equals(username))
			.findFirst()
			.map(owner -> User.withUsername(owner.getUsername()).password(owner.getPassword()).roles("OWNER").build())
			.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
	}

}
