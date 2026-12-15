package com.healthcare.healthcaremanagement.appointment;

import com.healthcare.healthcaremanagement.ManagementService;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Function 3: Appointment Booking & Scheduling
 * @author Theekshana W.H.I.
 */
// Abstraction & Polymorphism: implements generic ManagementService interface
@Service
public class AppointmentService implements ManagementService<Appointment> {

    private static final String FILE_PATH = "src/main/resources/data/appointments.txt";

    // Algorithm: PriorityQueue to prioritize emergency appointments (1=High urgency)
    public List<Appointment> getAppointmentsByPriority() {
        List<Appointment> allList = new ArrayList<>(getAll());
        List<Appointment> result = new ArrayList<>();

        List<String> dates = allList.stream()
                .map(Appointment::getDate)
                .distinct()
                .sorted()
                .toList();

        for (String date : dates) {
            List<Appointment> dayList = allList.stream()
                    .filter(a -> a.getDate().equals(date))
                    .collect(Collectors.toList());

            // Collections: Min-Heap PriorityQueue ordered by urgency level
            PriorityQueue<Appointment> priorityQueue = new PriorityQueue<>(
                    Comparator.comparingInt(Appointment::getUrgency)
            );
            priorityQueue.addAll(dayList);

            List<Appointment> urgencySorted = new ArrayList<>();
            while (!priorityQueue.isEmpty()) {
                urgencySorted.add(priorityQueue.poll());
            }

            List<String> urgencyLevels = urgencySorted.stream()
                    .map(a -> String.valueOf(a.getUrgency()))
                    .distinct()
                    .sorted()
                    .toList();

            for (String urgency : urgencyLevels) {
                List<Appointment> urgencyGroup = urgencySorted.stream()
                        .filter(a -> String.valueOf(a.getUrgency()).equals(urgency))
                        .collect(Collectors.toList());

                // Algorithm: Bubble Sort to order appointments chronologically by time slot
                int n = urgencyGroup.size();
                for (int i = 0; i < n - 1; i++) {
                    for (int j = 0; j < n - i - 1; j++) {
                        int time1 = convertToMinutes(urgencyGroup.get(j).getTimeSlot());
                        int time2 = convertToMinutes(urgencyGroup.get(j + 1).getTimeSlot());
                        if (time1 > time2) {
                            Appointment temp = urgencyGroup.get(j);
                            urgencyGroup.set(j, urgencyGroup.get(j + 1));
                            urgencyGroup.set(j + 1, temp);
                        }
                    }
                }
                result.addAll(urgencyGroup);
            }
        }
        return result;
    }

    // Algorithm: Bubble Sort by date and time slot
    public List<Appointment> getAppointmentsSortedByTime() {
        List<Appointment> list = new ArrayList<>(getAll());
        int n = list.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                boolean shouldSwap = false;
                int dateCompare = list.get(j).getDate().compareTo(list.get(j + 1).getDate());

                if (dateCompare > 0) {
                    shouldSwap = true;
                } else if (dateCompare == 0) {
                    int time1 = convertToMinutes(list.get(j).getTimeSlot());
                    int time2 = convertToMinutes(list.get(j + 1).getTimeSlot());
                    if (time1 > time2) shouldSwap = true;
                }

                if (shouldSwap) {
                    Appointment temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
        return list;
    }

    private int convertToMinutes(String timeSlot) {
        if (timeSlot == null) return 0;
        timeSlot = timeSlot.trim().toUpperCase();
        String[] patterns = {"hh:mm a", "h:mm a", "HH:mm", "H:mm"};
        for (String p : patterns) {
            try {
                java.time.LocalTime time = java.time.LocalTime.parse(
                        timeSlot, java.time.format.DateTimeFormatter.ofPattern(p));
                return time.getHour() * 60 + time.getMinute();
            } catch (Exception ignored) {}
        }
        return 0;
    }

    // Polymorphism: @Override | CRUD: Read (all appointments from file using BufferedReader)
    @Override
    public List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length == 7) {
                    list.add(new Appointment(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), p[4].trim(),
                            p[5].trim(), Integer.parseInt(p[6].trim())));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Polymorphism: @Override | CRUD: Create (persist new appointment to file)
    @Override
    public void save(Appointment a) {
        List<Appointment> list = getAll();
        if (a.getId() == null || a.getId().trim().isEmpty()) {
            a.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        list.add(a);
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Update (modify appointment details by ID)
    @Override
    public void update(String id, Appointment updated) {
        List<Appointment> list = getAll();
        for (Appointment a : list) {
            if (a.getId().equals(id)) {
                a.setPatientName(updated.getPatientName());
                a.setDoctorName(updated.getDoctorName());
                a.setDate(updated.getDate());
                a.setTimeSlot(updated.getTimeSlot());
                a.setStatus(updated.getStatus());
                a.setUrgency(updated.getUrgency());
            }
        }
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Delete (remove appointment by ID from file)
    @Override
    public void delete(String id) {
        List<Appointment> list = getAll();
        list.removeIf(a -> a.getId().equals(id));
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Read (search appointment by ID)
    @Override
    public Appointment getById(String id) {
        return getAll().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst().orElse(null);
    }

    // Conflict validation helper: prevents double-booking the same doctor at the same slot
    public boolean isSlotAlreadyBooked(String doctorName, String date, String timeSlot) {
        if (doctorName == null || date == null || timeSlot == null) return false;
        String docNorm = doctorName.replace("Dr. ", "").replace("Dr.", "").trim();
        return getAll().stream()
                .anyMatch(a -> a.getDoctorName() != null
                        && a.getDoctorName().replace("Dr. ", "").replace("Dr.", "").trim().equalsIgnoreCase(docNorm)
                        && date.equals(a.getDate())
                        && timeSlot.trim().equalsIgnoreCase(a.getTimeSlot() != null ? a.getTimeSlot().trim() : "")
                        && !"Cancelled".equalsIgnoreCase(a.getStatus()));
    }

    // Delegated wrapper methods
    public List<Appointment> getAllAppointments() { return getAll(); }
    public void saveAppointment(Appointment a) { save(a); }
    public void updateAppointment(String id, Appointment a) { update(id, a); }
    public void deleteAppointment(String id) { delete(id); }
    public Appointment getAppointmentById(String id) { return getById(id); }

    // File I/O: persists appointment records to disk using BufferedWriter
    private void writeAll(List<Appointment> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Appointment a : list) {
                bw.write(a.getId() + "," + a.getPatientName() + "," +
                        a.getDoctorName() + "," + a.getDate() + "," +
                        a.getTimeSlot() + "," + a.getStatus() + "," +
                        a.getUrgency());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
