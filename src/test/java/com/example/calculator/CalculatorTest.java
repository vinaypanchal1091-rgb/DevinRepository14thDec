package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class CalculatorTest {

  private static void assertResult(double expected, String expression) {
    assertEquals(expected, Calculator.evaluate(expression).doubleValue(), 1e-9);
  }

  @Test
  void addition() {
    assertEquals(BigInteger.valueOf(5), Calculator.evaluate("2 + 3"));
  }

  @Test
  void subtraction() {
    assertEquals(BigInteger.valueOf(6), Calculator.evaluate("10 - 4"));
  }

  @Test
  void multiplication() {
    assertEquals(BigInteger.valueOf(42), Calculator.evaluate("6 * 7"));
  }

  @Test
  void divisionAlwaysReturnsDouble() {
    assertEquals(4.0, Calculator.evaluate("8 / 2"));
  }

  @Test
  void floorDivision() {
    assertEquals(BigInteger.valueOf(3), Calculator.evaluate("7 // 2"));
    assertEquals(BigInteger.valueOf(-4), Calculator.evaluate("-7 // 2"));
    assertEquals(-4.0, Calculator.evaluate("-7.0 // 2"));
  }

  @Test
  void modulo() {
    assertEquals(BigInteger.ONE, Calculator.evaluate("7 % 2"));
    assertEquals(BigInteger.ONE, Calculator.evaluate("-7 % 2"));
    assertEquals(BigInteger.valueOf(-1), Calculator.evaluate("7 % -2"));
    assertEquals(1.5, Calculator.evaluate("-0.5 % 2"));
  }

  @Test
  void power() {
    assertEquals(BigInteger.valueOf(1024), Calculator.evaluate("2 ** 10"));
    assertEquals(0.5, Calculator.evaluate("2 ** -1"));
  }

  @Test
  void powerIsRightAssociativeAndBindsTighterThanUnaryMinus() {
    assertEquals(BigInteger.valueOf(512), Calculator.evaluate("2 ** 3 ** 2"));
    assertEquals(BigInteger.valueOf(-4), Calculator.evaluate("-2 ** 2"));
  }

  @Test
  void operatorPrecedence() {
    assertEquals(BigInteger.valueOf(14), Calculator.evaluate("2 + 3 * 4"));
  }

  @Test
  void parentheses() {
    assertEquals(BigInteger.valueOf(20), Calculator.evaluate("(2 + 3) * 4"));
  }

  @Test
  void unaryMinus() {
    assertEquals(BigInteger.valueOf(-3), Calculator.evaluate("-5 + 2"));
  }

  @Test
  void unaryPlus() {
    assertEquals(BigInteger.valueOf(5), Calculator.evaluate("+5"));
  }

  @Test
  void floats() {
    assertResult(0.3, "0.1 + 0.2");
    assertResult(0.5, ".5");
    assertResult(1500.0, "1.5e3");
  }

  @Test
  void nestedExpression() {
    assertResult(3, "((1 + 2) * (3 + 4)) / 7");
  }

  @Test
  void divisionByZero() {
    assertThrows(ArithmeticException.class, () -> Calculator.evaluate("1 / 0"));
    assertThrows(ArithmeticException.class, () -> Calculator.evaluate("1 // 0"));
    assertThrows(ArithmeticException.class, () -> Calculator.evaluate("1 % 0.0"));
  }

  @Test
  void invalidSyntax() {
    IllegalArgumentException exc =
        assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("2 +"));
    assertEquals("Invalid expression: '2 +'", exc.getMessage());
  }

  @Test
  void emptyExpression() {
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate(""));
  }

  @Test
  void unbalancedParentheses() {
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("(1 + 2"));
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("1 + 2)"));
  }

  @Test
  void rejectsNames() {
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("x + 1"));
  }

  @Test
  void rejectsFunctionCalls() {
    assertThrows(IllegalArgumentException.class,
        () -> Calculator.evaluate("__import__('os').system('echo hi')"));
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("sqrt(4)"));
  }

  @Test
  void rejectsStrings() {
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("'abc'"));
  }

  @Test
  void rejectsBooleans() {
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate("True + 1"));
  }

  @Test
  void deeplyNestedParenthesesRaiseIllegalArgument() {
    String expression = "(".repeat(100_000) + "1" + ")".repeat(100_000);
    assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate(expression));
  }
}
