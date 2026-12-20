package services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import enums.AppointmentStatus;
import exceptions.EntityNotFoundException;
import exceptions.InvalidStatusTransitionException;
import exceptions.PersistenceException;
import exceptions.SlotUnavailableException;
import exceptions.ValidationException;
import model.Appointment;
import model.Doctor;
import model.Patient;
import storage.DataStorage;
import util.ActivityLog;
import util.IdGenerator;

/**
 *
 * @author Mostafa
 */
public class AppointmentService {
    private DataStorage<Appointment> appointmentStorage;
    private DataStorage<Doctor> doctorStorage;
    private DataStorage<Patient> patientStorage;
    private IdGenerator idGenerator;
    private ActivityLog activityLog;

    public AppointmentService(DataStorage<Appointment> appointmentStorage, DataStorage<Doctor> doctorStorage, DataStorage<Patient> patientStorage, IdGenerator idGenerator, ActivityLog activityLog) {
        this.appointmentStorage = appointmentStorage;
        this.doctorStorage = doctorStorage;
        this.patientStorage = patientStorage;
        this.idGenerator = idGenerator;
        this.activityLog = activityLog;
    }

    public synchronized Appointment book(String patientId,String doctorId, LocalDate date,LocalTime time) 
        throws EntityNotFoundException, ValidationException, SlotUnavailableException, PersistenceException{

        if(date == null || time == null){
            throw new ValidationException("Date and time cannot be null");
        }
        if(patientStorage.findById(patientId) == null){
            throw new EntityNotFoundException("Patient not found");
        }
        Doctor doctor = doctorStorage.findById(doctorId);
        if(!doctor.isActive()){
            throw new ValidationException("Doctor is not active");
        }
        checkSlot(doctor, date, time, null);
        Appointment appointment = new Appointment(idGenerator.next("App"), patientId, doctorId, date, time);
        appointmentStorage.save(appointment);
        activityLog.log("Appointment " + appointment.getId() + " booked on " + date + " " + time);
        return appointment;
    }

    public synchronized void reschedule(String id, LocalDate date, LocalTime time)
            throws EntityNotFoundException, ValidationException, SlotUnavailableException, PersistenceException {
        if (date == null || time == null) {
            throw new ValidationException("Date and time are required");
        }
        Appointment appointment = getAppointment(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ValidationException("Only a BOOKED appointment can be rescheduled");
        }
        Doctor doctor = getDoctor(appointment.getDoctorId());
        checkSlot(doctor, date, time, id);

        LocalDate oldDate = appointment.getDate();
        LocalTime oldTime = appointment.getTime();
        appointment.setDate(date);
        appointment.setTime(time);
        try {
            appointmentStorage.save(appointment);
        } catch (PersistenceException e) {
            appointment.setDate(oldDate);
            appointment.setTime(oldTime);
            throw e;
        }
        activityLog.log("Appointment " + id + " moved to " + date + " " + time);
    }

    public synchronized void cancel(String id) 
            throws EntityNotFoundException, InvalidStatusTransitionException, PersistenceException{
        changeStatus(id, AppointmentStatus.CANCELLED);
        
    }

    public synchronized void changeStatus(String id, AppointmentStatus status)
            throws EntityNotFoundException, InvalidStatusTransitionException, PersistenceException{
        Appointment appointment = appointmentStorage.findById(id);
        if (appointment == null) {
            throw new EntityNotFoundException("Appointment not found: " + id);
        }
        AppointmentStatus currentStatus = appointment.getStatus();
        appointment.changeStatus(status);
        try {
            appointmentStorage.save(appointment);
        } catch (PersistenceException e) {
            appointment.changeStatus(currentStatus);
            throw e;
        }
        activityLog.log("Appointment " + id + ": " + currentStatus + " -> " + status);
    }

    public synchronized List<LocalTime> getAvailableSlots(String doctorId, LocalDate date)
            throws EntityNotFoundException {
        Doctor doctor = getDoctor(doctorId);
        List<LocalTime> slots = new ArrayList<>();
        if (!doctor.isActive()) {
            return slots;
        }
        LocalTime start = doctor.getWorkingSchedule().getStartTime();
        LocalTime end = doctor.getWorkingSchedule().getEndTime();
        int minutes = doctor.getAppointmentDuration();

        LocalTime time = start;
        while (!time.plusMinutes(minutes).isAfter(end) && time.plusMinutes(minutes).isAfter(time)) {
            if (doctor.getWorkingSchedule().isWorking(date.getDayOfWeek(), time) && !isTaken(doctorId, date, time, null)) {
                slots.add(time);
            }
            time = time.plusMinutes(minutes);
        }
        return slots;
    }

    public DataStorage<Appointment> getAppointmentStorage() {
        return appointmentStorage;
    }

    public DataStorage<Doctor> getDoctorStorage() {
        return doctorStorage;
    }

    public DataStorage<Patient> getPatientStorage() {
        return patientStorage;
    }

    public IdGenerator getIdGenerator() {
        return idGenerator;
    }

    public ActivityLog getActivityLog() {
        return activityLog;
    }

    public Appointment getAppointment(String appointmentId) throws EntityNotFoundException {
        Appointment appointment = appointmentStorage.findById(appointmentId);
        if (appointment == null) {
            throw new EntityNotFoundException("Appointment not found: " + appointmentId);
        }
        return appointment;
    }

    private Doctor getDoctor(String doctorId) throws EntityNotFoundException {
        Doctor doctor = doctorStorage.findById(doctorId);
        if (doctor == null) {
            throw new EntityNotFoundException("Doctor not found: " + doctorId);
        }
        return doctor;
    }

    private void checkSlot(Doctor doctor, LocalDate date, LocalTime time, String ignoreId)
            throws ValidationException, SlotUnavailableException {
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("You can't book in the past");
        }
        if (date.equals(LocalDate.now()) && time.isBefore(LocalTime.now())) {
            throw new ValidationException("You can't book in the past");
        }
        int minutes = doctor.getAppointmentDuration();
        LocalTime start = doctor.getWorkingSchedule().getStartTime();
        LocalTime end = doctor.getWorkingSchedule().getEndTime();

        if (!doctor.getWorkingSchedule().isWorking(date.getDayOfWeek(), time) || time.plusMinutes(minutes).isAfter(end)
                || time.plusMinutes(minutes).isBefore(time)) {
            throw new SlotUnavailableException("The doctor doesn't work at this time");
        }
        int minutesFromStart = time.toSecondOfDay() / 60 - start.toSecondOfDay() / 60;
        if (minutesFromStart % minutes != 0 || time.getSecond() != 0) {
            throw new SlotUnavailableException("This time is not a valid slot (slots are every " + minutes + " minutes)");
        }
        if (isTaken(doctor.getId(), date, time, ignoreId)) {
            throw new SlotUnavailableException("This slot is already booked");
        }
    }

    private boolean isTaken(String doctorId, LocalDate date, LocalTime time, String ignoreId) {
        for (Appointment a : appointmentStorage.findAll()) {
            if (a.getId().equals(ignoreId)) {
                continue;
            }
            if (a.holdsSlot() && a.getDoctorId().equals(doctorId)
                    && a.getDate().equals(date) && a.getTime().equals(time)) {
                return true;
            }
        }
        return false;
    }
}
