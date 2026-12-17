package com.example.calculator;

import java.math.BigDecimal;
import java.math.BigInteger;

/** Formats calculator results for display. */
public final class ResultFormatter {

  private static final int MIN_FIXED_EXPONENT = -4;
  private static final int MAX_FIXED_EXPONENT = 16;

  private ResultFormatter() {}

  /**
   * Formats a result, printing integral floating point values without a
   * fractional part (e.g. {@code 4.0} is shown as {@code 4}).
   */
  public static String format(Number value) {
    if (value instanceof Double d && Double.isFinite(d) && d == Math.rint(d)) {
      return new BigDecimal(d).toBigInteger().toString();
    }
    return repr(value);
  }

  /**
   * Returns the shortest round-trip representation of a number, using
   * fixed notation for exponents in [-4, 16) and scientific notation
   * otherwise (e.g. {@code 1e-05}, {@code 1.5e+16}, {@code inf}).
   */
  static String repr(Number value) {
    if (value instanceof BigInteger) {
      return value.toString();
    }
    double d = value.doubleValue();
    if (Double.isNaN(d)) {
      return "nan";
    }
    if (Double.isInfinite(d)) {
      return d > 0 ? "inf" : "-inf";
    }
    String sign = (d < 0 || (d == 0.0 && 1 / d < 0)) ? "-" : "";
    if (d == 0.0) {
      return sign + "0.0";
    }
    BigDecimal decimal = new BigDecimal(Double.toString(Math.abs(d))).stripTrailingZeros();
    String digits = decimal.unscaledValue().toString();
    int exponent = digits.length() - 1 - decimal.scale();
    if (exponent >= MIN_FIXED_EXPONENT && exponent < MAX_FIXED_EXPONENT) {
      String plain = decimal.toPlainString();
      return sign + (plain.contains(".") ? plain : plain + ".0");
    }
    String mantissa = digits.length() > 1
        ? digits.charAt(0) + "." + digits.substring(1)
        : digits;
    return String.format("%s%se%s%02d", sign, mantissa, exponent < 0 ? "-" : "+",
        Math.abs(exponent));
  }

  /** Quotes text for use in error messages. */
  static String quote(String text) {
    return "'" + text + "'";
  }
}
