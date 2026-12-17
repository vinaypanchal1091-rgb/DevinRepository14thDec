package com.example.calculator;

import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Map;

/**
 * Extended calculator with exponential and logarithmic operations.
 *
 * <p>Adds the constants {@code e}, {@code pi} and {@code tau} and the functions
 * {@code exp, ln, log, log2, log10, sqrt, pow} on top of the arithmetic
 * supported by {@link Calculator}.
 */
public final class ExtendedCalculator {

  static final String USAGE = String.join(System.lineSeparator(),
      "Extended calculator with exponential and logarithmic operations.",
      "",
      "Adds constants (e, pi, tau) and functions (exp, ln, log, log2, log10,",
      "sqrt, pow) on top of the arithmetic supported by Calculator.",
      "",
      "Usage:",
      "    java -cp target/calculator.jar com.example.calculator.ExtendedCalculator",
      "        interactive mode",
      "    java -cp target/calculator.jar com.example.calculator.ExtendedCalculator"
          + " \"exp(2) * e\"",
      "        evaluate a single expression");

  private static final Map<String, Double> CONSTANTS = Map.of(
      "e", Math.E,
      "pi", Math.PI,
      "tau", 2 * Math.PI);

  private static final Map<String, MathFunction> FUNCTIONS = Map.of(
      "exp", MathFunction.unary(ExtendedCalculator::exp),
      "ln", MathFunction.unary(ExtendedCalculator::ln),
      "log", new MathFunction(1, 2, args -> args.length == 1
          ? ln(args[0])
          : logWithBase(args[0], args[1])),
      "log2", MathFunction.unary(ExtendedCalculator::log2),
      "log10", MathFunction.unary(x -> Math.log10(requirePositive(x))),
      "sqrt", MathFunction.unary(ExtendedCalculator::sqrt),
      "pow", new MathFunction(2, 2, args -> pow(args[0], args[1])));

  private static final int SUBNORMAL_SHIFT = 54;

  private static final Evaluator EVALUATOR = new Evaluator(CONSTANTS, FUNCTIONS);

  private ExtendedCalculator() {}

  /**
   * Evaluates an expression.
   *
   * @param expression the expression, e.g. {@code "exp(1) + sqrt(9)"}
   * @return the result as a {@link java.math.BigInteger} or {@link Double}
   * @throws IllegalArgumentException for invalid or unsupported expressions
   *     and math domain errors
   * @throws ArithmeticException for division by zero or numeric overflow
   */
  public static Number evaluate(String expression) {
    return EVALUATOR.evaluate(expression);
  }

  /** Runs the extended calculator from the command line. */
  public static void main(String[] args) {
    CalculatorCli cli = new CalculatorCli(ExtendedCalculator::evaluate,
        "Extended Calculator — supports e, pi, tau and"
            + " exp/ln/log/log2/log10/sqrt/pow.",
        USAGE);
    System.exit(cli.run(args, new InputStreamReader(System.in, Charset.defaultCharset()),
        System.out, System.err));
  }

  private static double exp(double x) {
    return checkRange(Math.exp(x), x);
  }

  private static double ln(double x) {
    return Math.log(requirePositive(x));
  }

  private static double log2(double x) {
    requirePositive(x);
    if (!Double.isFinite(x)) {
      return x;
    }
    int offset = 0;
    if (x < Double.MIN_NORMAL) {
      x = Math.scalb(x, SUBNORMAL_SHIFT);
      offset = SUBNORMAL_SHIFT;
    }
    // Split x = m * 2^exponent with m in [1, 2) so that powers of two are
    // exact and the logarithm is only taken of a value close to 1.
    int exponent = Math.getExponent(x) - offset;
    double mantissa = Math.scalb(x, -Math.getExponent(x));
    if (mantissa >= Math.sqrt(2.0)) {
      return Math.log(mantissa) / Math.log(2.0) + exponent;
    }
    return Math.log(mantissa / 2.0) / Math.log(2.0) + (exponent + 1);
  }

  private static double logWithBase(double x, double base) {
    double denominator = ln(base);
    if (denominator == 0.0) {
      throw new ArithmeticException("float division by zero");
    }
    return ln(x) / denominator;
  }

  private static double sqrt(double x) {
    if (x < 0) {
      throw domainError();
    }
    return Math.sqrt(x);
  }

  private static double pow(double base, double exponent) {
    boolean nonIntegerExponent = Double.isFinite(exponent) && exponent != Math.rint(exponent);
    if ((base == 0.0 && exponent < 0) || (base < 0 && nonIntegerExponent)) {
      throw domainError();
    }
    return checkRange(Math.pow(base, exponent), base, exponent);
  }

  private static double requirePositive(double x) {
    if (!(x > 0)) {
      throw domainError();
    }
    return x;
  }

  private static double checkRange(double result, double... inputs) {
    if (Double.isInfinite(result)) {
      for (double input : inputs) {
        if (!Double.isFinite(input)) {
          return result;
        }
      }
      throw new ArithmeticException("math range error");
    }
    return result;
  }

  private static IllegalArgumentException domainError() {
    return new IllegalArgumentException("math domain error");
  }
}
