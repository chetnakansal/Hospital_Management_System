package com.company.varnaa;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/doctors")
public class doctorController {

	@Autowired
	private appointmentService service;
	
	@RequestMapping("/doctorAppointments")
	public String showDoctorAppointments(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String doctorName = authentication.getName();
		List<appointment> doctorAppointments = service.findByDoctorName(doctorName);
		model.addAttribute("doctorAppointments",doctorAppointments);
		return "doctorAppointments.html";
	}
	
	@GetMapping("/createPrescription")
	public String createPrescription(@RequestParam(required = false) String patientName, 
								   @RequestParam(required = false) String appointmentId,
								   Model model) {
		model.addAttribute("patientName", patientName);
		model.addAttribute("appointmentId", appointmentId);
		return "createPrescription";
	}
	
	@PostMapping("/savePrescription")
	public String savePrescription(@RequestParam String patientName,
								 @RequestParam String doctorName,
								 @RequestParam String date,
								 @RequestParam String prescription,
								 RedirectAttributes redirectAttributes) {
		// Handle prescription creation logic here
		redirectAttributes.addFlashAttribute("message", "Prescription created successfully");
		redirectAttributes.addFlashAttribute("alertClass", "alert-success");
		return "redirect:/doctors/doctorAppointments";
	}
}
