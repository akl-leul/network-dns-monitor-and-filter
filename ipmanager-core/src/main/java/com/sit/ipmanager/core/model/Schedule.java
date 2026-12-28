package com.sit.ipmanager.core.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Defines a weekly schedule specifying which days and times a DNS filtering
 * rule or {@link DomainPolicy} should be active.
 *
 * <p>Each schedule keeps track of its unique ID, a readable name, the active
 * days of the week, daily start and end times, and whether it is currently
 * enabled. Active days are stored internally as an {@link EnumSet} and copied
 * whenever the schedule is created or read, so modifying an outside set cannot
 * accidentally change the schedule.
 *
 * <p>Overnight time windows are supported as well: when the end time is earlier
 * than the start time, the schedule runs past midnight into the next day.
 */
public class Schedule {

    private final String id;
    private final String name;
    private final Set<DayOfWeek> activeDays;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private boolean enabled;

    /**
     * Creates a new weekly schedule with the given ID, name, active days, time
     * window, and enabled state.
     *
     * <p>The ID, name, start time, and end time are required and cannot be
     * {@code null}. Extra spaces at the start or end of the name are trimmed
     * off before saving. The {@code activeDays} set must contain at least one
     * day, and a defensive copy is stored internally.
     *
     * @param id         the unique identifier for this schedule; cannot be
     *                   {@code null}
     * @param name       a readable display name for this schedule; trimmed
     *                   before saving and cannot be {@code null}
     * @param activeDays a non-empty set of days when this schedule applies
     * @param startTime  the time of day when the active window begins; cannot
     *                   be {@code null}
     * @param endTime    the time of day when the active window ends; cannot be
     *                   {@code null}
     * @param enabled    {@code true} to start the schedule enabled, or
     *                   {@code false} to start it disabled
     * @throws NullPointerException     if {@code id}, {@code name},
     *                                  {@code startTime}, or {@code endTime} is
     *                                  {@code null}
     * @throws IllegalArgumentException if {@code activeDays} is {@code null} or
     *                                  empty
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
     * Gets the unique identifier assigned to this schedule.
     *
     * @return the schedule's unique ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the readable name of this schedule, with any leading or trailing
     * spaces already removed.
     *
     * @return the trimmed schedule name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a fresh copy of the days when this schedule is active.
     *
     * <p>Changing the returned set will not affect the days saved inside this
     * schedule.
     *
     * @return a mutable copy of the active {@link DayOfWeek} set
     */
    public Set<DayOfWeek> getActiveDays() {
        return EnumSet.copyOf(activeDays);
    }

    /**
     * Gets the time of day when the scheduled window begins.
     *
     * @return the starting {@link LocalTime}
     */
    public LocalTime getStartTime() {
        return startTime;
    }

    /**
     * Gets the time of day when the scheduled window ends.
     *
     * @return the ending {@link LocalTime}
     */
    public LocalTime getEndTime() {
        return endTime;
    }

    /**
     * Checks whether this schedule is currently turned on.
     *
     * @return {@code true} if the schedule is enabled, or {@code false} if it
     *         is disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Turns this schedule on or off without deleting it.
     *
     * @param enabled {@code true} to enable the schedule, or {@code false} to
     *                disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Checks whether this schedule's time window crosses midnight into the next
     * day.
     *
     * <p>A schedule is treated as overnight when its end time is earlier than
     * its start time—for example, starting at 22:00 and ending at 06:00.
     *
     * @return {@code true} if the end time is earlier than the start time, or
     *         {@code false} otherwise
     */
    public boolean isOvernight() {
        return endTime.isBefore(startTime);
    }
}
