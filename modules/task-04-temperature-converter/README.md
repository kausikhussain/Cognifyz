# Task 04 — Temperature Converter (`BigDecimal`)

- **Level:** Level 2 — Intermediate
- **Official Objective:** Enable users to input temperatures and choose the conversion direction between Fahrenheit and Celsius.
- **Entry Point:** `com.cognifyz.lab.task04.TemperatureConverterApp`

## Formulas & Precision Policy

- `F = (C × 9/5) + 32`
- `C = (F − 32) × 5/9`
- **Internal precision:** `BigDecimal` with `MathContext.DECIMAL64` (16 significant digits), avoiding binary floating-point rounding drift.
- **Display policy:** `setScale(2, RoundingMode.HALF_UP)` with negative zero normalized to `0.00`.

## Validation

- Rejects blank, non-numeric, `NaN`, `Infinity`, `-Infinity`, `Inf`
- Rejects values below absolute zero (`-273.15 °C` / `-459.67 °F`)
- Rejects extreme magnitudes above `±1e12` in console input
- Handles EOF (`Ctrl+D` / `Ctrl+Z`) cleanly

## Build & Run

```bash
./mvnw -pl modules/task-04-temperature-converter verify
java -jar modules/task-04-temperature-converter/target/task-04-temperature-converter-1.0.0.jar
```

## Known Limitations

- Supports Celsius and Fahrenheit only (Kelvin is outside the prompt scope).
- Session conversion history lives in memory only.

## Learning Outcomes

Exact decimal arithmetic with `BigDecimal`, explicit rounding policies, separating pure math from formatting, physical domain validation.
