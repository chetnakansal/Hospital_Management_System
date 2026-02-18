package com.company.varnaa;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/signup")
    public String showSignupForm(@RequestParam(required = false) String role, Model model) {
        User user = new User();
        
        // Pre-select role if provided
        if (role != null && !role.trim().isEmpty()) {
            try {
                User.UserRole userRole = User.UserRole.valueOf(role.toUpperCase());
                user.setRole(userRole);
            } catch (IllegalArgumentException e) {
                // Invalid role, ignore
            }
        }
        
        model.addAttribute("user", user);
        return "signup";
    }
    
    @PostMapping("/register")
    public String registerUser(@Valid User user, BindingResult result, 
                             @RequestParam String confirmPassword,
                             RedirectAttributes redirectAttributes) {
        
        // Check for validation errors
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please correct the errors below");
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/signup";
        }
        
        // Check if passwords match
        if (!user.getPassword().equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/signup";
        }
        
        // Validate role selection
        if (user.getRole() == null) {
            redirectAttributes.addFlashAttribute("error", "Please select your role");
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/signup";
        }
        
        // Validate specialization for doctors
        if (user.getRole() == User.UserRole.DOCTOR && 
            (user.getSpecialization() == null || user.getSpecialization().trim().isEmpty())) {
            redirectAttributes.addFlashAttribute("error", "Specialization is required for doctors");
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/signup";
        }
        
        try {
            // Create user with selected role
            User savedUser = userService.createUser(user);
            
            String roleDisplayName = getRoleDisplayName(user.getRole());
            redirectAttributes.addFlashAttribute("message", 
                "Account created successfully! Welcome " + savedUser.getFullName() + " (" + roleDisplayName + ")");
            redirectAttributes.addFlashAttribute("alertClass", "alert-success");
            
            // Redirect to login with appropriate role
            return "redirect:/login?role=" + user.getRole().name().toLowerCase();
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/signup";
        }
    }
    
    private String getRoleDisplayName(User.UserRole role) {
        switch (role) {
            case PATIENT: return "Patient";
            case DOCTOR: return "Doctor";
            case RECEPTIONIST: return "Receptionist";
            case ADMIN: return "Administrator";
            default: return "User";
        }
    }
    
    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) String role, 
                               @RequestParam(required = false) String error,
                               Model model) {
        model.addAttribute("role", role);
        model.addAttribute("error", error);
        return "loginForm";
    }
    
    @GetMapping("/admin/createUser")
    public String showCreateUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/createUser";
    }
    
    @PostMapping("/admin/createUser")
    public String createUser(@Valid User user, BindingResult result, 
                           RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please correct the errors below");
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/admin/createUser";
        }
        
        try {
            User savedUser = userService.createUser(user);
            redirectAttributes.addFlashAttribute("message", 
                "User created successfully: " + savedUser.getUsername());
            redirectAttributes.addFlashAttribute("alertClass", "alert-success");
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("user", user);
        }
        
        return "redirect:/admin/createUser";
    }
}
