package model;

import enums.QueuePriority;
import enums.QueueStatus;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author Mostafa
 */
public class QueueEntry implements Identifiable, Serializable {
    private String token;
    private String patientId;
    private String doctorId;
    private String appointmentId;
    private QueuePriority priority;
    private QueueStatus status = QueueStatus.WAITING;
    private LocalDateTime arrivalTime;
    private LocalDateTime calledTime;

    public QueueEntry(String token, String patientId, String doctorId,
                      String appointmentId, QueuePriority priority) {
        this.token = token;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.priority = priority;
        this.arrivalTime = LocalDateTime.now();
    }

    @Override
    public String getId() {
        return token;
    }

    public String getToken() {
        return token;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public QueuePriority getPriority() {
        return priority;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public void setStatus(QueueStatus status) {
        this.status = status;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getCalledTime() {
        return calledTime;
    }

    public void setCalledTime(LocalDateTime calledTime) {
        this.calledTime = calledTime;
    }
}
