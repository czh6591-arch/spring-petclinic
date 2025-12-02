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

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Simple JavaBean domain object representing a pet health record.
 *
 * @author AI Assistant
 */
@Entity
@Table(name = "health_records")
public class HealthRecord extends BaseEntity {

	@Column(name = "weight")
	private Double weight;

	@Column(name = "age")
	private Integer age;

	@Column(name = "vaccination_status")
	@NotBlank
	private String vaccinationStatus;

	@Column(name = "last_visit_date")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate lastVisitDate;

	@Column(name = "health_score")
	@Min(0)
	@Max(100)
	private Integer healthScore;

	@ManyToOne
	@JoinColumn(name = "pet_id")
	@NotNull
	private Pet pet;

	public Double getWeight() {
		return this.weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Integer getAge() {
		return this.age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public String getVaccinationStatus() {
		return this.vaccinationStatus;
	}

	public void setVaccinationStatus(String vaccinationStatus) {
		this.vaccinationStatus = vaccinationStatus;
	}

	public LocalDate getLastVisitDate() {
		return this.lastVisitDate;
	}

	public void setLastVisitDate(LocalDate lastVisitDate) {
		this.lastVisitDate = lastVisitDate;
	}

	public Integer getHealthScore() {
		return this.healthScore;
	}

	public void setHealthScore(Integer healthScore) {
		this.healthScore = healthScore;
	}

	public Pet getPet() {
		return this.pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
	}

	/**
	 * Calculate health score based on various factors
	 */
	public void calculateHealthScore() {
		int score = 100;

		// Age factor: younger pets get higher score
		if (age != null) {
			if (age < 1) {
				score -= 10; // Very young pets might have health issues
			}
			else if (age > 10) {
				score -= (age - 10) * 5; // Older pets get lower score
			}
		}

		// Vaccination status factor
		if (vaccinationStatus != null) {
			if (vaccinationStatus.equalsIgnoreCase("incomplete")) {
				score -= 20;
			}
			else if (vaccinationStatus.equalsIgnoreCase("partial")) {
				score -= 10;
			}
		}

		// Last visit date factor
		if (lastVisitDate != null) {
			long monthsSinceLastVisit = java.time.temporal.ChronoUnit.MONTHS.between(lastVisitDate, LocalDate.now());
			if (monthsSinceLastVisit > 6) {
				score -= (monthsSinceLastVisit - 6) * 5;
			}
		}

		// Weight factor (if weight is available)
		if (weight != null) {
			// This is a simplified weight factor - in real app, would use breed-specific
			// weight ranges
			if (weight < 1) {
				score -= 15; // Underweight
			}
			else if (weight > 50) {
				score -= 15; // Overweight
			}
		}

		// Ensure score is within 0-100 range
		this.healthScore = Math.max(0, Math.min(100, score));
	}

}