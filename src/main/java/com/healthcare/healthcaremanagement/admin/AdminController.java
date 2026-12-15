package com.healthcare.healthcaremanagement.admin;

import com.healthcare.healthcaremanagement.doctor.DoctorService;
import com.healthcare.healthcaremanagement.patient.PatientService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Function 5: Admin Dashboard & System Control (Controller)
 * @author Suriyapperuma S.K.R. - Group Admin / Project Owner
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AdminService adminService;
    @Autowired private DoctorService doctorService;
    @Autowired private PatientService patientService;

    // CRUD: Read (list all admins)
    @GetMapping
    public String listAdmins(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole")))
            return "redirect:/login";
        model.addAttribute("admins", adminService.getAllAdmins());
        model.addAttribute("pendingDoctors", doctorService.getPendingDoctors().size());
        model.addAttribute("pendingPatients", patientService.getPendingPatients().size());
        return "admin/list";
    }

    // CRUD: Create (show form)
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("admin", new Admin());
        return "admin/add";
    }

    // CRUD: Create (save to file)
    @PostMapping("/add")
    public String add(HttpSession session, @ModelAttribute Admin admin) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        adminService.saveAdmin(admin);
        return "redirect:/admin";
    }

    // CRUD: Update (show edit form)
    @GetMapping("/edit/{id}")
    public String showEditForm(HttpSession session, @PathVariable String id, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("admin", adminService.getAdminById(id));
        return "admin/edit";
    }

    // CRUD: Update (save changes to file)
    @PostMapping("/edit/{id}")
    public String edit(HttpSession session, @PathVariable String id, @ModelAttribute Admin admin) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        adminService.updateAdmin(id, admin);
        return "redirect:/admin";
    }

    // CRUD: Delete (remove admin record)
    @GetMapping("/delete/{id}")
    public String delete(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        adminService.deleteAdmin(id);
        return "redirect:/admin";
    }

    // Approvals: View pending requests
    @GetMapping("/requests")
    public String viewRequests(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("pendingDoctors", doctorService.getPendingDoctors());
        model.addAttribute("pendingPatients", patientService.getPendingPatients());
        return "admin/requests";
    }

    // Approvals: Approve doctor
    @GetMapping("/approve/doctor/{id}")
    public String approveDoctor(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        doctorService.approveDoctor(id);
        return "redirect:/admin/requests";
    }

    // Approvals: Reject doctor
    @GetMapping("/reject/doctor/{id}")
    public String rejectDoctor(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        doctorService.rejectDoctor(id);
        return "redirect:/admin/requests";
    }

    // Approvals: Approve patient
    @GetMapping("/approve/patient/{id}")
    public String approvePatient(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        patientService.approvePatient(id);
        return "redirect:/admin/requests";
    }

    // Approvals: Reject patient
    @GetMapping("/reject/patient/{id}")
    public String rejectPatient(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        patientService.rejectPatient(id);
        return "redirect:/admin/requests";
    }
}
