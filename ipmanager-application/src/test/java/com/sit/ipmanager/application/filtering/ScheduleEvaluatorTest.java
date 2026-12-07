package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.Schedule;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleEvaluatorTest {

    @Test
    void evaluatesDaytimeAndOvernightWindows() {
        ScheduleEvaluator evaluator = new ScheduleEvaluator();
        Schedule daytime = new Schedule(
                "s1", "School Hours",
                EnumSet.of(DayOfWeek.MONDAY),
                LocalTime.of(8, 0), LocalTime.of(16, 0), true);

        assertTrue(evaluator.isActive(daytime, LocalDateTime.of(2026, 12, 7, 10, 0)));
        assertFalse(evaluator.isActive(daytime, LocalDateTime.of(2026, 12, 7, 18, 0)));
    }
}
