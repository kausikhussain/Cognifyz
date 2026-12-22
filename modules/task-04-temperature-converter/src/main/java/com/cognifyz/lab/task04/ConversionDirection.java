package com.cognifyz.lab.task04;

/**
 * Supported conversion directions between Celsius and Fahrenheit.
 */
public enum ConversionDirection {
    CELSIUS_TO_FAHRENHEIT("Celsius to Fahrenheit", "°C", "°F"),
    FAHRENHEIT_TO_CELSIUS("Fahrenheit to Celsius", "°F", "°C");

    private final String label;
    private final String fromUnit;
    private final String toUnit;

    ConversionDirection(String label, String fromUnit, String toUnit) {
        this.label = label;
        this.fromUnit = fromUnit;
        this.toUnit = toUnit;
    }

    public String getLabel() {
        return label;
    }

    public String getFromUnit() {
        return fromUnit;
    }

    public String getToUnit() {
        return toUnit;
    }
}
