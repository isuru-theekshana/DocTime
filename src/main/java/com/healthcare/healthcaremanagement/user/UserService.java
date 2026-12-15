package com.healthcare.healthcaremanagement.user;

import com.healthcare.healthcaremanagement.ManagementService;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Function 4: User Management
 * @author Premawansha U.G.M.O.
 */
// Abstraction & Polymorphism: implements generic ManagementService interface
@Service
public class UserService implements ManagementService<User> {

    private static final String FILE_PATH = "src/main/resources/data/users.txt";

    // Polymorphism: @Override | CRUD: Read (all users from file using BufferedReader)
    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return users;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length >= 8) {
                    users.add(new User(
                        p[0].trim(), // id
                        p[1].trim(), // name
                        p[2].trim(), // phone
                        p[3].trim(), // username
                        p[4].trim(), // email
                        p[5].trim(), // password
                        p[6].trim(), // role
                        p[7].trim()  // status
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    // Polymorphism: @Override | CRUD: Create (persist new user to file)
    @Override
    public void save(User user) {
        List<User> users = getAll();
        if (user.getId() == null || user.getId().trim().isEmpty()) {
            user.setId("U" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        if (user.getStatus() == null || user.getStatus().trim().isEmpty()) {
            user.setStatus("Active");
        }
        users.add(user);
        writeAll(users);
    }

    // Polymorphism: @Override | CRUD: Update (modify user details by ID)
    @Override
    public void update(String id, User updated) {
        List<User> users = getAll();
        for (User u : users) {
            if (u.getId().equalsIgnoreCase(id)) {
                u.setName(updated.getName());
                u.setPhone(updated.getPhone());
                u.setUsername(updated.getUsername());
                u.setEmail(updated.getEmail());
                if (updated.getPassword() != null && !updated.getPassword().trim().isEmpty()) {
                    u.setPassword(updated.getPassword());
                }
                u.setRole(updated.getRole());
                u.setStatus(updated.getStatus());
                break;
            }
        }
        writeAll(users);
    }

    // Polymorphism: @Override | CRUD: Delete (remove user by ID from file)
    @Override
    public void delete(String id) {
        List<User> users = getAll();
        users.removeIf(u -> u.getId().equalsIgnoreCase(id));
        writeAll(users);
    }

    // Polymorphism: @Override | CRUD: Read (search user by ID)
    @Override
    public User getById(String id) {
        return getAll().stream()
                .filter(u -> u.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // Query helper: lookup user by username
    public User findByUsername(String username) {
        if (username == null) return null;
        return getAll().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst()
                .orElse(null);
    }

    // Authentication search helper
    public User authenticate(String usernameOrPhoneOrEmail, String password) {
        if (usernameOrPhoneOrEmail == null || password == null) return null;
        String key = usernameOrPhoneOrEmail.trim();
        return getAll().stream()
                .filter(u -> (u.getUsername().equalsIgnoreCase(key) ||
                             u.getPhone().equals(key) ||
                             u.getEmail().equalsIgnoreCase(key)) &&
                             u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    // Filter helper: filter users by role
    public List<User> getUsersByRole(String role) {
        if (role == null || role.trim().isEmpty() || role.equalsIgnoreCase("ALL")) {
            return getAll();
        }
        return getAll().stream()
                .filter(u -> u.getRole().equalsIgnoreCase(role.trim()))
                .collect(Collectors.toList());
    }

    // Status helper: toggle status (Active <-> Disabled)
    public void toggleStatus(String id) {
        User u = getById(id);
        if (u != null) {
            String newStatus = "Active".equalsIgnoreCase(u.getStatus()) ? "Disabled" : "Active";
            u.setStatus(newStatus);
            update(id, u);
        }
    }

    // File I/O: persists user records to disk using BufferedWriter
    private void writeAll(List<User> users) {
        File file = new File(FILE_PATH);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (User u : users) {
                bw.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s",
                        u.getId(),
                        u.getName(),
                        u.getPhone(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getPassword(),
                        u.getRole(),
                        u.getStatus()));
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
