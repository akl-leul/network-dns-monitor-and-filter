package com.sit.ipmanager.core.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Defines a recurring weekly time window during which a filtering rule or policy is active.
 */
public class Schedule {

    private final String id;
    private final String name;
    private final Set<DayOfWeek> activeDays;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private boolean enabled;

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

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<DayOfWeek> getActiveDays() {
        return EnumSet.copyOf(activeDays);
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isOvernight() {
        return endTime.isBefore(startTime);
    }
}
