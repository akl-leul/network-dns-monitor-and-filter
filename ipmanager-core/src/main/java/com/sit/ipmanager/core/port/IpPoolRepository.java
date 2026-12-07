package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.IpPool;

/** Port for persisting and retrieving {@link IpPool} definitions. */
public interface IpPoolRepository extends Repository<IpPool, String> {
}
