package com.cognifyz.lab.task02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PatternMultiDimensionTest {

    @Test
    void generatesDistinctDynamicOutputsAcrossMultipleDimensions() {
        for (PatternType type : PatternType.values()) {
            String size2 = PatternGenerator.generate(type, 2);
            String size3 = PatternGenerator.generate(type, 3);
            assertFalse(size2.equals(size3), type.name() + " output must scale dynamically with size");
            int expectedLines3 = (type == PatternType.NUMBER_DIAMOND) ? 5 : 3;
            assertEquals(expectedLines3, size3.split("\n").length, type.name());
            for (String line : size3.split("\n")) {
                assertFalse(line.endsWith(" "), type.name() + " line must not contain trailing spaces");
            }
        }
    }
}
