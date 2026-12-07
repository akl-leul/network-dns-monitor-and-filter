package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DomainPolicy;
import java.util.List;

/** Port for persisting and querying scoped {@link DomainPolicy} rules. */
public interface DomainPolicyRepository extends Repository<DomainPolicy, String> {
    List<DomainPolicy> findEnabled();
}
