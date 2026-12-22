package com.cognifyz.lab.task04;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Exact decimal temperature conversion engine using {@link BigDecimal}.
 *
 * <p><strong>Precision &amp; Rounding Policy:</strong></p>
 * <ul>
 *     <li>Internal arithmetic uses {@link MathContext#DECIMAL64} (16 significant digits).</li>
 *     <li>Display formatting rounds to {@value #DISPLAY_SCALE} decimal places using
 *     {@link RoundingMode#HALF_UP} and normalizes negative zero to {@code 0.00}.</li>
 * </ul>
 */
public final class TemperatureConverter {
    public static final BigDecimal ABSOLUTE_ZERO_CELSIUS = new BigDecimal("-273.15");
    public static final BigDecimal ABSOLUTE_ZERO_FAHRENHEIT = new BigDecimal("-459.67");
    public static final MathContext CALC_CONTEXT = MathContext.DECIMAL64;
    public static final int DISPLAY_SCALE = 2;
    public static final RoundingMode DISPLAY_ROUNDING = RoundingMode.HALF_UP;

    private static final BigDecimal NINE = new BigDecimal("9");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal THIRTY_TWO = new BigDecimal("32");

    private TemperatureConverter() {
    }

    /**
     * Converts Celsius to Fahrenheit: {@code F = (C * 9 / 5) + 32}.
     */
    public static BigDecimal celsiusToFahrenheit(BigDecimal celsius) {
        Objects.requireNonNull(celsius, "Celsius temperature must not be null.");
        if (celsius.compareTo(ABSOLUTE_ZERO_CELSIUS) < 0) {
            throw new IllegalArgumentException(
                    "Temperature cannot be below absolute zero (" + ABSOLUTE_ZERO_CELSIUS + " °C).");
        }
        return celsius.multiply(NINE, CALC_CONTEXT)
                .divide(FIVE, CALC_CONTEXT)
                .add(THIRTY_TWO, CALC_CONTEXT);
    }

    /**
     * Converts Fahrenheit to Celsius: {@code C = (F - 32) * 5 / 9}.
     */
    public static BigDecimal fahrenheitToCelsius(BigDecimal fahrenheit) {
        Objects.requireNonNull(fahrenheit, "Fahrenheit temperature must not be null.");
        if (fahrenheit.compareTo(ABSOLUTE_ZERO_FAHRENHEIT) < 0) {
            throw new IllegalArgumentException(
                    "Temperature cannot be below absolute zero (" + ABSOLUTE_ZERO_FAHRENHEIT + " °F).");
        }
        return fahrenheit.subtract(THIRTY_TWO, CALC_CONTEXT)
                .multiply(FIVE, CALC_CONTEXT)
                .divide(NINE, CALC_CONTEXT);
    }

    public static BigDecimal convert(BigDecimal value, ConversionDirection direction) {
        Objects.requireNonNull(direction, "direction must not be null");
        return switch (direction) {
            case CELSIUS_TO_FAHRENHEIT -> celsiusToFahrenheit(value);
            case FAHRENHEIT_TO_CELSIUS -> fahrenheitToCelsius(value);
        };
    }

    /**
     * Parses a decimal temperature string, rejecting blank, non-numeric, {@code NaN}, and {@code Infinity}.
     */
    public static BigDecimal parseFiniteDecimal(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Temperature cannot be blank.");
        }
        String trimmed = raw.trim();
        if (trimmed.equalsIgnoreCase("nan")
                || trimmed.equalsIgnoreCase("infinity")
                || trimmed.equalsIgnoreCase("+infinity")
                || trimmed.equalsIgnoreCase("-infinity")
                || trimmed.equalsIgnoreCase("inf")
                || trimmed.equalsIgnoreCase("+inf")
                || trimmed.equalsIgnoreCase("-inf")) {
            throw new IllegalArgumentException("NaN and Infinity are not valid temperatures.");
        }
        try {
            return new BigDecimal(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("'" + trimmed + "' is not a valid decimal number.", ex);
        }
    }

    /**
     * Formats a temperature rounded to {@value #DISPLAY_SCALE} decimals ({@link RoundingMode#HALF_UP}).
     */
    public static String formatTemperature(BigDecimal value, String unit) {
        Objects.requireNonNull(value, "value must not be null");
        BigDecimal rounded = value.setScale(DISPLAY_SCALE, DISPLAY_ROUNDING);
        if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            rounded = BigDecimal.ZERO.setScale(DISPLAY_SCALE, DISPLAY_ROUNDING);
        }
        return rounded.toPlainString() + " " + unit;
    }
}
