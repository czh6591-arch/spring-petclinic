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

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository class for <code>HealthRecord</code> domain objects.
 *
 * @author AI Assistant
 */
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Integer> {

	/**
	 * Retrieve a {@link HealthRecord} from the data store by pet id.
	 * @param petId the id of the pet to search for
	 * @return an {@link Optional} containing the {@link HealthRecord} if found
	 */
	Optional<HealthRecord> findByPetId(Integer petId);

}
