
package com.sit.ipmanager.core.model;

import java.util.Objects;

/**
 * Represents a managed pool of IPv4 addresses within a specific {@link Subnet}.
 *
 * <p>The pool defines a continuous address range, starting at {@code rangeStart}
 * and ending at {@code rangeEnd}. Both boundary addresses are included in the
 * pool.
 *
 * <p>When a pool is created, its address range is validated to make sure the
 * starting address does not come after the ending address and that both
 * boundary addresses belong to the specified subnet.
 *
 * <p>This class implements {@link NetworkEntity}, allowing the pool to be
 * identified by its unique ID.
 */
public class IpPool implements NetworkEntity {

    private final String id;
    private final String name;
    private final Subnet subnet;
    private final IPAddress rangeStart;
    private final IPAddress rangeEnd;
    private final String description;

    /**
     * Creates a new IP address pool with the specified identity, name, subnet,
     * address range, and description.
     *
     * <p>The ID, name, subnet, and both range boundaries are required and
     * cannot be {@code null}. The name and description are trimmed before
     * being stored. If the description is {@code null}, an empty string is
     * stored instead.
     *
     * <p>The constructor checks that the starting address is not greater than
     * the ending address. It also verifies that both boundary addresses are
     * inside the parent subnet. If either check fails, the pool is not created.
     *
     * @param id unique identifier used to identify this pool; must not be {@code null}
     * @param name human-readable name of the pool; must not be {@code null}, and leading and trailing whitespace is removed
     * @param subnet subnet that contains the pool's address range; must not be {@code null}
     * @param rangeStart first IPv4 address in the pool's inclusive range; must not be {@code null}
     * @param rangeEnd last IPv4 address in the pool's inclusive range; must not be {@code null}
     * @param description optional explanation of the pool; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @throws NullPointerException if {@code id}, {@code name}, {@code subnet}, {@code rangeStart}, or {@code rangeEnd} is {@code null}
     * @throws IllegalArgumentException if {@code rangeStart} is greater than {@code rangeEnd}, or if either boundary address is outside the subnet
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
     * Returns the unique identifier assigned to this IP pool.
     *
     * <p>This ID can be used to distinguish the pool from other network
     * entities.
     *
     * @return the unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this pool.
     *
     * <p>The name is trimmed when the pool is created, so it does not contain
     * leading or trailing whitespace.
     *
     * @return the trimmed pool name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the subnet that contains this pool's address range.
     *
     * @return the parent {@link Subnet}
     */
    public Subnet getSubnet() {
        return subnet;
    }

    /**
     * Returns the first IPv4 address included in this pool.
     *
     * @return the inclusive starting {@link IPAddress}
     */
    public IPAddress getRangeStart() {
        return rangeStart;
    }

    /**
     * Returns the last IPv4 address included in this pool.
     *
     * @return the inclusive ending {@link IPAddress}
     */
    public IPAddress getRangeEnd() {
        return rangeEnd;
    }

    /**
     * Returns the description provided when this pool was created.
     *
     * <p>The description is trimmed before storage. If no description was
     * provided, this method returns an empty string.
     *
     * @return the trimmed pool description, or an empty string if none was provided
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks whether an IPv4 address belongs to this pool.
     *
     * <p>The check includes both boundary addresses. An address equal to
     * {@code rangeStart} or {@code rangeEnd} is considered part of the pool.
     * A {@code null} address is not considered valid and returns {@code false}.
     *
     * @param ip the IPv4 address to check; may be {@code null}
     * @return {@code true} if {@code ip} is not {@code null} and falls between
     *         {@code rangeStart} and {@code rangeEnd}, inclusive; {@code false} otherwise
     */
    public boolean contains(IPAddress ip) {
        if (ip == null) {
            return false;
        }
        long val = ip.toLong();
        return val >= rangeStart.toLong() && val <= rangeEnd.toLong();
    }
}
