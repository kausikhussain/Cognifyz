package com.cognifyz.lab.task02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternGeneratorTest {

    @Test
    void increasingTriangleSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                "1",
                "1 2",
                "1 2 3",
                "1 2 3 4",
                "1 2 3 4 5"
        );
        assertEquals(expected, PatternGenerator.increasingTriangle(5));
    }

    @Test
    void numberPyramidSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                "    1",
                "   2 2",
                "  3 3 3",
                " 4 4 4 4",
                "5 5 5 5 5"
        );
        assertEquals(expected, PatternGenerator.numberPyramid(5));
    }

    @Test
    void invertedPyramidSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                "1 2 3 4 5",
                " 1 2 3 4",
                "  1 2 3",
                "   1 2",
                "    1"
        );
        assertEquals(expected, PatternGenerator.invertedPyramid(5));
    }

    @Test
    void palindromicPyramidSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                "        1",
                "      1 2 1",
                "    1 2 3 2 1",
                "  1 2 3 4 3 2 1",
                "1 2 3 4 5 4 3 2 1"
        );
        assertEquals(expected, PatternGenerator.palindromicPyramid(5));
    }

    @Test
    void numberDiamondSizeFourMatchesExactOutput() {
        String expected = String.join("\n",
                "      1",
                "    1 2 1",
                "  1 2 3 2 1",
                "1 2 3 4 3 2 1",
                "  1 2 3 2 1",
                "    1 2 1",
                "      1"
        );
        assertEquals(expected, PatternGenerator.numberDiamond(4));
    }

    @Test
    void floydsTriangleSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                " 1",
                " 2  3",
                " 4  5  6",
                " 7  8  9 10",
                "11 12 13 14 15"
        );
        assertEquals(expected, PatternGenerator.floydsTriangle(5));
    }

    @Test
    void pascalsTriangleSizeFiveMatchesExactOutput() {
        String expected = String.join("\n",
                "    1",
                "   1 1",
                "  1 2 1",
                " 1 3 3 1",
                "1 4 6 4 1"
        );
        assertEquals(expected, PatternGenerator.pascalsTriangle(5));
    }

    @Test
    void everyPatternSupportsMinimumRowCountOne() {
        for (PatternType type : PatternType.values()) {
            assertEquals("1", PatternGenerator.generate(type, 1), type.name());
        }
    }

    @Test
    void everyPatternSupportsMaximumRowCountWithoutOverflowOrError() {
        for (PatternType type : PatternType.values()) {
            String output = PatternGenerator.generate(type, type.getMaxRows());
            String[] lines = output.split("\n");
            int expectedLines = (type == PatternType.NUMBER_DIAMOND)
                    ? (2 * type.getMaxRows() - 1)
                    : type.getMaxRows();
            assertEquals(expectedLines, lines.length, type.name());
            assertTrue(!output.contains("-"), type.name() + " should not overflow into negative numbers");
        }
    }

    @Test
    void pascalsTriangleMaxRowContainsExactCenterCoefficient() {
        String output = PatternGenerator.pascalsTriangle(PatternType.PASCALS_TRIANGLE.getMaxRows());
        assertTrue(output.contains("924")); // C(12, 6) = 924
    }

    @Test
    void outOfBoundsRowCountsThrowIllegalArgumentException() {
        for (PatternType type : PatternType.values()) {
            assertThrows(IllegalArgumentException.class,
                    () -> PatternGenerator.generate(type, type.getMinRows() - 1));
            assertThrows(IllegalArgumentException.class,
                    () -> PatternGenerator.generate(type, type.getMaxRows() + 1));
        }
    }
}
