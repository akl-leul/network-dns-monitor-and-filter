package com.sit.ipmanager.core.model;

/** State of an IP address within a managed pool. */
public enum AllocationState {
    AVAILABLE,
    ALLOCATED,
    RESERVED,
    STATIC
}
