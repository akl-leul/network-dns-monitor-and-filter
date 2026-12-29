package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.Schedule;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Checks whether a recurring schedule is active at a specific date and time.
 *
 * <p>The evaluator considers the schedule's enabled status, selected days
 * of the week, and configured start and end times. It supports both
 * schedules that begin and end on the same day and overnight schedules
 * that continue into the following day.</p>
 *
 * <p>For overnight schedules, the evaluator checks both the current day
 * and the previous day because a schedule that started yesterday may
 * still be active after midnight.</p>
 */
public class ScheduleEvaluator {

    /**
     * Determines whether the given schedule is active at the specified
     * date and time.
     *
     * <p>If the schedule is disabled, it is always considered inactive.
     * Otherwise, the method checks its configured days and time window.</p>
     *
     * <p>For a schedule with identical start and end times, the schedule
     * is considered active throughout each selected day. For a normal
     * same-day schedule, the current day must be selected and the current
     * time must be at or after the start time but before the end time.</p>
     *
     * <p>For an overnight schedule, the schedule is active either after
     * its start time on a selected day or before its end time on the
     * following day, provided the previous day was selected.</p>
     *
     * @param schedule recurring schedule whose active status should be checked
     * @param dateTime date and time at which the schedule should be evaluated
     * @return true if the schedule is active at the given date and time;
     *         false if it is disabled or outside its active period
     * @throws NullPointerException if the schedule or dateTime is null
     */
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
