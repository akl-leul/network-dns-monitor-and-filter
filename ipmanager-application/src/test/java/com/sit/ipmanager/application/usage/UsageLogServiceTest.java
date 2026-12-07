package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class UsageLogServiceTest {

    @Test
    void summarizesBlockedAndAllowedQueries() {
        QueryLogService logService = new QueryLogService(100);
        IPAddress client = IPAddress.parse("192.168.1.15");
        logService.log(new DnsQuery("youtube.com", client, Instant.now(), true, "rule-1"));
        logService.log(new DnsQuery("wikipedia.org", client, Instant.now(), false, null));

        UsageLogService usageService = new UsageLogService(logService, new CategoryClassifier());
        UsageSummary summary = usageService.summarizeRecent(50, 5);

        assertEquals(2, summary.totalQueries());
        assertEquals(1, summary.blockedQueries());
        assertEquals(1, summary.allowedQueries());
    }
}
