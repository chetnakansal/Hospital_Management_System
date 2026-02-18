package com.company.varnaa;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class prescriptionController {

	@Autowired
	private prescriptionService service;
	
	@Autowired
	private appointmentService service1;
	
	@GetMapping("/viewPrescription")
	public String viewPrescription(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String patientName = auth.getName();
		List<prescription> prescriptions = service.findByPatientName(patientName);
		model.addAttribute("prescriptions",prescriptions);
		return "viewPrescriotions";
	}
	
	@PostMapping("/savePrescription")
	public String savePrescription(@RequestParam String patientName,
								 @RequestParam String doctorName,
								 @RequestParam String date,
								 @RequestParam String prescription,
								 @RequestParam(required = false) String appointmentId,
								 RedirectAttributes redirectAttributes) {
		try {
			// Create new prescription object
			prescription newPrescription = new prescription();
			newPrescription.setPatientName(patientName);
			newPrescription.setDoctorName(doctorName);
			newPrescription.setDescription(prescription);
			
			if (appointmentId != null && !appointmentId.isEmpty()) {
				newPrescription.setAppointmentID(Integer.parseInt(appointmentId));
				// Update appointment status
				service1.setPrescription("prescribed", Integer.parseInt(appointmentId));
			}
			
			// Save prescription
			service.save(newPrescription);
			
			redirectAttributes.addFlashAttribute("message", "Prescription was successfully saved");
			redirectAttributes.addFlashAttribute("alertClass", "alert-success");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("message", "Error saving prescription: " + e.getMessage());
			redirectAttributes.addFlashAttribute("alertClass", "alert-danger");
		}
		
		return "redirect:/doctors/doctorAppointments";
	}
	
	@GetMapping("/createPrescriptionForm")
	public String showCreatePrescriptionForm(@RequestParam(required = false) String patientName,
										   @RequestParam(required = false) String appointmentId,
										   Model model) {
		model.addAttribute("patientName", patientName);
		model.addAttribute("appointmentId", appointmentId);
		return "createPrescription";
	}
}