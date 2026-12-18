package model;

import enums.QueuePriority;
import enums.QueueStatus;

/**
 *
 * @author Mostafa
 */
public class QueueEntry {
    private String token;
    private QueueStatus status;
    private QueuePriority priority;

    public QueueEntry(String token) {
        this.token = token;
        this.status = QueueStatus.WAITING;
        this.priority = QueuePriority.NORMAL;
    }

    public void changeStatus(QueueStatus newStatus) {
        this.status = newStatus;
    }

    public void changePriority(QueuePriority newPriority) {
        this.priority = newPriority;
    }

    public String getToken() {
        return token;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public QueuePriority getPriority() {
        return priority;
    }
}
