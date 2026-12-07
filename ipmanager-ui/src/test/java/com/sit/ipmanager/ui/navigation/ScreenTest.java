package com.sit.ipmanager.ui.navigation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScreenTest {

    @Test
    void allScreensHaveFxmlResources() {
        for (Screen screen : Screen.values()) {
            assertNotNull(Screen.class.getResource(screen.getFxmlPath()),
                    "Missing FXML resource for " + screen);
        }
    }
}
