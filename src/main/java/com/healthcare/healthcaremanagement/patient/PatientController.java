package com.healthcare.healthcaremanagement.patient;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Function 1: Patient Registration & Profile Management (Controller)
 * @author Randeniya S.M.
 */
@Controller
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    // CRUD: Read (list all patients)
    @GetMapping
    public String listPatients(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (!"ADMIN".equals(role) && !"DOCTOR".equals(role)) return "redirect:/login";
        model.addAttribute("patients", patientService.getAllPatients());
        return "patient/list";
    }

    // CRUD: Create (show form)
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("patient", new Patient());
        return "patient/add";
    }

    // CRUD: Create (save to file)
    @PostMapping("/add")
    public String addPatient(HttpSession session, @ModelAttribute Patient patient) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        patientService.savePatient(patient);
        return "redirect:/patients";
    }

    // CRUD: Update (show edit form)
    @GetMapping("/edit/{id}")
    public String showEditForm(HttpSession session, @PathVariable String id, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("patient", patientService.getPatientById(id));
        return "patient/edit";
    }

    // CRUD: Update (save changes to file)
    @PostMapping("/edit/{id}")
    public String editPatient(HttpSession session, @PathVariable String id, @ModelAttribute Patient patient) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        patientService.updatePatient(id, patient);
        return "redirect:/patients";
    }

    // CRUD: Delete (remove patient record)
    @GetMapping("/delete/{id}")
    public String deletePatient(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        patientService.deletePatient(id);
        return "redirect:/patients";
    }
}
