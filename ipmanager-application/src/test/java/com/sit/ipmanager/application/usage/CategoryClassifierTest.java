package com.sit.ipmanager.application.usage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sit.ipmanager.core.model.UsageCategory;
import org.junit.jupiter.api.Test;

class CategoryClassifierTest {

    @Test
    void classifiesDefaultDomainsAndSubdomains() {
        CategoryClassifier classifier = new CategoryClassifier();

        assertEquals(UsageCategory.PRODUCTIVITY, classifier.classify("api.github.com"));
        assertEquals(UsageCategory.STREAMING, classifier.classify("m.youtube.com"));
        assertEquals(UsageCategory.EDUCATION, classifier.classify("mit.edu"));
        assertEquals(UsageCategory.MALWARE, classifier.classify("bad.malware-domain.com"));
    }

    @Test
    void customRegistrationAndUnknownFallbackWork() {
        CategoryClassifier classifier = new CategoryClassifier();
        classifier.register("portal.school.local", UsageCategory.EDUCATION);

        assertEquals(UsageCategory.EDUCATION, classifier.classify("portal.school.local"));
        assertEquals(UsageCategory.OTHER, classifier.classify("unclassified.example.org"));
        assertEquals(UsageCategory.OTHER, classifier.classify("   "));
        assertEquals(UsageCategory.OTHER, classifier.classify(null));
    }
}
