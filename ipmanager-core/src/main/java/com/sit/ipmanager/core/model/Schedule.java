package com.sit.ipmanager.core.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Defines a recurring weekly time window during which a DNS filtering rule or
 * {@link DomainPolicy} is active.
 *
 * <p>Stores a defensive {@link EnumSet} of active {@link DayOfWeek} values,
 * start and end times, an enabled flag, and supports overnight windows where
 * {@code endTime} precedes {@code startTime}.
 */
public class Schedule {

    private final String id;
    private final String name;
    private final Set<DayOfWeek> activeDays;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private boolean enabled;

    /**
     * Creates a recurring schedule after validating required fields and copying
     * the active day set.
     *
     * @param id unique identifier for this schedule; must not be {@code null}
     * @param name human-readable schedule name; trimmed and must not be {@code null}
     * @param activeDays non-empty set of days when the schedule applies
     * @param startTime daily start time (inclusive); must not be {@code null}
     * @param endTime daily end time; must not be {@code null}
     * @param enabled {@code true} if the schedule starts active, {@code false} if disabled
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
     * Returns the unique identifier for this schedule.
     *
     * @return the schedule ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the trimmed display name of this schedule.
     *
     * @return the schedule name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a defensive copy of the days on which this schedule is active.
     *
     * @return mutable copy of the active {@link DayOfWeek} set
     */
    public Set<DayOfWeek> getActiveDays() {
        return EnumSet.copyOf(activeDays);
    }

    /**
     * Returns the daily start time for this schedule.
     *
     * @return the start {@link LocalTime}
     */
    public LocalTime getStartTime() {
        return startTime;
    }

    /**
     * Returns the daily end time for this schedule.
     *
     * @return the end {@link LocalTime}
     */
    public LocalTime getEndTime() {
        return endTime;
    }

    /**
     * Indicates whether this schedule is currently enabled.
     *
     * @return {@code true} if active, {@code false} if disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables this schedule.
     *
     * @param enabled {@code true} to activate the schedule, {@code false} to disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Checks whether this time window crosses midnight (that is, {@code endTime}
     * is earlier than {@code startTime}).
     *
     * @return {@code true} if the window spans overnight, {@code false} otherwise
     */
    public boolean isOvernight() {
        return endTime.isBefore(startTime);
    }
}
