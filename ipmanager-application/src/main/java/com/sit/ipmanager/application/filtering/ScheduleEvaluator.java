package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.Schedule;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Evaluates whether a recurring {@link Schedule} is currently active at a given date-time,
 * supporting both same-day and overnight time windows.
 */
public class ScheduleEvaluator {

    public boolean isActive(Schedule schedule, LocalDateTime dateTime) {
        Objects.requireNonNull(schedule, "schedule must not be null");
        Objects.requireNonNull(dateTime, "dateTime must not be null");

        if (!schedule.isEnabled()) {
            return false;
        }

        DayOfWeek day = dateTime.getDayOfWeek();
        LocalTime time = dateTime.toLocalTime();
        LocalTime start = schedule.getStartTime();
        LocalTime end = schedule.getEndTime();

        if (start.equals(end)) {
            return schedule.getActiveDays().contains(day);
        }

        if (!schedule.isOvernight()) {
            return schedule.getActiveDays().contains(day)
                    && !time.isBefore(start)
                    && time.isBefore(end);
        }

        // Overnight schedule (e.g., 22:00 -> 06:00):
        // Active after start on an active day, or before end on the following day.
        boolean afterStartToday = schedule.getActiveDays().contains(day) && !time.isBefore(start);
        boolean beforeEndFromYesterday = schedule.getActiveDays().contains(day.minus(1)) && time.isBefore(end);
        return afterStartToday || beforeEndFromYesterday;
    }
}
