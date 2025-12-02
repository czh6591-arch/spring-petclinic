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
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * @author AI Assistant
 */
@Controller
@RequestMapping("/owners/{ownerId}/pets/{petId}/health")
class HealthRecordController {

	private static final String VIEWS_HEALTH_RECORD_CREATE_OR_UPDATE_FORM = "pets/createOrUpdateHealthRecordForm";

	private static final String VIEWS_HEALTH_RECORD_LIST = "pets/healthRecordsList";

	private final HealthRecordRepository healthRecords;

	private final PetRepository pets;

	public HealthRecordController(HealthRecordRepository healthRecords, PetRepository pets) {
		this.healthRecords = healthRecords;
		this.pets = pets;
	}

	@ModelAttribute("pet")
	public Pet findPet(@PathVariable("petId") Integer petId) {
		return this.pets.findById(petId);
	}

	@ModelAttribute("healthRecord")
	public HealthRecord findHealthRecord(@PathVariable("petId") Integer petId,
			@PathVariable(name = "healthRecordId", required = false) Integer healthRecordId) {
		if (healthRecordId != null) {
			return this.healthRecords.findById(healthRecordId);
		}
		HealthRecord healthRecord = new HealthRecord();
		healthRecord.setPet(pets.findById(petId));
		return healthRecord;
	}

	@GetMapping("/new")
	public String initCreationForm(@PathVariable("petId") Integer petId, Model model) {
		Pet pet = pets.findById(petId);
		HealthRecord healthRecord = new HealthRecord();
		healthRecord.setPet(pet);
		model.addAttribute("healthRecord", healthRecord);
		return VIEWS_HEALTH_RECORD_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/new")
	public String processCreationForm(@PathVariable("ownerId") Integer ownerId, @PathVariable("petId") Integer petId,
			@Valid HealthRecord healthRecord, BindingResult result, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return VIEWS_HEALTH_RECORD_CREATE_OR_UPDATE_FORM;
		}

		// Calculate health score before saving
		healthRecord.calculateHealthScore();
		this.healthRecords.save(healthRecord);
		redirectAttributes.addFlashAttribute("message", "Health Record Created");
		return "redirect:/owners/{ownerId}/pets/{petId}/health";
	}

	@GetMapping
	public String showHealthRecords(@PathVariable("petId") Integer petId, Model model) {
		List<HealthRecord> healthRecords = this.healthRecords.findByPetId(petId);
		model.addAttribute("healthRecords", healthRecords);
		model.addAttribute("pet", pets.findById(petId));
		return VIEWS_HEALTH_RECORD_LIST;
	}

	@GetMapping("/{healthRecordId}/edit")
	public String initUpdateForm(@PathVariable("healthRecordId") Integer healthRecordId, Model model) {
		HealthRecord healthRecord = this.healthRecords.findById(healthRecordId);
		model.addAttribute("healthRecord", healthRecord);
		return VIEWS_HEALTH_RECORD_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/{healthRecordId}/edit")
	public String processUpdateForm(@PathVariable("ownerId") Integer ownerId, @PathVariable("petId") Integer petId,
			@PathVariable("healthRecordId") Integer healthRecordId, @Valid HealthRecord healthRecord,
			BindingResult result, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return VIEWS_HEALTH_RECORD_CREATE_OR_UPDATE_FORM;
		}

		// Calculate health score before saving
		healthRecord.calculateHealthScore();
		this.healthRecords.save(healthRecord);
		redirectAttributes.addFlashAttribute("message", "Health Record Updated");
		return "redirect:/owners/{ownerId}/pets/{petId}/health";
	}

	@GetMapping("/{healthRecordId}/delete")
	public String deleteHealthRecord(@PathVariable("healthRecordId") Integer healthRecordId,
			RedirectAttributes redirectAttributes) {
		HealthRecord healthRecord = this.healthRecords.findById(healthRecordId);
		this.healthRecords.delete(healthRecord);
		redirectAttributes.addFlashAttribute("message", "Health Record Deleted");
		return "redirect:/owners/{ownerId}/pets/{petId}/health";
	}

}