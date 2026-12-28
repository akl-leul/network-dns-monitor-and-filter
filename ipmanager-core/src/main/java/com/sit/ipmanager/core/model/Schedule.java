
package com.sit.ipmanager.core.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a weekly schedule that defines the days and times when a DNS
 * filtering rule or {@link DomainPolicy} should be active.
 *
 * <p>A schedule stores its name, selected days of the week, daily start and
 * end times, and an enabled status. The active days are stored as an
 * {@link EnumSet} and copied when the schedule is created or retrieved,
 * preventing changes to an external set from directly modifying the
 * schedule's stored days.
 *
 * <p>The schedule also supports overnight time windows. This happens when
 * the end time is earlier than the start time, meaning the time window
 * continues into the following day.
 */
public class Schedule {

    private final String id;
    private final String name;
    private final Set<DayOfWeek> activeDays;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private boolean enabled;

    /**
     * Creates a schedule using the supplied identifier, name, active days,
     * time window, and enabled status.
     *
     * <p>The identifier, name, start time, and end time are required and
     * cannot be {@code null}. The schedule name is trimmed to remove leading
     * and trailing whitespace. The active day set must not be {@code null}
     * or empty, and a copy of that set is stored internally.
     *
     * @param id unique identifier for this schedule; must not be {@code null}
     * @param name human-readable name of the schedule; must not be {@code null} and is trimmed
     * @param activeDays non-empty set of days when the schedule applies
     * @param startTime time when the scheduled window begins; must not be {@code null}
     * @param endTime time when the scheduled window ends; must not be {@code null}
     * @param enabled {@code true} to create the schedule as enabled, or {@code false} to create it as disabled
     * @throws NullPointerException if {@code id}, {@code name}, {@code startTime}, or {@code endTime} is {@code null}
     * @throws IllegalArgumentException if {@code activeDays} is {@code null} or empty
     */
    public Schedule(
            String id,
            String name,
            Set<DayOfWeek> activeDays,
            LocalTime startTime,
            LocalTime endTime,
            boolean enabled) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        if (activeDays == null || activeDays.isEmpty()) {
            throw new IllegalArgumentException("activeDays must not be empty");
        }
        this.activeDays = EnumSet.copyOf(activeDays);
        this.startTime = Objects.requireNonNull(startTime, "startTime must not be null");
        this.endTime = Objects.requireNonNull(endTime, "endTime must not be null");
        this.enabled = enabled;
    }

    /**
     * Returns the unique identifier assigned to this schedule.
     *
     * @return the schedule ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the schedule's name after leading and trailing whitespace
     * has been removed.
     *
     * @return the schedule name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a separate copy of the days selected for this schedule.
     *
     * <p>Changes made to the returned set do not affect the days stored
     * inside this schedule.
     *
     * @return a mutable copy of the active {@link DayOfWeek} set
     */
    public Set<DayOfWeek> getActiveDays() {
        return EnumSet.copyOf(activeDays);
    }

    /**
     * Returns the time at which the scheduled window begins each day.
     *
     * @return the start {@link LocalTime}
     */
    public LocalTime getStartTime() {
        return startTime;
    }

    /**
     * Returns the time at which the scheduled window ends.
     *
     * @return the end {@link LocalTime}
     */
    public LocalTime getEndTime() {
        return endTime;
    }

    /**
     * Checks whether this schedule is enabled.
     *
     * <p>An enabled schedule is marked as active, while a disabled schedule
     * is marked as inactive.
     *
     * @return {@code true} if the schedule is enabled, or {@code false} if it is disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Changes the enabled status of this schedule.
     *
     * @param enabled {@code true} to enable the schedule, or {@code false} to disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Checks whether the scheduled time window continues past midnight.
     *
     * <p>A window is considered overnight when its end time is earlier than
     * its start time. For example, a schedule starting at 22:00 and ending
     * at 06:00 is an overnight schedule.
     *
     * @return {@code true} if the end time is earlier than the start time,
     *         or {@code false} otherwise
     */
    public boolean isOvernight() {
        return endTime.isBefore(startTime);
    }
}
