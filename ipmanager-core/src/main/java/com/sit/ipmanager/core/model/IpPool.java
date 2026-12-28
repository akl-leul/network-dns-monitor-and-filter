package com.sit.ipmanager.core.model;

import java.util.Objects;

/**
 * Represents a managed group (pool) of IPv4 addresses inside a specific
 * {@link Subnet}.
 *
 * <p>The pool covers a continuous block of addresses starting at
 * {@code rangeStart} and ending at {@code rangeEnd}. Both the starting and
 * ending addresses are included as part of the pool.
 *
 * <p>When a pool is created, the constructor checks that the starting address
 * does not come after the ending address and that both addresses fit inside
 * the parent subnet.
 *
 * <p>Because this class implements {@link NetworkEntity}, each pool has a
 * unique ID so the system can track and identify it like any other network
 * entity.
 */
public class IpPool implements NetworkEntity {

    private final String id;
    private final String name;
    private final Subnet subnet;
    private final IPAddress rangeStart;
    private final IPAddress rangeEnd;
    private final String description;

    /**
     * Creates a new IP address pool with the given ID, name, parent subnet,
     * address range, and description.
     *
     * <p>The ID, name, subnet, starting address, and ending address are all
     * required and cannot be {@code null}. Extra spaces at the start or end of
     * the name and description are removed before saving. If no description is
     * given ({@code null}), an empty string is stored instead.
     *
     * <p>Before finishing, this constructor makes sure the starting address is
     * less than or equal to the ending address and that both addresses belong
     * to the given subnet. If either rule is broken, an exception is thrown and
     * the pool is not created.
     *
     * @param id          the unique identifier for this pool; cannot be
     *                    {@code null}
     * @param name        a readable name for this pool; trimmed before saving
     *                    and cannot be {@code null}
     * @param subnet      the parent subnet that holds this pool's address
     *                    range; cannot be {@code null}
     * @param rangeStart  the first IPv4 address in the pool (included); cannot
     *                    be {@code null}
     * @param rangeEnd    the last IPv4 address in the pool (included); cannot
     *                    be {@code null}
     * @param description an optional note describing what this pool is for;
     *                    trimmed before saving and defaults to an empty string
     *                    if {@code null}
     * @throws NullPointerException     if {@code id}, {@code name},
     *                                  {@code subnet}, {@code rangeStart}, or
     *                                  {@code rangeEnd} is {@code null}
     * @throws IllegalArgumentException if {@code rangeStart} comes after
     *                                  {@code rangeEnd}, or if either address
     *                                  falls outside the given subnet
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
     * Gets the unique identifier assigned to this IP pool so it can be told
     * apart from other network entities.
     *
     * @return the pool's unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Gets the readable name of this pool, with any leading or trailing spaces
     * already removed.
     *
     * @return the trimmed pool name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the parent subnet that contains this pool's address range.
     *
     * @return the parent {@link Subnet}
     */
    public Subnet getSubnet() {
        return subnet;
    }

    /**
     * Gets the first IPv4 address included in this pool's range.
     *
     * @return the inclusive starting {@link IPAddress}
     */
    public IPAddress getRangeStart() {
        return rangeStart;
    }

    /**
     * Gets the last IPv4 address included in this pool's range.
     *
     * @return the inclusive ending {@link IPAddress}
     */
    public IPAddress getRangeEnd() {
        return rangeEnd;
    }

    /**
     * Gets the description saved for this pool, with any leading or trailing
     * spaces already removed.
     *
     * <p>If no description was given when the pool was created, this returns an
     * empty string rather than {@code null}.
     *
     * @return the trimmed description, or an empty string if none was provided
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks whether the given IPv4 address falls inside this pool's range.
     *
     * <p>Both boundary addresses count as part of the pool, so an address equal
     * to {@code rangeStart} or {@code rangeEnd} returns {@code true}. Passing
     * {@code null} is safe and returns {@code false}.
     *
     * @param ip the IPv4 address to check; may be {@code null}
     * @return {@code true} if {@code ip} is not {@code null} and falls between
     *         {@code rangeStart} and {@code rangeEnd} (inclusive), or
     *         {@code false} otherwise
     */
    public boolean contains(IPAddress ip) {
        if (ip == null) {
            return false;
        }
        long val = ip.toLong();
        return val >= rangeStart.toLong() && val <= rangeEnd.toLong();
    }
}
