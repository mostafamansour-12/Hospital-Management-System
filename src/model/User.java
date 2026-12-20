package model;

import java.io.Serializable;
import enums.Role;

/**
 *
 * @author Mostafa
 */
public class User implements Identifiable, Serializable {
    private String id;
    private String name;
    private String password;
    private Role role;
    private String doctorId;
    private Boolean isActive;

    public User(String id, String name, String password, Role role) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
