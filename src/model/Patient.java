package model;

/**
 *
 * @author Mostafa
 */
public class Patient extends Person{
    private String address;
    private String dateOfBirth;
    private String gender;
    private String emergencyContact;
    private String allergies;
    private Boolean isActive;

    public Patient(String name, String id, String phone, String address
                , String dateOfBirth, String gender, String emergencyContact,
                String allergies) {
        super(name, id, phone);
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.emergencyContact = emergencyContact;
        this.allergies = allergies;
        this.isActive = true;
    }

    public String getAddress() {
        return address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getAllergies() {
        return allergies;
    }

    public Boolean getIsActive() {
        return isActive;
    }
}
