package model;

import java.time.LocalDate;
import java.time.LocalTime;
import enums.AppointmentStatus;

/**
 *
 * @author Mostafa
 */
public class Appointment {
    private String id;
    private LocalDate date;
    private LocalTime time;
    private AppointmentStatus status;

    public Appointment(String id, LocalDate date, LocalTime time) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.status = AppointmentStatus.BOOKED;
    }

    public void changeStatus(AppointmentStatus newStatus) {
        this.status = newStatus;
    }

    public String getId() {
        return id;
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
}
