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
import java.time.Period;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
	@Min(0)
	@Max(200)
	private Double weight;

	@Column(name = "vaccination_status")
	@NotNull
	private Boolean vaccinationStatus;

	@Column(name = "last_visit_date")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate lastVisitDate;

	@Column(name = "health_score")
	@Min(0)
	@Max(100)
	private Integer healthScore;

	@OneToOne
	@JoinColumn(name = "pet_id")
	private Pet pet;

	public Double getWeight() {
		return this.weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
		calculateHealthScore();
	}

	public Boolean getVaccinationStatus() {
		return this.vaccinationStatus;
	}

	public void setVaccinationStatus(Boolean vaccinationStatus) {
		this.vaccinationStatus = vaccinationStatus;
		calculateHealthScore();
	}

	public LocalDate getLastVisitDate() {
		return this.lastVisitDate;
	}

	public void setLastVisitDate(LocalDate lastVisitDate) {
		this.lastVisitDate = lastVisitDate;
		calculateHealthScore();
	}

	public Pet getPet() {
		return this.pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
		calculateHealthScore();
	}

	public Integer getHealthScore() {
		return this.healthScore;
	}

	/**
	 * Calculate health score based on pet information: - Vaccination status: 40 points -
	 * Last visit within 6 months: 30 points - Healthy weight (based on pet type average,
	 * simplified): 20 points - Age factor: 10 points (younger pets get higher score)
	 */
	private void calculateHealthScore() {
		int score = 0;

		// Vaccination status (40 points)
		if (Boolean.TRUE.equals(vaccinationStatus)) {
			score += 40;
		}

		// Last visit within 6 months (30 points)
		if (lastVisitDate != null) {
			Period period = Period.between(lastVisitDate, LocalDate.now());
			if (period.getMonths() <= 6) {
				score += 30;
			}
			else if (period.getMonths() <= 12) {
				score += 15;
			}
		}

		// Healthy weight assumption (20 points)
		if (weight != null && weight > 0.5 && weight < 100) {
			score += 20;
		}

		// Age factor (10 points)
		if (pet != null && pet.getBirthDate() != null) {
			Period age = Period.between(pet.getBirthDate(), LocalDate.now());
			int totalYears = age.getYears();
			if (totalYears >= 1 && totalYears <= 8) {
				score += 10;
			}
			else if (totalYears == 0 || totalYears <= 10) {
				score += 5;
			}
		}

		this.healthScore = score;
	}

}
