package com.healthcare.healthcaremanagement;

import com.healthcare.healthcaremanagement.admin.Admin;
import com.healthcare.healthcaremanagement.admin.AdminService;
import com.healthcare.healthcaremanagement.doctor.Doctor;
import com.healthcare.healthcaremanagement.doctor.DoctorService;
import com.healthcare.healthcaremanagement.patient.Patient;
import com.healthcare.healthcaremanagement.patient.PatientService;
import com.healthcare.healthcaremanagement.user.User;
import com.healthcare.healthcaremanagement.user.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired private AdminService adminService;
    @Autowired private DoctorService doctorService;
    @Autowired private PatientService patientService;
    @Autowired private UserService userService;

    @GetMapping("/")
    public String root() { return "redirect:/login"; }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session, Model model) {

        // 1. Check Central User Directory (Premawansha - Function 4)
        User user = userService.authenticate(username, password);
        if (user != null) {
            if (!"Active".equalsIgnoreCase(user.getStatus())) {
                model.addAttribute("error", "Your account is currently " + user.getStatus() + ". Please contact administrator.");
                return "login";
            }
            session.setAttribute("loggedInUser", user.getName());
            session.setAttribute("userRole", user.getRole().toUpperCase());
            session.setAttribute("userId", user.getId());
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/home/admin";
            } else if ("DOCTOR".equalsIgnoreCase(user.getRole())) {
                session.setAttribute("doctorId", user.getId());
                return "redirect:/home/doctor";
            } else if ("PATIENT".equalsIgnoreCase(user.getRole())) {
                session.setAttribute("patientId", user.getId());
                return "redirect:/home/patient";
            }
        }

        // 2. Check Admin
        Admin admin = adminService.findByUsername(username);
        if (admin != null && admin.getPassword().equals(password)) {
            session.setAttribute("loggedInUser", admin.getName());
            session.setAttribute("userRole", "ADMIN");
            return "redirect:/home/admin";
        }

        // 3. Check Doctor (username = name)
        Doctor doctor = doctorService.findByNameAndPassword(username, password);
        if (doctor != null) {
            session.setAttribute("loggedInUser", doctor.getName());
            session.setAttribute("userRole", "DOCTOR");
            session.setAttribute("doctorId", doctor.getId());
            return "redirect:/home/doctor";
        }

        // 4. Check Patient (username = phone)
        Patient patient = patientService.findByPhoneAndPassword(username, password);
        if (patient != null) {
            session.setAttribute("loggedInUser", patient.getName());
            session.setAttribute("userRole", "PATIENT");
            session.setAttribute("patientId", patient.getId());
            return "redirect:/home/patient";
        }

        model.addAttribute("error", "Invalid username or password! Please try again.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
