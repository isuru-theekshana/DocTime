package com.healthcare.healthcaremanagement.appointment;

// Entity model representing an appointment booking
public class Appointment {

    // Encapsulation: private attributes
    private String id;
    private String patientName;
    private String doctorName;
    private String date;
    private String timeSlot;
    private String status;
    private int urgency; // 1=High, 2=Medium, 3=Low

    // Polymorphism: constructor overloading
    public Appointment() {}

    public Appointment(String id, String patientName, String doctorName,
                       String date, String timeSlot, String status, int urgency) {
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
        this.urgency = urgency;
    }

    // Encapsulation: public getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getUrgency() { return urgency; }
    public void setUrgency(int urgency) { this.urgency = urgency; }

    // Polymorphism: method overriding
    @Override
    public String toString() {
        return "Appointment [ID=" + id + ", Patient=" + patientName + ", Doctor=" + doctorName +
                ", Date=" + date + ", Slot=" + timeSlot + ", Status=" + status + ", Urgency=" + urgency + "]";
    }
}
