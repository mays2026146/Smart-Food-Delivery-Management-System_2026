
package com.smartfood;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SmartFoodDeliveryAppTest {

    @Test
    void mainMethodExists() throws Exception {
        assertNotNull(
                SmartFoodDeliveryApp.class.getMethod(
                        "main", String[].class
                )
        );
    }
}
