package model;

import java.time.LocalDate;
import java.time.LocalTime;
import enums.AppointmentStatus;

/**
 *
 * @author Mostafa
 */
public class Appointment implements Identifiable {
    private String id;
    private String patientId;
    private String doctorId;
    private LocalDate date;
    private LocalTime time;
    private AppointmentStatus status;

    public Appointment(String id, String patientId, String doctorId, LocalDate date, LocalTime time) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = AppointmentStatus.BOOKED;
    }

    public void changeStatus(AppointmentStatus newStatus) {
        this.status = newStatus;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean holdsSlot() {
        return status != AppointmentStatus.CANCELLED && status != AppointmentStatus.NO_SHOW;
    }
}
