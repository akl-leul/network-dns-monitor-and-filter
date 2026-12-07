package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.BlockRule;
import java.util.List;

/** Port for persisting and querying {@link BlockRule} definitions. */
public interface BlockRuleRepository extends Repository<BlockRule, String> {
    List<BlockRule> findEnabled();
    boolean deleteByDomain(String domainPattern);
}
