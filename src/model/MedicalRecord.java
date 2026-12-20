package model;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Mostafa
 */
public class MedicalRecord {
    private String patientId;
    private List<Consultation> consultations;

    public MedicalRecord(String patientId, List<Consultation> consultations) {
        this.patientId = patientId;
        if (consultations == null){
            this.consultations = new ArrayList<>();
        }
        else{
            this.consultations = consultations;
        }
    }

    public String getPatientId() {
        return patientId;
    }

    public List<Consultation> getConsultations() {
        return consultations;
    }
    
    public int getConsultationCount() {
        return consultations.size();
    }
}
