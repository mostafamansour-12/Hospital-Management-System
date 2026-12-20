package model;

/**
 *
 * @author Mostafa
 */
public class Doctor extends Person {
    private String specialization;
    private String departmentId;
    private int appointmentDuration;
    private double consultationFee;
    private Boolean isActive;
    private WorkingSchedule workingSchedule;

    public Doctor(String id, String name, String phone, String departmentId, 
                String specialization, double consultationFee, 
                int appointmentDuration, WorkingSchedule workingSchedule) {
        super(name, id, phone);
        this.specialization = specialization;
        this.departmentId = departmentId;
        this.appointmentDuration = appointmentDuration;
        this.consultationFee = consultationFee;
        this.workingSchedule = workingSchedule;
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = true;
    }

    public void setActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public Boolean isActive() {
        return isActive;
    }
    
    public WorkingSchedule getWorkingSchedule() {
        return workingSchedule;
    }

    @Override
    public String getId() {
        return super.getId();
    }
}
