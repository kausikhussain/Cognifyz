package com.cognifyz.lab.task04;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TemperatureConverterTest {

    @Test
    void referencePointsCelsiusToFahrenheitAreExact() {
        assertEquals(0, new BigDecimal("-40").compareTo(TemperatureConverter.celsiusToFahrenheit(new BigDecimal("-40"))));
        assertEquals(0, new BigDecimal("32").compareTo(TemperatureConverter.celsiusToFahrenheit(BigDecimal.ZERO)));
        assertEquals(0, new BigDecimal("212").compareTo(TemperatureConverter.celsiusToFahrenheit(new BigDecimal("100"))));
        assertEquals(0, new BigDecimal("98.6").compareTo(TemperatureConverter.celsiusToFahrenheit(new BigDecimal("37"))));
        assertEquals(0, new BigDecimal("-459.67").compareTo(TemperatureConverter.celsiusToFahrenheit(new BigDecimal("-273.15"))));
    }

    @Test
    void referencePointsFahrenheitToCelsiusAreExact() {
        assertEquals(0, new BigDecimal("-40").compareTo(TemperatureConverter.fahrenheitToCelsius(new BigDecimal("-40"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(TemperatureConverter.fahrenheitToCelsius(new BigDecimal("32"))));
        assertEquals(0, new BigDecimal("100").compareTo(TemperatureConverter.fahrenheitToCelsius(new BigDecimal("212"))));
        assertEquals(0, new BigDecimal("37").compareTo(TemperatureConverter.fahrenheitToCelsius(new BigDecimal("98.6"))));
        assertEquals(0, new BigDecimal("-273.15").compareTo(TemperatureConverter.fahrenheitToCelsius(new BigDecimal("-459.67"))));
    }

    @Test
    void decimalAndNegativeTemperaturesRoundWithHalfUpPolicy() {
        BigDecimal f = TemperatureConverter.celsiusToFahrenheit(new BigDecimal("23.5"));
        assertEquals("74.30 °F", TemperatureConverter.formatTemperature(f, "°F"));

        BigDecimal c = TemperatureConverter.fahrenheitToCelsius(new BigDecimal("100"));
        assertEquals("37.78 °C", TemperatureConverter.formatTemperature(c, "°C"));

        BigDecimal neg = TemperatureConverter.celsiusToFahrenheit(new BigDecimal("-12.25"));
        assertEquals("9.95 °F", TemperatureConverter.formatTemperature(neg, "°F"));

        assertEquals("0.00 °C", TemperatureConverter.formatTemperature(new BigDecimal("-0.001"), "°C"));
    }

    @Test
    void rejectsBelowAbsoluteZero() {
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.celsiusToFahrenheit(new BigDecimal("-273.1501")));
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.fahrenheitToCelsius(new BigDecimal("-459.6701")));
    }

    @Test
    void rejectsBlankNonNumericNanAndInfinities() {
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.parseFiniteDecimal(""));
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.parseFiniteDecimal("abc"));
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.parseFiniteDecimal("NaN"));
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.parseFiniteDecimal("Infinity"));
        assertThrows(IllegalArgumentException.class, () -> TemperatureConverter.parseFiniteDecimal("-Infinity"));
    }
}
