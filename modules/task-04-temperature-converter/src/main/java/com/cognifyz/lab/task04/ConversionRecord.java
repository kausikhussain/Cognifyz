package com.cognifyz.lab.task04;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable session conversion history entry.
 */
public record ConversionRecord(
        ConversionDirection direction,
        BigDecimal inputValue,
        BigDecimal outputValue,
        LocalDateTime timestamp
) {
}
