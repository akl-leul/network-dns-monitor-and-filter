package com.sit.ipmanager.core.model;

/** Decision outcome for an evaluated DNS query. */
public enum QueryDecision {
    ALLOWED,
    BLOCKED,
    CACHED,
    RATE_LIMITED
}
