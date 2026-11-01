
package com.smartfood.presentation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void mainClassCanBeLoaded() {
        assertNotNull(Main.class);
    }

    @Test
    void mainHasExpectedEntryPoint() throws Exception {
        assertNotNull(
                Main.class.getDeclaredMethod("main", String[].class)
        );
    }
}
