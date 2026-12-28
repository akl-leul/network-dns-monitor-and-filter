package com.sit.ipmanager.core.model;

import java.util.Objects;

/**
 * Represents a managed IP address pool bound to a {@link Subnet} range.
 *
 * <p>Implements {@link NetworkEntity} and enforces at construction time that
 * {@code rangeStart} does not exceed {@code rangeEnd} and that both bounds fall
 * inside the owning subnet.
 */
public class IpPool implements NetworkEntity {

    private final String id;
    private final String name;
    private final Subnet subnet;
    private final IPAddress rangeStart;
    private final IPAddress rangeEnd;
    private final String description;

    /**
     * Creates a managed IP pool and validates its address bounds against the
     * parent subnet.
     *
     * @param id unique identifier for this pool; must not be {@code null}
     * @param name human-readable pool name; trimmed and must not be {@code null}
     * @param subnet parent subnet containing this pool; must not be {@code null}
     * @param rangeStart inclusive starting IPv4 address of the pool; must not be {@code null}
     * @param rangeEnd inclusive ending IPv4 address of the pool; must not be {@code null}
     * @param description optional summary of the pool; trimmed and defaults to an empty string if {@code null}
     * @throws NullPointerException if {@code id}, {@code name}, {@code subnet}, {@code rangeStart}, or {@code rangeEnd} is {@code null}
     * @throws IllegalArgumentException if {@code rangeStart} is greater than {@code rangeEnd}, or if either bound lies outside {@code subnet}
     */
    public IpPool(
            String id,
            String name,
            Subnet subnet,
            IPAddress rangeStart,
            IPAddress rangeEnd,
            String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        this.subnet = Objects.requireNonNull(subnet, "subnet must not be null");
        this.rangeStart = Objects.requireNonNull(rangeStart, "rangeStart must not be null");
        this.rangeEnd = Objects.requireNonNull(rangeEnd, "rangeEnd must not be null");
        if (rangeStart.toLong() > rangeEnd.toLong()) {
            throw new IllegalArgumentException("rangeStart must be <= rangeEnd");
        }
        if (!subnet.contains(rangeStart) || !subnet.contains(rangeEnd)) {
            throw new IllegalArgumentException("Pool range must lie within subnet " + subnet.getCidr());
        }
        this.description = description != null ? description.trim() : "";
    }

    /**
     * Returns the unique identifier for this IP pool.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the trimmed display name of this pool.
     *
     * @return the pool name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the subnet that owns this address pool.
     *
     * @return the parent {@link Subnet}
     */
    public Subnet getSubnet() {
        return subnet;
    }

    /**
     * Returns the inclusive starting IPv4 address of the pool.
     *
     * @return the start {@link IPAddress}
     */
    public IPAddress getRangeStart() {
        return rangeStart;
    }

    /**
     * Returns the inclusive ending IPv4 address of the pool.
     *
     * @return the end {@link IPAddress}
     */
    public IPAddress getRangeEnd() {
        return rangeEnd;
    }

    /**
     * Returns the trimmed description of this pool.
     *
     * @return the pool description, or an empty string if none was provided
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks whether the given IPv4 address lies within this pool's inclusive
     * range.
     *
     * @param ip address to test; safe to pass {@code null}
     * @return {@code true} if {@code ip} is non-null and between {@code rangeStart} and {@code rangeEnd} inclusive
     */
    public boolean contains(IPAddress ip) {
        if (ip == null) {
            return false;
        }
        long val = ip.toLong();
        return val >= rangeStart.toLong() && val <= rangeEnd.toLong();
    }
}
