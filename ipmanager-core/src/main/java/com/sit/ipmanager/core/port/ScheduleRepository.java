package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.Schedule;

/** Port for persisting and retrieving {@link Schedule} definitions. */
public interface ScheduleRepository extends Repository<Schedule, String> {
}
