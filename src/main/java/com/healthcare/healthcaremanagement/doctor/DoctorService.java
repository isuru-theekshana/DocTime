package com.healthcare.healthcaremanagement.doctor;

import com.healthcare.healthcaremanagement.ManagementService;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.*;

/**
 * Function 2: Doctor & Schedule Management
 * @author Ekanayaka E.M.C.S.K.
 */
// Abstraction & Polymorphism: implements generic ManagementService interface
@Service
public class DoctorService implements ManagementService<Doctor> {

    private static final String FILE_PATH = "src/main/resources/data/doctors.txt";

    // Polymorphism: @Override | CRUD: Read (all doctors from file using BufferedReader)
    @Override
    public List<Doctor> getAll() {
        List<Doctor> doctors = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length == 7) {
                    doctors.add(new Doctor(p[0].trim(), p[1].trim(), p[2].trim(),
                            p[3].trim(), p[4].trim(), p[5].trim(), p[6].trim()));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    // Polymorphism: @Override | CRUD: Create (persist new doctor to file)
    @Override
    public void save(Doctor doctor) {
        List<Doctor> doctors = getAll();
        if (doctor.getId() == null || doctor.getId().trim().isEmpty()) {
            doctor.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        if (doctor.getStatus() == null || doctor.getStatus().trim().isEmpty()) {
            doctor.setStatus("Pending");
        }
        doctors.add(doctor);
        writeAll(doctors);
    }

    // Polymorphism: @Override | CRUD: Update (modify doctor details by ID)
    @Override
    public void update(String id, Doctor updated) {
        List<Doctor> doctors = getAll();
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) {
                d.setName(updated.getName());
                d.setPhone(updated.getPhone());
                d.setSpecialization(updated.getSpecialization());
                d.setAvailability(updated.getAvailability());
                d.setPassword(updated.getPassword());
                d.setStatus(updated.getStatus());
            }
        }
        writeAll(doctors);
    }

    // Polymorphism: @Override | CRUD: Delete (remove doctor by ID from file)
    @Override
    public void delete(String id) {
        List<Doctor> doctors = getAll();
        doctors.removeIf(d -> d.getId().equals(id));
        writeAll(doctors);
    }

    // Polymorphism: @Override | CRUD: Read (search doctor by ID)
    @Override
    public Doctor getById(String id) {
        return getAll().stream()
                .filter(d -> d.getId().equals(id))
                .findFirst().orElse(null);
    }

    // Authentication search helper: checks credentials of approved doctor
    public Doctor findByNameAndPassword(String name, String password) {
        return getAll().stream()
                .filter(d -> d.getName().equals(name)
                        && d.getPassword().equals(password)
                        && "Approved".equalsIgnoreCase(d.getStatus()))
                .findFirst().orElse(null);
    }

    // Status update: approve doctor
    public void approveDoctor(String id) {
        List<Doctor> doctors = getAll();
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) d.setStatus("Approved");
        }
        writeAll(doctors);
    }

    // Status update: reject doctor
    public void rejectDoctor(String id) {
        List<Doctor> doctors = getAll();
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) d.setStatus("Rejected");
        }
        writeAll(doctors);
    }

    public List<Doctor> getPendingDoctors() {
        return getAll().stream()
                .filter(d -> "Pending".equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    public List<Doctor> getApprovedDoctors() {
        return getAll().stream()
                .filter(d -> "Approved".equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    // Delegated wrapper methods
    public List<Doctor> getAllDoctors() { return getAll(); }
    public void saveDoctor(Doctor d) { save(d); }
    public void updateDoctor(String id, Doctor d) { update(id, d); }
    public void deleteDoctor(String id) { delete(id); }
    public Doctor getDoctorById(String id) { return getById(id); }

    // File I/O: persists doctor records to disk using BufferedWriter
    private void writeAll(List<Doctor> doctors) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Doctor d : doctors) {
                bw.write(d.getId() + "," + d.getName() + "," + d.getPhone() + "," +
                        d.getSpecialization() + "," + d.getAvailability() + "," +
                        d.getPassword() + "," + d.getStatus());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
