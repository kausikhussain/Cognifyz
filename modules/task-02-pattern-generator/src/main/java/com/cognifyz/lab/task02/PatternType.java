package com.cognifyz.lab.task02;

/**
 * Supported number pattern types with safe row limits so output stays aligned and readable.
 */
public enum PatternType {
    INCREASING_TRIANGLE(1, "Increasing Number Triangle", "Left-aligned rows 1..i", 1, 15),
    NUMBER_PYRAMID(2, "Repeated-Row Number Pyramid", "Centered pyramid repeating the row number", 1, 15),
    INVERTED_PYRAMID(3, "Inverted Number Pyramid", "Centered pyramid shrinking from n down to 1", 1, 15),
    PALINDROMIC_PYRAMID(4, "Palindromic Number Pyramid", "Centered mirror sequence 1..i..1", 1, 9),
    NUMBER_DIAMOND(5, "Number Diamond", "Symmetric diamond of half-height n (2n-1 lines)", 1, 9),
    FLOYDS_TRIANGLE(6, "Floyd's Triangle", "Sequential integers arranged in increasing rows", 1, 15),
    PASCALS_TRIANGLE(7, "Pascal's Triangle", "Binomial coefficients computed with long arithmetic", 1, 13);

    private final int menuId;
    private final String displayName;
    private final String description;
    private final int minRows;
    private final int maxRows;

    PatternType(int menuId, String displayName, String description, int minRows, int maxRows) {
        this.menuId = menuId;
        this.displayName = displayName;
        this.description = description;
        this.minRows = minRows;
        this.maxRows = maxRows;
    }

    public int getMenuId() {
        return menuId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getMinRows() {
        return minRows;
    }

    public int getMaxRows() {
        return maxRows;
    }

    public static PatternType fromMenuId(int id) {
        for (PatternType type : values()) {
            if (type.menuId == id) {
                return type;
            }
        }
        return null;
    }
}
