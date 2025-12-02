package org.springframework.samples.petclinic.system;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for handling login requests.
 *
 * @author AI Assistant
 */
@Controller
public class LoginController {

	@GetMapping("/login")
	public String showLoginForm() {
		return "login";
	}

}