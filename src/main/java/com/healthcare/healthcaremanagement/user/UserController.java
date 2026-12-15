package com.healthcare.healthcaremanagement.user;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Function 4: User Management (Controller)
 * @author Premawansha U.G.M.O.
 */
@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        return "ADMIN".equalsIgnoreCase(role);
    }

    // CRUD: Read (list users with search & role filter)
    @GetMapping
    public String listUsers(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String role,
                            HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<User> users = userService.getAll();

        if (role != null && !role.trim().isEmpty() && !role.equalsIgnoreCase("ALL")) {
            users = users.stream()
                    .filter(u -> u.getRole().equalsIgnoreCase(role.trim()))
                    .collect(Collectors.toList());
        }

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            users = users.stream()
                    .filter(u -> u.getName().toLowerCase().contains(q) ||
                                 u.getUsername().toLowerCase().contains(q) ||
                                 u.getEmail().toLowerCase().contains(q) ||
                                 u.getPhone().contains(q))
                    .collect(Collectors.toList());
        }

        long activeCount = users.stream().filter(u -> "Active".equalsIgnoreCase(u.getStatus())).count();
        long doctorCount = userService.getAll().stream().filter(u -> "DOCTOR".equalsIgnoreCase(u.getRole())).count();
        long patientCount = userService.getAll().stream().filter(u -> "PATIENT".equalsIgnoreCase(u.getRole())).count();
        long adminCount = userService.getAll().stream().filter(u -> "ADMIN".equalsIgnoreCase(u.getRole())).count();

        model.addAttribute("users", users);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("doctorCount", doctorCount);
        model.addAttribute("patientCount", patientCount);
        model.addAttribute("adminCount", adminCount);
        model.addAttribute("selectedRole", role);
        model.addAttribute("searchQuery", search);

        return "user/list";
    }

    // CRUD: Create (show form)
    @GetMapping("/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", new User());
        return "user/add";
    }

    // CRUD: Create (save to file)
    @PostMapping("/add")
    public String addUser(@ModelAttribute User user,
                          HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";

        // Validate username uniqueness
        if (userService.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error", "Username '" + user.getUsername() + "' is already taken!");
            model.addAttribute("user", user);
            return "user/add";
        }

        userService.save(user);
        return "redirect:/users?success=User+created+successfully";
    }

    // CRUD: Update (show edit form)
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id,
                               HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        User user = userService.getById(id);
        if (user == null) {
            return "redirect:/users?error=User+not+found";
        }
        model.addAttribute("user", user);
        return "user/edit";
    }

    // CRUD: Update (save changes to file)
    @PostMapping("/edit/{id}")
    public String updateUser(@PathVariable String id,
                             @ModelAttribute User user,
                             HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";

        User existing = userService.getById(id);
        if (existing == null) {
            return "redirect:/users?error=User+not+found";
        }

        User byUsername = userService.findByUsername(user.getUsername());
        if (byUsername != null && !byUsername.getId().equalsIgnoreCase(id)) {
            model.addAttribute("error", "Username '" + user.getUsername() + "' is already taken by another account!");
            model.addAttribute("user", user);
            return "user/edit";
        }

        userService.update(id, user);
        return "redirect:/users?updated=User+updated+successfully";
    }

    // CRUD: Update (toggle active/disabled status)
    @GetMapping("/toggle-status/{id}")
    public String toggleStatus(@PathVariable String id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        userService.toggleStatus(id);
        return "redirect:/users?statusChanged=true";
    }

    // CRUD: Delete (remove user record)
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable String id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        userService.delete(id);
        return "redirect:/users?deleted=User+deleted+successfully";
    }
}
