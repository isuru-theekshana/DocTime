package com.healthcare.healthcaremanagement.patient;

import com.healthcare.healthcaremanagement.ManagementService;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.*;

/**
 * Function 1: Patient Registration & Profile Management
 * @author Randeniya S.M.
 */
// Abstraction & Polymorphism: implements generic ManagementService interface
@Service
public class PatientService implements ManagementService<Patient> {

    private static final String FILE_PATH = "src/main/resources/data/patients.txt";

    // Polymorphism: @Override | CRUD: Read (all patients from file using BufferedReader)
    @Override
    public List<Patient> getAll() {
        List<Patient> patients = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length == 7) {
                    patients.add(new Patient(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()),
                            p[3].trim(), p[4].trim(), p[5].trim(), p[6].trim()));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return patients;
    }

    // Polymorphism: @Override | CRUD: Create (persist new patient to file)
    @Override
    public void save(Patient patient) {
        List<Patient> patients = getAll();
        if (patient.getId() == null || patient.getId().trim().isEmpty()) {
            patient.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        if (patient.getStatus() == null || patient.getStatus().trim().isEmpty()) {
            patient.setStatus("Pending");
        }
        patients.add(patient);
        writeAll(patients);
    }

    // Polymorphism: @Override | CRUD: Update (modify patient details by ID)
    @Override
    public void update(String id, Patient updated) {
        List<Patient> patients = getAll();
        for (Patient p : patients) {
            if (p.getId().equals(id)) {
                p.setName(updated.getName());
                p.setAge(updated.getAge());
                p.setGender(updated.getGender());
                p.setPhone(updated.getPhone());
                p.setPassword(updated.getPassword());
                p.setStatus(updated.getStatus());
            }
        }
        writeAll(patients);
    }

    // Polymorphism: @Override | CRUD: Delete (remove patient by ID from file)
    @Override
    public void delete(String id) {
        List<Patient> patients = getAll();
        patients.removeIf(p -> p.getId().equals(id));
        writeAll(patients);
    }

    // Polymorphism: @Override | CRUD: Read (search patient by ID)
    @Override
    public Patient getById(String id) {
        return getAll().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst().orElse(null);
    }

    // Authentication search helper: checks credentials of approved patient
    public Patient findByPhoneAndPassword(String phone, String password) {
        return getAll().stream()
                .filter(p -> p.getPhone().equals(phone)
                        && p.getPassword().equals(password)
                        && "Approved".equalsIgnoreCase(p.getStatus()))
                .findFirst().orElse(null);
    }

    // Status update: approve patient
    public void approvePatient(String id) {
        List<Patient> patients = getAll();
        for (Patient p : patients) {
            if (p.getId().equals(id)) p.setStatus("Approved");
        }
        writeAll(patients);
    }

    // Status update: reject patient
    public void rejectPatient(String id) {
        List<Patient> patients = getAll();
        for (Patient p : patients) {
            if (p.getId().equals(id)) p.setStatus("Rejected");
        }
        writeAll(patients);
    }

    public List<Patient> getPendingPatients() {
        return getAll().stream()
                .filter(p -> "Pending".equalsIgnoreCase(p.getStatus()))
                .toList();
    }

    public List<Patient> getApprovedPatients() {
        return getAll().stream()
                .filter(p -> "Approved".equalsIgnoreCase(p.getStatus()))
                .toList();
    }

    // Delegated wrapper methods
    public List<Patient> getAllPatients() { return getAll(); }
    public void savePatient(Patient p) { save(p); }
    public void updatePatient(String id, Patient p) { update(id, p); }
    public void deletePatient(String id) { delete(id); }
    public Patient getPatientById(String id) { return getById(id); }

    // File I/O: persists patient records to disk using BufferedWriter
    private void writeAll(List<Patient> patients) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Patient p : patients) {
                bw.write(p.getId() + "," + p.getName() + "," + p.getAge() + "," +
                        p.getGender() + "," + p.getPhone() + "," +
                        p.getPassword() + "," + p.getStatus());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
