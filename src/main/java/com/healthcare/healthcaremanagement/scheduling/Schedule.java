package com.healthcare.healthcaremanagement.scheduling;

// Entity model representing doctor schedules
public class Schedule {

    // Encapsulation: private attributes
    private String id;
    private String doctorName;
    private String availableDays;
    private String startTime;
    private String endTime;
    private String roomNumber;
    private String status;
    private int slotDuration;
    private int maxPatients = 15;

    // Polymorphism: constructor overloading
    public Schedule() {}

    public Schedule(String id, String doctorName, String availableDays,
                    String startTime, String endTime, String roomNumber,
                    String status, int slotDuration) {
        this.id = id;
        this.doctorName = doctorName;
        this.availableDays = availableDays;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomNumber = roomNumber;
        this.status = status;
        this.slotDuration = slotDuration;
    }

    // Encapsulation: public getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getAvailableDays() { return availableDays; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getSlotDuration() { return slotDuration; }
    public void setSlotDuration(int slotDuration) { this.slotDuration = slotDuration; }

    // Derived/Encapsulated property: calculates maximum patients based on start time, end time and slot duration
    public int getMaxPatients() {
        if (slotDuration <= 0) return 15;
        try {
            java.time.format.DateTimeFormatter[] patterns = {
                java.time.format.DateTimeFormatter.ofPattern("hh:mm a"),
                java.time.format.DateTimeFormatter.ofPattern("h:mm a"),
                java.time.format.DateTimeFormatter.ofPattern("HH:mm"),
                java.time.format.DateTimeFormatter.ofPattern("H:mm")
            };
            java.time.LocalTime start = null;
            java.time.LocalTime end = null;
            if (startTime != null) {
                String sStr = startTime.trim().toUpperCase();
                for (java.time.format.DateTimeFormatter p : patterns) {
                    try { start = java.time.LocalTime.parse(sStr, p); break; } catch (Exception ignored) {}
                }
            }
            if (endTime != null) {
                String eStr = endTime.trim().toUpperCase();
                for (java.time.format.DateTimeFormatter p : patterns) {
                    try { end = java.time.LocalTime.parse(eStr, p); break; } catch (Exception ignored) {}
                }
            }
            if (start != null && end != null && start.isBefore(end)) {
                long minutes = java.time.Duration.between(start, end).toMinutes();
                int count = (int) (minutes / slotDuration);
                return count > 0 ? count : 12;
            }
        } catch (Exception ignored) {}
        return 15;
    }

    public void setMaxPatients(int maxPatients) {
        this.maxPatients = maxPatients;
    }

    // Polymorphism: method overriding
    @Override
    public String toString() {
        return "Schedule [ID=" + id + ", Doctor=" + doctorName + ", Days=" + availableDays +
                ", Time=" + startTime + " - " + endTime + ", Room=" + roomNumber + ", Status=" + status + "]";
    }
}
