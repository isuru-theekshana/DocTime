package com.healthcare.healthcaremanagement.doctor;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Function 2: Doctor & Schedule Management (Controller)
 * @author Ekanayaka E.M.C.S.K.
 */
@Controller
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    // CRUD: Read (list all doctors)
    @GetMapping
    public String listDoctors(HttpSession session, Model model) {
        if (session.getAttribute("userRole") == null) return "redirect:/login";
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "doctor/list";
    }

    // CRUD: Create (show form)
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("doctor", new Doctor());
        return "doctor/add";
    }

    // CRUD: Create (save to file)
    @PostMapping("/add")
    public String addDoctor(HttpSession session, @ModelAttribute Doctor doctor) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        doctorService.saveDoctor(doctor);
        return "redirect:/doctors";
    }

    // CRUD: Update (show edit form)
    @GetMapping("/edit/{id}")
    public String showEditForm(HttpSession session, @PathVariable String id, Model model) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("doctor", doctorService.getDoctorById(id));
        return "doctor/edit";
    }

    // CRUD: Update (save changes to file)
    @PostMapping("/edit/{id}")
    public String editDoctor(HttpSession session, @PathVariable String id, @ModelAttribute Doctor doctor) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        doctorService.updateDoctor(id, doctor);
        return "redirect:/doctors";
    }

    // CRUD: Delete (remove doctor record)
    @GetMapping("/delete/{id}")
    public String deleteDoctor(HttpSession session, @PathVariable String id) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        doctorService.deleteDoctor(id);
        return "redirect:/doctors";
    }
}
