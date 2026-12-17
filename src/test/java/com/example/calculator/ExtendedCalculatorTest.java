package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class ExtendedCalculatorTest {

  private static final double TOLERANCE = 1e-9;

  private static double eval(String expression) {
    return ExtendedCalculator.evaluate(expression).doubleValue();
  }

  private static void assertRejected(String messagePart, String expression) {
    Executable call = () -> ExtendedCalculator.evaluate(expression);
    IllegalArgumentException exc = assertThrows(IllegalArgumentException.class, call);
    assertTrue(exc.getMessage().contains(messagePart),
        () -> "unexpected message: " + exc.getMessage());
  }

  @Nested
  class Constants {
    @Test
    void e() {
      assertEquals(Math.E, eval("e"), TOLERANCE);
    }

    @Test
    void pi() {
      assertEquals(Math.PI, eval("pi"), TOLERANCE);
    }

    @Test
    void tau() {
      assertEquals(2 * Math.PI, eval("tau"), TOLERANCE);
    }

    @Test
    void rejectsUnknownName() {
      assertRejected("Unknown name", "x + 1");
    }
  }

  @Nested
  class Functions {
    @Test
    void exp() {
      assertEquals(Math.exp(2), eval("exp(2)"), TOLERANCE);
    }

    @Test
    void expZero() {
      assertEquals(1.0, eval("exp(0)"));
    }

    @Test
    void lnOfE() {
      assertEquals(1.0, eval("ln(e)"), TOLERANCE);
    }

    @Test
    void logDefaultBase() {
      assertEquals(Math.log(100), eval("log(100)"), TOLERANCE);
    }

    @Test
    void logWithBase() {
      assertEquals(3.0, eval("log(8, 2)"), TOLERANCE);
    }

    @Test
    void log2() {
      assertEquals(10.0, eval("log2(1024)"));
    }

    @Test
    void log10() {
      assertEquals(3.0, eval("log10(1000)"), TOLERANCE);
    }

    @Test
    void sqrt() {
      assertEquals(12.0, eval("sqrt(144)"), TOLERANCE);
    }

    @Test
    void pow() {
      assertEquals(1024.0, eval("pow(2, 10)"), TOLERANCE);
    }

    @Test
    void wrongArgCount() {
      assertRejected("Wrong number of arguments", "exp(1, 2)");
      assertRejected("Wrong number of arguments", "pow(2)");
    }

    @Test
    void keywordArgsRejected() {
      assertRejected("Keyword", "log(x=2)");
    }

    @Test
    void logOfNegative() {
      assertRejected("domain", "log(-1)");
    }

    @Test
    void sqrtOfNegative() {
      assertRejected("domain", "sqrt(-1)");
    }

    @Test
    void logOfZero() {
      assertRejected("domain", "log(0)");
    }

    @Test
    void logBaseOneDividesByZero() {
      assertThrows(ArithmeticException.class, () -> ExtendedCalculator.evaluate("log(8, 1)"));
    }

    @Test
    void expOverflow() {
      assertThrows(ArithmeticException.class, () -> ExtendedCalculator.evaluate("exp(10000)"));
    }
  }

  @Nested
  class Composition {
    @Test
    void functionsWithArithmetic() {
      assertEquals(Math.E + 3 * 3, eval("exp(1) + sqrt(9) * log10(1000)"), TOLERANCE);
    }

    @Test
    void powerOfE() {
      assertEquals(Math.E * Math.E, eval("e ** 2"), TOLERANCE);
    }

    @Test
    void unaryMinusOnCall() {
      assertEquals(-1.0, eval("-exp(0)"));
    }

    @Test
    void nestedCalls() {
      assertEquals(3.0, eval("sqrt(sqrt(81))"), TOLERANCE);
    }

    @Test
    void functionResultInExpression() {
      assertEquals(14.0, eval("2 + 3 * sqrt(16)"), TOLERANCE);
    }

    @Test
    void lnExpInverse() {
      assertEquals(5.0, eval("ln(exp(5))"), TOLERANCE);
    }
  }

  @Nested
  class InheritedArithmetic {
    @Test
    void basicOpsStillWork() {
      assertEquals(BigInteger.valueOf(14), ExtendedCalculator.evaluate("2 + 3 * 4"));
      assertEquals(3.0, ExtendedCalculator.evaluate("(10 - 4) / 2"));
      assertEquals(BigInteger.ONE, ExtendedCalculator.evaluate("7 % 3"));
      assertEquals(BigInteger.valueOf(-3), ExtendedCalculator.evaluate("-5 + 2"));
    }
  }

  @Nested
  class Security {
    @Test
    void rejectsArbitraryCall() {
      assertRejected("", "os.system('id')");
    }

    @Test
    void rejectsImport() {
      assertRejected("Unsupported function call", "__import__('os')");
    }

    @Test
    void rejectsAttributeAccess() {
      assertRejected("", "math.sqrt(4)");
    }

    @Test
    void rejectsStringConstant() {
      assertRejected("Unsupported value", "'abc'");
    }

    @Test
    void rejectsBool() {
      assertRejected("", "True + 1");
    }

    @Test
    void rejectsLambda() {
      assertRejected("", "(lambda x: x)(1)");
    }
  }

  @Nested
  class Guards {
    @Test
    void nonFiniteLiteral() {
      assertRejected("Non-finite", "1e999");
    }

    @Test
    void exponentBombBlocked() {
      assertRejected("Exponent too large", "9 ** 9 ** 9");
    }

    @Test
    void exponentBombViaHugeBaseBlocked() {
      assertRejected("too large", "(9 ** 9999) ** 9999");
    }

    @Test
    void reasonablePowerAllowed() {
      assertEquals(BigInteger.TEN.pow(100), ExtendedCalculator.evaluate("10 ** 100"));
    }

    @Test
    void deepExpressionRaisesIllegalArgumentNotCrash() {
      assertRejected("deeply nested", "1+".repeat(3000) + "1");
    }

    @Test
    void invalidSyntax() {
      assertRejected("Invalid expression", "2 +");
    }

    @Test
    void emptyExpression() {
      assertRejected("", "");
    }

    @Test
    void divisionByZero() {
      assertThrows(ArithmeticException.class, () -> ExtendedCalculator.evaluate("1 / 0"));
    }
  }
}
