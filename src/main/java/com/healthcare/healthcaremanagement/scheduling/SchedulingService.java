package com.healthcare.healthcaremanagement.scheduling;

import com.healthcare.healthcaremanagement.ManagementService;
import org.springframework.stereotype.Service;
import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Function 3: Appointment Booking & Scheduling
 * @author Theekshana W.H.I.
 */
// Abstraction & Polymorphism: implements generic ManagementService interface
@Service
public class SchedulingService implements ManagementService<Schedule> {

    private static final String FILE_PATH = "src/main/resources/data/schedules.txt";

    // Algorithm: dynamic time-slot generator based on duration
    public List<String> generateTimeSlots(String startTime, String endTime, int slotDuration) {
        List<String> slots = new ArrayList<>();
        if (startTime == null || endTime == null || slotDuration <= 0) return slots;
        try {
            LocalTime start = parseFlexibleTime(startTime);
            LocalTime end = parseFlexibleTime(endTime);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
            while (start != null && end != null && start.isBefore(end)) {
                slots.add(start.format(formatter));
                start = start.plusMinutes(slotDuration);
            }
        } catch (Exception e) {}
        return slots;
    }

    private LocalTime parseFlexibleTime(String text) {
        if (text == null) return null;
        text = text.trim().toUpperCase();
        String[] patterns = {"hh:mm a", "h:mm a", "HH:mm", "H:mm"};
        for (String p : patterns) {
            try {
                return LocalTime.parse(text, DateTimeFormatter.ofPattern(p));
            } catch (Exception ignored) {}
        }
        return null;
    }

    public List<String> getAvailableSlots(String doctorName, List<String> bookedSlots) {
        if (doctorName == null || doctorName.trim().isEmpty()) return new ArrayList<>();
        List<Schedule> schedules = getSchedulesByDoctor(doctorName);
        if (schedules.isEmpty()) return new ArrayList<>();
        Schedule schedule = schedules.get(0);
        int duration = schedule.getSlotDuration() <= 0 ? 15 : schedule.getSlotDuration();
        List<String> allSlots = generateTimeSlots(
                schedule.getStartTime(),
                schedule.getEndTime(),
                duration
        );
        if (bookedSlots != null && !bookedSlots.isEmpty()) {
            allSlots.removeIf(slot -> bookedSlots.stream().anyMatch(b -> b != null && b.trim().equalsIgnoreCase(slot.trim())));
        }
        return allSlots;
    }

    public List<Schedule> getSchedulesByDoctor(String doctorName) {
        if (doctorName == null) return new ArrayList<>();
        String normTarget = doctorName.replace("Dr. ", "").replace("Dr.", "").trim();
        return getAll().stream()
                .filter(s -> s.getDoctorName() != null &&
                        (s.getDoctorName().replace("Dr. ", "").replace("Dr.", "").trim().equalsIgnoreCase(normTarget)
                        || s.getDoctorName().trim().equalsIgnoreCase(doctorName.trim())))
                .toList();
    }

    public List<Schedule> getAvailableSchedules() {
        return getAll().stream()
                .filter(s -> s.getStatus() != null &&
                        ("Available".equalsIgnoreCase(s.getStatus()) || "Active".equalsIgnoreCase(s.getStatus())))
                .toList();
    }

    // Polymorphism: @Override | CRUD: Read (all schedules from file using BufferedReader)
    @Override
    public List<Schedule> getAll() {
        List<Schedule> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length == 8) {
                    list.add(new Schedule(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                            p[4].trim(), p[5].trim(), p[6].trim(),
                            Integer.parseInt(p[7].trim())));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Polymorphism: @Override | CRUD: Create (persist new schedule to file)
    @Override
    public void save(Schedule s) {
        List<Schedule> list = getAll();
        if (s.getId() == null || s.getId().trim().isEmpty()) {
            s.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        s.setStatus("Available");
        list.add(s);
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Update (modify schedule details by ID)
    @Override
    public void update(String id, Schedule updated) {
        List<Schedule> list = getAll();
        for (Schedule s : list) {
            if (s.getId().equals(id)) {
                s.setDoctorName(updated.getDoctorName());
                s.setAvailableDays(updated.getAvailableDays());
                s.setStartTime(updated.getStartTime());
                s.setEndTime(updated.getEndTime());
                s.setRoomNumber(updated.getRoomNumber());
                s.setSlotDuration(updated.getSlotDuration());
                s.setStatus(updated.getStatus());
            }
        }
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Delete (remove schedule by ID from file)
    @Override
    public void delete(String id) {
        List<Schedule> list = getAll();
        list.removeIf(s -> s.getId().equals(id));
        writeAll(list);
    }

    // Polymorphism: @Override | CRUD: Read (search schedule by ID)
    @Override
    public Schedule getById(String id) {
        return getAll().stream()
                .filter(s -> s.getId().equals(id))
                .findFirst().orElse(null);
    }

    // Delegated wrapper methods
    public List<Schedule> getAllSchedules() { return getAll(); }
    public void saveSchedule(Schedule s) { save(s); }
    public void updateSchedule(String id, Schedule s) { update(id, s); }
    public void deleteSchedule(String id) { delete(id); }
    public Schedule getScheduleById(String id) { return getById(id); }

    // File I/O: persists schedule records to disk using BufferedWriter
    private void writeAll(List<Schedule> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Schedule s : list) {
                bw.write(s.getId() + "," + s.getDoctorName() + "," +
                        s.getAvailableDays() + "," + s.getStartTime() + "," +
                        s.getEndTime() + "," + s.getRoomNumber() + "," +
                        s.getStatus() + "," + s.getSlotDuration());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
