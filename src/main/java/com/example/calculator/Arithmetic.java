package com.example.calculator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/**
 * Arithmetic on {@link BigInteger} and {@link Double} operands.
 *
 * <p>Integers have arbitrary precision; mixing an integer with a floating
 * point value yields a floating point result. True division always yields a
 * floating point value, while floor division and modulo round towards
 * negative infinity (the result of modulo takes the sign of the divisor).
 */
final class Arithmetic {

  private Arithmetic() {}

  static Number add(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      return x.add(y);
    }
    return toDouble(a) + toDouble(b);
  }

  static Number subtract(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      return x.subtract(y);
    }
    return toDouble(a) - toDouble(b);
  }

  static Number multiply(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      return x.multiply(y);
    }
    return toDouble(a) * toDouble(b);
  }

  static Number divide(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      if (y.signum() == 0) {
        throw new ArithmeticException("division by zero");
      }
      double result = new BigDecimal(x)
          .divide(new BigDecimal(y), MathContext.DECIMAL128)
          .doubleValue();
      if (Double.isInfinite(result)) {
        throw new ArithmeticException(
            "integer division result too large for a float");
      }
      return result;
    }
    double divisor = toDouble(b);
    if (divisor == 0.0) {
      throw new ArithmeticException("float division by zero");
    }
    return toDouble(a) / divisor;
  }

  static Number floorDivide(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      if (y.signum() == 0) {
        throw new ArithmeticException("integer division or modulo by zero");
      }
      BigInteger[] qr = x.divideAndRemainder(y);
      if (qr[1].signum() != 0 && qr[1].signum() != y.signum()) {
        return qr[0].subtract(BigInteger.ONE);
      }
      return qr[0];
    }
    double divisor = toDouble(b);
    if (divisor == 0.0) {
      throw new ArithmeticException("float floor division by zero");
    }
    return floatDivMod(toDouble(a), divisor)[0];
  }

  static Number modulo(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      if (y.signum() == 0) {
        throw new ArithmeticException("integer division or modulo by zero");
      }
      BigInteger r = x.remainder(y);
      if (r.signum() != 0 && r.signum() != y.signum()) {
        return r.add(y);
      }
      return r;
    }
    double divisor = toDouble(b);
    if (divisor == 0.0) {
      throw new ArithmeticException("float modulo by zero");
    }
    return floatDivMod(toDouble(a), divisor)[1];
  }

  static Number power(Number a, Number b) {
    if (a instanceof BigInteger x && b instanceof BigInteger y) {
      if (y.signum() >= 0) {
        return x.pow(y.intValueExact());
      }
      if (x.signum() == 0) {
        throw new ArithmeticException(
            "0.0 cannot be raised to a negative power");
      }
    }
    double base = toDouble(a);
    double exponent = toDouble(b);
    if (base == 0.0 && exponent < 0) {
      throw new ArithmeticException("0.0 cannot be raised to a negative power");
    }
    if (base < 0 && Double.isFinite(exponent) && exponent != Math.rint(exponent)) {
      throw new IllegalArgumentException(
          "Complex results are not supported");
    }
    double result = Math.pow(base, exponent);
    if (Double.isInfinite(result) && Double.isFinite(base) && Double.isFinite(exponent)) {
      throw new ArithmeticException("Numerical result out of range");
    }
    return result;
  }

  static Number negate(Number a) {
    if (a instanceof BigInteger x) {
      return x.negate();
    }
    return -a.doubleValue();
  }

  /** Converts a number to a double, rejecting integers too large to fit. */
  static double toDouble(Number value) {
    double result = value.doubleValue();
    if (value instanceof BigInteger && Double.isInfinite(result)) {
      throw new ArithmeticException("int too large to convert to float");
    }
    return result;
  }

  /** Returns {floor quotient, modulo} for doubles, rounding to -infinity. */
  private static double[] floatDivMod(double x, double y) {
    double mod = x % y;
    double div = (x - mod) / y;
    if (mod != 0.0) {
      if ((y < 0) != (mod < 0)) {
        mod += y;
        div -= 1.0;
      }
    } else {
      mod = Math.copySign(0.0, y);
    }
    double floorDiv;
    if (div != 0.0) {
      floorDiv = Math.floor(div);
      if (div - floorDiv > 0.5) {
        floorDiv += 1.0;
      }
    } else {
      floorDiv = Math.copySign(0.0, x / y);
    }
    return new double[] {floorDiv, mod};
  }
}
