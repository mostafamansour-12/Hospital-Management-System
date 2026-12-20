package services;

import java.util.List;
import model.QueueEntry;
import util.IdGenerator;
import storage.DataStorage;
import exceptions.EntityNotFoundException;
import exceptions.InvalidStatusTransitionException;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import model.Appointment;
import enums.AppointmentStatus;
import enums.QueuePriority;
import enums.QueueStatus;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
/**
 *
 * @author Mostafa
 */
public class Queueservice {

    private final DataStorage<QueueEntry> queueStorage;
    private final IdGenerator idGenerator;
    private final AppointmentService appointmentService;
    private final List<QueueListener> listeners;

    public Queueservice(DataStorage<QueueEntry> queueStorage, IdGenerator idGenerator,
                        AppointmentService appointmentService) {
        this.queueStorage = queueStorage;
        this.idGenerator = idGenerator;
        this.appointmentService = appointmentService;
        this.listeners = new ArrayList<>();
    }

    public void addListener(QueueListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (QueueListener listener : listeners) {
            listener.onQueueChanged();
        }
    }

    // The patient arrived. Gives him a token (A-001, A-002, ...) and puts him in the queue.
    // synchronized: many patients can arrive together, every one still gets his own token.
    public synchronized QueueEntry checkIn(String appointmentId, QueuePriority priority)
            throws EntityNotFoundException, ValidationException, InvalidStatusTransitionException,
                   PersistenceException {
        if (priority == null) {
            throw new ValidationException("Priority is required");
        }
        Appointment appointment = appointmentService.getAppointment(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new InvalidStatusTransitionException(
                    "Only a BOOKED appointment can check in (this one is " + appointment.getStatus() + ")");
        }
        if (!appointment.getDate().equals(LocalDate.now())) {
            throw new ValidationException("You can only check in on the day of the appointment");
        }

        QueueEntry entry = new QueueEntry(idGenerator.next("A", 3), appointment.getPatientId(),
                appointment.getDoctorId(), appointmentId, priority);
        queueStorage.save(entry);
        try {
            appointmentService.changeStatus(appointmentId, AppointmentStatus.CHECKED_IN);
        } catch (PersistenceException e) {
            queueStorage.delete(entry.getToken());   // the appointment didn't change, so remove the entry
            throw e;
        }
        notifyListeners();
        return entry;
    }

    // Calls the next patient of this doctor: URGENT first, then HIGH, then NORMAL.
    // Same priority: the one who came first. Returns null if nobody is waiting.
    public synchronized QueueEntry callNext(String doctorId) throws PersistenceException {
        List<QueueEntry> waiting = getWaiting(doctorId);
        if (waiting.isEmpty()) {
            return null;
        }
        QueueEntry entry = waiting.get(0);
        entry.setStatus(QueueStatus.CALLED);
        entry.setCalledTime(LocalDateTime.now());
        try {
            queueStorage.save(entry);
        } catch (PersistenceException e) {
            entry.setStatus(QueueStatus.WAITING);   // saving failed, so undo the change
            entry.setCalledTime(null);
            throw e;
        }
        notifyListeners();
        return entry;
    }

    // The patient was called but didn't come.
    // He leaves the queue (NO_RESPONSE) and his appointment becomes NO_SHOW.
    public synchronized void markNoResponse(String token)
            throws EntityNotFoundException, ValidationException, InvalidStatusTransitionException,
                   PersistenceException {
        QueueEntry entry = getEntry(token);
        if (entry.getStatus() != QueueStatus.CALLED) {
            throw new ValidationException("Only a called patient can be marked as no response");
        }
        changeEntryStatus(entry, QueueStatus.NO_RESPONSE);
        try {
            appointmentService.changeStatus(entry.getAppointmentId(), AppointmentStatus.NO_SHOW);
        } catch (InvalidStatusTransitionException | PersistenceException e) {
            changeEntryStatus(entry, QueueStatus.CALLED);   // undo
            throw e;
        }
    }

    // CALLED -> IN_CONSULTATION (the doctor started). ConsultationService calls this.
    public synchronized void startConsultation(String token)
            throws EntityNotFoundException, ValidationException, PersistenceException {
        QueueEntry entry = getEntry(token);
        if (entry.getStatus() != QueueStatus.CALLED) {
            throw new ValidationException("Only a called patient can start the consultation");
        }
        changeEntryStatus(entry, QueueStatus.IN_CONSULTATION);
    }

    // IN_CONSULTATION -> DONE (the doctor finished). ConsultationService calls this.
    public synchronized void finish(String token)
            throws EntityNotFoundException, ValidationException, PersistenceException {
        QueueEntry entry = getEntry(token);
        if (entry.getStatus() != QueueStatus.IN_CONSULTATION) {
            throw new ValidationException("This patient is not in a consultation");
        }
        changeEntryStatus(entry, QueueStatus.COMPLETED);
    }

    // The waiting patients of one doctor, in the order they will be called.
    public synchronized List<QueueEntry> getWaiting(String doctorId) {
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry entry : queueStorage.findAll()) {
            if (entry.getDoctorId().equals(doctorId) && entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }
        waiting.sort((a, b) -> {
            if (a.getPriority() != b.getPriority()) {
                return b.getPriority().ordinal() - a.getPriority().ordinal();   // URGENT first
            }
            return a.getArrivalTime().compareTo(b.getArrivalTime());           // then who came first
        });
        return waiting;
    }

    // Average minutes between arriving and being called (only for patients already called).
    public synchronized double getAverageWaitMinutes() {
        long totalSeconds = 0;
        int count = 0;
        for (QueueEntry entry : queueStorage.findAll()) {
            if (entry.getCalledTime() != null) {
                totalSeconds += Duration.between(entry.getArrivalTime(), entry.getCalledTime()).getSeconds();
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return totalSeconds / 60.0 / count;
    }

    public QueueEntry getEntry(String token) throws EntityNotFoundException {
        QueueEntry entry = queueStorage.findById(token);
        if (entry == null) {
            throw new EntityNotFoundException("Queue entry not found: " + token);
        }
        return entry;
    }

    // Change the status, save, and undo if saving fails.
    private void changeEntryStatus(QueueEntry entry, QueueStatus newStatus) throws PersistenceException {
        QueueStatus oldStatus = entry.getStatus();
        entry.setStatus(newStatus);
        try {
            queueStorage.save(entry);
        } catch (PersistenceException e) {
            entry.setStatus(oldStatus);
            throw e;
        }
        notifyListeners();
    }
}
