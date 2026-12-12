package model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/**
 *
 * @author Mostafa
 */
public class WorkingSchedule {
    private Set<DayOfWeek> dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    public WorkingSchedule(Set<DayOfWeek> dayOfWeek, LocalTime startTime, LocalTime endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Boolean isWorking(DayOfWeek day, LocalTime time) {
        return dayOfWeek.contains(day) && !time.isBefore(startTime) && !time.isAfter(endTime);
    }

    public Set<DayOfWeek> getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}   
