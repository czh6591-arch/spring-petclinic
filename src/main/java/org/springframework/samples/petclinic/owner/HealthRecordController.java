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

import org.springframework.samples.petclinic.owner.HealthRecordRepository;
import org.springframework.samples.petclinic.owner.PetRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * @author AI Assistant
 */
@Controller
class HealthRecordController {

	private static final String VIEWS_HEALTH_RECORD_FORM = "owners/createOrUpdateHealthRecordForm";

	private final HealthRecordRepository healthRecords;

	private final PetRepository pets;

	public HealthRecordController(HealthRecordRepository healthRecords, PetRepository pets) {
		this.healthRecords = healthRecords;
		this.pets = pets;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@ModelAttribute("healthRecord")
	public HealthRecord findHealthRecord(@PathVariable(name = "petId", required = false) Integer petId) {
		if (petId == null) {
			return new HealthRecord();
		}

		Optional<HealthRecord> healthRecord = this.healthRecords.findByPetId(petId);
		if (healthRecord.isPresent()) {
			return healthRecord.get();
		}

		HealthRecord newHealthRecord = new HealthRecord();
		Pet pet = this.pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		newHealthRecord.setPet(pet);
		return newHealthRecord;
	}

	@GetMapping("/owners/*/pets/{petId}/health/new")
	public String initCreationForm(@PathVariable("petId") Integer petId, Model model) {
		Pet pet = this.pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		model.addAttribute("pet", pet);
		return VIEWS_HEALTH_RECORD_FORM;
	}

	@PostMapping("/owners/*/pets/{petId}/health/new")
	public String processCreationForm(@Valid HealthRecord healthRecord, BindingResult result,
			@PathVariable("petId") Integer petId, RedirectAttributes redirectAttributes) {

		Pet pet = this.pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		healthRecord.setPet(pet);

		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("error", "There was an error in creating the health record.");
			return VIEWS_HEALTH_RECORD_FORM;
		}

		this.healthRecords.save(healthRecord);
		redirectAttributes.addFlashAttribute("message", "Health Record Created");
		return "redirect:/owners/{ownerId}/pets/{petId}";
	}

	@GetMapping("/owners/*/pets/{petId}/health/edit")
	public String initUpdateForm(@PathVariable("petId") Integer petId, Model model) {
		Pet pet = this.pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		model.addAttribute("pet", pet);
		return VIEWS_HEALTH_RECORD_FORM;
	}

	@PostMapping("/owners/*/pets/{petId}/health/edit")
	public String processUpdateForm(@Valid HealthRecord healthRecord, BindingResult result,
			@PathVariable("petId") Integer petId, RedirectAttributes redirectAttributes) {

		Pet pet = this.pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		healthRecord.setPet(pet);

		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("error", "There was an error in updating the health record.");
			return VIEWS_HEALTH_RECORD_FORM;
		}

		this.healthRecords.save(healthRecord);
		redirectAttributes.addFlashAttribute("message", "Health Record Updated");
		return "redirect:/owners/{ownerId}/pets/{petId}";
	}

	@GetMapping("/owners/*/pets/{petId}/health")
	public ModelAndView showHealthRecord(@PathVariable("petId") Integer petId) {
		ModelAndView mav = new ModelAndView("owners/healthRecordDetails");
		Optional<HealthRecord> healthRecord = this.healthRecords.findByPetId(petId);

		if (healthRecord.isEmpty()) {
			return new ModelAndView("redirect:/owners/{ownerId}/pets/{petId}/health/new");
		}

		mav.addObject(healthRecord.get());
		return mav;
	}

}
