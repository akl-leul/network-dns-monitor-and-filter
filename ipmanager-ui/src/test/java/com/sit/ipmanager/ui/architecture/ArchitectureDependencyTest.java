package com.sit.ipmanager.ui.architecture;

import com.sit.ipmanager.ui.MainApp;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureDependencyTest {

    @Test
    void mainAppClassIsPresentOnClasspath() {
        assertEquals("MainApp", MainApp.class.getSimpleName());
    }
}
