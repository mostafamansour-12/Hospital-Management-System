package model;

/**
 *
 * @author Mostafa
 */
public class Doctor extends Person {
    private String specialization;
    private String departmentid;
    private int appointmentDuration;
    private int consultationFee;
    private Boolean isActive;

    public Doctor(String name, String id, String specialization, 
                String departmentid, int appointmentDuration, int consultationFee) {
        super(name, id);
        this.specialization = specialization;
        this.departmentid = departmentid;
        this.appointmentDuration = appointmentDuration;
        this.consultationFee = consultationFee;
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getDepartmentid() {
        return departmentid;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public int getConsultationFee() {
        return consultationFee;
    }

    public Boolean getIsActive() {
        return isActive;
    }
    
}
