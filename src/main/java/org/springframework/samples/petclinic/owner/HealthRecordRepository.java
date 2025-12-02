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

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository class for <code>HealthRecord</code> domain objects All method names are
 * compliant with Spring Data naming conventions so this interface can easily be extended
 * for Spring Data. See:
 * https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#repositories.query-methods.query-creation
 *
 * @author AI Assistant
 */
public interface HealthRecordRepository extends Repository<HealthRecord, Integer> {

	/**
	 * Retrieve <code>HealthRecord</code>s from the data store by pet id.
	 * @param petId the id to search for
	 * @return a <code>Collection</code> of matching <code>HealthRecord</code>s (or an
	 * empty <code>Collection</code> if none found)
	 */
	@Query("SELECT hr FROM HealthRecord hr WHERE hr.pet.id = :petId")
	@Transactional(readOnly = true)
	List<HealthRecord> findByPetId(@Param("petId") Integer petId);

	/**
	 * Retrieve an <code>HealthRecord</code> from the data store by id.
	 * @param id the id to search for
	 * @return the <code>HealthRecord</code> if found
	 */
	@Query("SELECT hr FROM HealthRecord hr WHERE hr.id = :id")
	@Transactional(readOnly = true)
	HealthRecord findById(@Param("id") Integer id);

	/**
	 * Save an <code>HealthRecord</code> to the data store, either inserting or updating
	 * it.
	 * @param healthRecord the <code>HealthRecord</code> to save
	 */
	void save(HealthRecord healthRecord);

	/**
	 * Delete an <code>HealthRecord</code> from the data store.
	 * @param healthRecord the <code>HealthRecord</code> to delete
	 */
	void delete(HealthRecord healthRecord);

}