package services;

import java.util.ArrayList;
import java.util.List;

import exceptions.EntityNotFoundException;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import model.Doctor;
import model.WorkingSchedule;
import storage.DataStorage;
import util.IdGenerator;
import util.Validator;

/**
 *
 * @author Mostafa
 */
public class Doctorservice {
    private DataStorage<Doctor> doctorStorage;
    private IdGenerator idGenerator;

    public Doctorservice(DataStorage<Doctor> doctorStorage, IdGenerator idGenerator) {
        this.doctorStorage = doctorStorage;
        this.idGenerator = idGenerator;
    }

    public Doctor addDoctor(String name, String phone, String departmentId, String specialty, double fee, int durationMinutes, WorkingSchedule schedule) throws ValidationException, PersistenceException {
        checkFields(name, phone, departmentId, specialty, fee, durationMinutes, schedule);
        Doctor doctor = new Doctor(idGenerator.next("DR"), name.trim(), phone, departmentId, specialty.trim(), fee, durationMinutes, schedule);
        doctorStorage.save(doctor);
        return doctor;
    }

    public void editDoctor(Doctor doctor)
            throws EntityNotFoundException, ValidationException, PersistenceException {
        Doctor old = getDoctor(doctor.getId());
        checkFields(doctor.getName(), doctor.getPhone(), doctor.getDepartmentId(), doctor.getSpecialization(),
                doctor.getConsultationFee(), doctor.getAppointmentDuration(), doctor.getWorkingSchedule());
        doctor.setActive(old.isActive());
        doctorStorage.save(doctor);
    }

    public void deactivateDoctor(String doctorId) throws EntityNotFoundException, PersistenceException {
        Doctor doctor = doctorStorage.findById(doctorId);
        doctor.deactivate();
        try {
            doctorStorage.save(doctor);
        } catch (Exception e) {
            doctor.activate();
            throw new PersistenceException("Failed to deactivate doctor: " + e.getMessage());
        }
    }

    public List<Doctor> getByDepartment(String departmentId) {
    List<Doctor> result = new ArrayList<>();
    for (Doctor d : doctorStorage.findAll()) {
        if (d.getDepartmentId().equals(departmentId)) {
            result.add(d);
        }
    }
    return result;
    }

    public List<Doctor> getAll() {
        return doctorStorage.findAll();
    }

    public Doctor getDoctor(String doctorId) throws EntityNotFoundException {
        Doctor doctor = doctorStorage.findById(doctorId);
        if (doctor == null) {
            throw new EntityNotFoundException("Doctor not found: " + doctorId);
        }
        return doctor;
    }

    private void checkFields(String name, String phone, String departmentId, String specialty, double fee, int durationMinutes, WorkingSchedule schedule) throws ValidationException {
        if (!Validator.isValidName(name)) {
            throw new ValidationException("Invalid doctor name");
        }
        if (!Validator.isValidPhone(phone)) {
            throw new ValidationException("Invalid phone number");
        }
        if (!Validator.isNotBlank(departmentId) || !Validator.isNotBlank(specialty)) {
            throw new ValidationException("Department and specialty are required");
        }
        if (!Validator.isPositive(fee) || durationMinutes <= 0) {
            throw new ValidationException("The fee and the appointment duration must be more than 0");
        }
        if (schedule == null) {
            throw new ValidationException("Working schedule is required");
        }
    }
}
