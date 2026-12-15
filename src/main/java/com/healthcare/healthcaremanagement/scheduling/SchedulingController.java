package com.healthcare.healthcaremanagement.scheduling;

import com.healthcare.healthcaremanagement.appointment.Appointment;
import com.healthcare.healthcaremanagement.appointment.AppointmentService;
import com.healthcare.healthcaremanagement.doctor.DoctorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;

/**
 * Function 3: Appointment Booking & Scheduling (Controller)
 * @author Theekshana W.H.I.
 */
@Controller
@RequestMapping("/scheduling")
public class SchedulingController {

    @Autowired private SchedulingService schedulingService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private DoctorService doctorService;

    private boolean isAdminOrDoctor(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        return "ADMIN".equals(role) || "DOCTOR".equals(role);
    }

    // CRUD: Read (list doctor schedules)
    @GetMapping
    public String list(HttpSession session, Model model) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";

        String role = (String) session.getAttribute("userRole");
        List<Schedule> schedules;

        if ("DOCTOR".equals(role)) {
            String doctorName = (String) session.getAttribute("loggedInUser");
            schedules = schedulingService.getSchedulesByDoctor(doctorName);
        } else {
            schedules = schedulingService.getAllSchedules();
        }

        String today = java.time.LocalDate.now().toString();

        Map<String, Long> bookedToday = appointmentService.getAll().stream()
                .filter(a -> today.equals(a.getDate())
                        && a.getStatus() != null && !"Cancelled".equalsIgnoreCase(a.getStatus())
                        && a.getDoctorName() != null)
                .collect(Collectors.groupingBy(
                        Appointment::getDoctorName,
                        Collectors.counting()));

        long totalBooked = bookedToday.values().stream().mapToLong(v -> v).sum();
        long availableCount = schedules.stream()
                .filter(s -> s.getStatus() != null && ("Available".equalsIgnoreCase(s.getStatus()) || "Active".equalsIgnoreCase(s.getStatus())))
                .count();
        long fullCount = schedules.stream()
                .filter(s -> s.getStatus() != null && "Full".equalsIgnoreCase(s.getStatus()))
                .count();

        model.addAttribute("schedules", schedules);
        model.addAttribute("bookedToday", bookedToday);
        model.addAttribute("totalBookedToday", totalBooked);
        model.addAttribute("availableCount", availableCount);
        model.addAttribute("fullCount", fullCount);
        model.addAttribute("today", today);
        return "scheduling/list";
    }

    // CRUD: Create (show form)
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";
        Schedule schedule = new Schedule();
        if ("DOCTOR".equals(session.getAttribute("userRole"))) {
            schedule.setDoctorName((String) session.getAttribute("loggedInUser"));
        }
        model.addAttribute("schedule", schedule);
        model.addAttribute("doctors", doctorService.getApprovedDoctors());
        return "scheduling/add";
    }

    // CRUD: Create (save to file)
    @PostMapping("/add")
    public String add(HttpSession session, @ModelAttribute Schedule schedule) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";
        if ("DOCTOR".equals(session.getAttribute("userRole"))) {
            schedule.setDoctorName((String) session.getAttribute("loggedInUser"));
        }
        schedulingService.saveSchedule(schedule);
        return "redirect:/scheduling";
    }

    // CRUD: Update (show edit form)
    @GetMapping("/edit/{id}")
    public String showEditForm(HttpSession session, @PathVariable String id, Model model) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";
        model.addAttribute("schedule", schedulingService.getScheduleById(id));
        return "scheduling/edit";
    }

    // CRUD: Update (save changes to file)
    @PostMapping("/edit/{id}")
    public String edit(HttpSession session, @PathVariable String id, @ModelAttribute Schedule schedule) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";
        if ("DOCTOR".equals(session.getAttribute("userRole"))) {
            schedule.setDoctorName((String) session.getAttribute("loggedInUser"));
        }
        schedulingService.updateSchedule(id, schedule);
        return "redirect:/scheduling";
    }

    // CRUD: Delete (remove schedule record)
    @GetMapping("/delete/{id}")
    public String delete(HttpSession session, @PathVariable String id) {
        if (!isAdminOrDoctor(session)) return "redirect:/login";
        schedulingService.deleteSchedule(id);
        return "redirect:/scheduling";
    }
}
