package model;

/**
 *
 * @author Mostafa
 */
public class Patient extends Person{
    private String address;
    private String phoneNumber;
    private String dateOfBirth;
    private String gender;
    private String emergencyContact;
    private String allergies;
    private Boolean isActive;

    public Patient(String name, String id, String address, String phoneNumber
                , String dateOfBirth, String gender, String emergencyContact,
                String allergies) {
        super(name, id);
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.emergencyContact = emergencyContact;
        this.allergies = allergies;
        this.isActive = true;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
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
