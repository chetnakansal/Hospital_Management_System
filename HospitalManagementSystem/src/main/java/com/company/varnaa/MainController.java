package com.company.varnaa;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MainController {
	
	@Autowired
	private appointmentService service;
	
	@Autowired
	public invoiceservice invoiceService;
	
	@Autowired
	private UserService userService;

    @GetMapping({"/", "/main"})
	public String showMain(Model model) {
		// Get current authenticated user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		// Check if user is authenticated (not anonymous)
		if (authentication != null && authentication.isAuthenticated() && 
			!authentication.getName().equals("anonymousUser")) {
			
			String username = authentication.getName();
			model.addAttribute("username", username);
			
			// Get user roles
			Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
			List<String> roles = authorities.stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.toList());
			model.addAttribute("userRoles", roles);
			
			// Get current appointments for the user
			List<appointment> userAppointments = new ArrayList<>();
			if (roles.contains("ROLE_PATIENT")) {
				userAppointments = service.findByPatientName(username);
			} else if (roles.contains("ROLE_DOCTOR")) {
				userAppointments = service.findByDoctorName(username);
			}
			model.addAttribute("appointments", userAppointments);
			
			// Get upcoming appointments (next 7 days)
			LocalDateTime now = LocalDateTime.now();
			LocalDateTime weekFromNow = now.plusDays(7);
			List<appointment> upcomingAppointments = userAppointments.stream()
				.filter(apt -> {
					try {
						LocalDateTime aptDate = LocalDateTime.parse(apt.getDate());
						return aptDate.isAfter(now) && aptDate.isBefore(weekFromNow);
					} catch (Exception e) {
						return false;
					}
				})
				.collect(Collectors.toList());
			model.addAttribute("upcomingAppointments", upcomingAppointments);
		} else {
			// For non-authenticated users, add empty lists to avoid Thymeleaf errors
			model.addAttribute("appointments", new ArrayList<>());
			model.addAttribute("upcomingAppointments", new ArrayList<>());
		}
		
		return "main";
	}
    
	@GetMapping("/patients")
	public String showPatient(Model model) {
		Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
		String username= authentication.getName();
		model.addAttribute("username",username);
		String id =  (String) model.asMap().get("appointmentId");
		model.addAttribute("appointmentId",id);
		return "patients";
	}
	
	@GetMapping("/doctors")
	public String showDoctors(Model model) {
		Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
		String username= authentication.getName();
		model.addAttribute("username",username);
		return "doctors";
	}
	
	// Removed showPostLogin route - now redirecting to /main
	
	@GetMapping("/receptionist")
	public String showReceptionist(Model model) {
		Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
		String username= authentication.getName();
		model.addAttribute("username",username);
		return "receptionist";
	}

	@GetMapping("/create-appointments")
	public String newAppointment(@RequestParam(required = false) String date, Model model) {
		// Get current authenticated user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = authentication.getName();
		
		appointment appointment = new appointment();
		appointment.setConfirmed("Not yet confirmed");
		
		// Pre-fill date if provided
		if (date != null && !date.trim().isEmpty()) {
			appointment.setDate(date);
		}
		
		// Pre-fill patient name if user is a patient
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		List<String> roles = authorities.stream()
			.map(GrantedAuthority::getAuthority)
			.collect(Collectors.toList());
		
		if (roles.contains("ROLE_PATIENT")) {
			appointment.setPatientName(username);
		}
		
		model.addAttribute("appointment", appointment);
		model.addAttribute("username", username);
		model.addAttribute("userRoles", roles);
		
		// Get available doctors for selection
		List<User> doctors = userService.findByRole(User.UserRole.DOCTOR);
		model.addAttribute("doctors", doctors);
		
		return "create-appointments";
	}
	
	@PostMapping("/save-appointment")
	public String saveAppointment(@Valid @ModelAttribute("appointment") appointment appointment,
			BindingResult result, ModelMap model,
			RedirectAttributes redirectAttributes) {
		
		// Check for validation errors
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("error", "Please correct the errors below");
			redirectAttributes.addFlashAttribute("alertClass", "alert-danger");
			return "redirect:/create-appointments";
		}
		
		// Get current authenticated user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = authentication.getName();
		
		// Set confirmation status
		appointment.setConfirmed("Not yet confirmed");
		
		try {
			// Save appointment
			service.save(appointment);
			String appointmentId = appointment.getAppointment_id().toString();
			
			String message = "Appointment was successfully booked! Your appointment ID is: " + appointmentId;
			redirectAttributes.addFlashAttribute("message", message);
			redirectAttributes.addFlashAttribute("alertClass", "alert-success");
			redirectAttributes.addFlashAttribute("appointmentId", appointmentId);
			
			// Redirect based on user role
			Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
			List<String> roles = authorities.stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.toList());
			
			if (roles.contains("ROLE_PATIENT")) {
				return "redirect:/patients";
			} else if (roles.contains("ROLE_DOCTOR")) {
				return "redirect:/doctors";
			} else if (roles.contains("ROLE_RECEPTIONIST")) {
				return "redirect:/receptionist";
			} else {
				return "redirect:/";
			}
			
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Failed to create appointment: " + e.getMessage());
			redirectAttributes.addFlashAttribute("alertClass", "alert-danger");
			return "redirect:/create-appointments";
		}
	}
	
	@GetMapping("/cancel")
	public String cancel(@ModelAttribute("appointment") appointment appointment,
			BindingResult result, ModelMap model,
			RedirectAttributes redirectAttributes
			) {
	   Integer id = appointment.getAppointment_id();
	   service.delete(id);
	  String message = "Appointment was successfully canceled!";
	  redirectAttributes.addFlashAttribute("message", message);
	    redirectAttributes.addFlashAttribute("alertClass", "alert-success");
	    return "redirect:/patients";
	}
	
	@RequestMapping("/confirm")
	public String confirm(@ModelAttribute("appointment") appointment appointment, BindingResult result, ModelMap model,
			RedirectAttributes redirectAttributes
			) {
		System.out.println(appointment);
		String confirmation = "confirmed";
		Integer id = appointment.getAppointment_id();
		service.setConfirmation(confirmation, id);
		System.out.println(id);
		  String message = "Appointment was successfully confirmed!";
		  redirectAttributes.addFlashAttribute("message", message);
		    redirectAttributes.addFlashAttribute("alertClass", "alert-success");
		    return "redirect:/receptionist/receptionistAppointments";
	}
	
	@GetMapping("/confirmm")
	public String showConfirmm(Model model) {
		appointment confirmation = new appointment();
		model.addAttribute("confirmation",confirmation);
		return "confirm";
	}

	@GetMapping("/findbystart")
	public String showBydate(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String doctorName = auth.getName();
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd");
		LocalDateTime now = LocalDateTime.now();
		System.out.println(dtf.format(now).toString());
		List<appointment> appointments = service.findByDate(dtf.format(now).toString(),doctorName);
		model.addAttribute("appointments",appointments);
		return "findbystart";
	}
	
	// Removed duplicate signup mapping - now handled by UserController
	
	@GetMapping("/signupp")
	public String signupp(RedirectAttributes redirectAttributes) {
		 redirectAttributes.addFlashAttribute("message", "Account created successfully");
		    redirectAttributes.addFlashAttribute("alertClass", "alert-success");
		return "redirect:/";
	}
	
	@GetMapping("/saveInvoice")
	public String saveInvoice(@ModelAttribute("invoice") invoice invoice,
			BindingResult result, ModelMap model,
			RedirectAttributes redirectAttributes
			) {
	invoiceService.save(invoice);
	  String message = "Invoice was successfully created!";
	  redirectAttributes.addFlashAttribute("message", message);
	    redirectAttributes.addFlashAttribute("alertClass", "alert-success");
	    return "redirect:/patients";
	}

	@GetMapping("/view-all-appointments")
	public String viewAllAppointments(Model model) {
		// Get current authenticated user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = authentication.getName();
		
		// Get user roles
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		List<String> roles = authorities.stream()
			.map(GrantedAuthority::getAuthority)
			.collect(Collectors.toList());
		
		// Only allow doctors, receptionists, and admins to view all appointments
		if (!roles.contains("ROLE_DOCTOR") && !roles.contains("ROLE_RECEPTIONIST") && !roles.contains("ROLE_ADMIN")) {
			return "redirect:/";
		}
		
		// Get all appointments
		List<appointment> allAppointments = service.listAll();
		model.addAttribute("appointments", allAppointments);
		model.addAttribute("username", username);
		model.addAttribute("userRoles", roles);
		
		return "view-all-appointments";
	}
}
