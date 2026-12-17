package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class ResultFormatterTest {

  @Test
  void integersAreUnchanged() {
    assertEquals("14", ResultFormatter.format(BigInteger.valueOf(14)));
    assertEquals("1" + "0".repeat(100), ResultFormatter.format(BigInteger.TEN.pow(100)));
  }

  @Test
  void integralDoublesDropFraction() {
    assertEquals("3", ResultFormatter.format(3.0));
    assertEquals("0", ResultFormatter.format(-0.0));
    assertEquals("100000000000000000000", ResultFormatter.format(1e20));
  }

  @Test
  void fractionalDoubles() {
    assertEquals("0.30000000000000004", ResultFormatter.format(0.1 + 0.2));
    assertEquals("-2.5", ResultFormatter.format(-2.5));
    assertEquals("0.0001", ResultFormatter.format(1e-4));
  }

  @Test
  void smallDoublesUseScientificNotation() {
    assertEquals("1e-05", ResultFormatter.format(1e-5));
    assertEquals("1.5e-07", ResultFormatter.format(1.5e-7));
  }

  @Test
  void nonFiniteDoubles() {
    assertEquals("inf", ResultFormatter.format(Double.POSITIVE_INFINITY));
    assertEquals("-inf", ResultFormatter.format(Double.NEGATIVE_INFINITY));
    assertEquals("nan", ResultFormatter.format(Double.NaN));
  }
}
