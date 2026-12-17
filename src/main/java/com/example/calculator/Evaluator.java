package com.example.calculator;

import java.math.BigInteger;
import java.util.Map;

/**
 * Safely evaluates arithmetic expressions without executing arbitrary code.
 *
 * <p>Only numeric literals, the configured constants and functions, the
 * operators {@code + - * / // % **}, unary {@code +}/{@code -} and
 * parentheses are accepted. Nesting depth and exponent size are bounded to
 * prevent resource exhaustion.
 */
final class Evaluator {

  static final int MAX_DEPTH = 200;
  static final int MAX_POW_EXPONENT = 10_000;
  static final long MAX_POW_RESULT_BITS = 1_000_000L;

  private static final BigInteger MAX_POW_EXPONENT_BIG =
      BigInteger.valueOf(MAX_POW_EXPONENT);

  private final Map<String, Double> constants;
  private final Map<String, MathFunction> functions;

  Evaluator(Map<String, Double> constants, Map<String, MathFunction> functions) {
    this.constants = Map.copyOf(constants);
    this.functions = Map.copyOf(functions);
  }

  /**
   * Evaluates an expression and returns a {@link BigInteger} or {@link Double}.
   *
   * @throws IllegalArgumentException for invalid or unsupported expressions
   *     and math domain errors
   * @throws ArithmeticException for division by zero and numeric overflow
   */
  Number evaluate(String expression) {
    return evaluate(Parser.parse(expression), MAX_DEPTH);
  }

  private Number evaluate(Node node, int depth) {
    if (depth <= 0) {
      throw new IllegalArgumentException("Expression too deeply nested");
    }
    if (node instanceof Node.Constant constant) {
      return evaluateConstant(constant);
    }
    if (node instanceof Node.Name name) {
      Double value = constants.get(name.id());
      if (value == null) {
        throw new IllegalArgumentException(
            "Unknown name: " + ResultFormatter.quote(name.id()));
      }
      return value;
    }
    if (node instanceof Node.BinaryOp binary) {
      Number left = evaluate(binary.left(), depth - 1);
      Number right = evaluate(binary.right(), depth - 1);
      return applyBinary(binary.op(), left, right);
    }
    if (node instanceof Node.UnaryOp unary) {
      Number operand = evaluate(unary.operand(), depth - 1);
      return unary.op() == Node.UnaryOperator.MINUS
          ? Arithmetic.negate(operand)
          : operand;
    }
    if (node instanceof Node.Call call) {
      return evaluateCall(call, depth);
    }
    throw new IllegalArgumentException("Unsupported expression: " + node);
  }

  private static Number evaluateConstant(Node.Constant constant) {
    Object value = constant.value();
    if (value instanceof BigInteger integer) {
      return integer;
    }
    if (value instanceof Double d) {
      if (!Double.isFinite(d)) {
        throw new IllegalArgumentException(
            "Non-finite value: " + ResultFormatter.repr(d));
      }
      return d;
    }
    throw new IllegalArgumentException(
        "Unsupported value: " + ResultFormatter.quote(String.valueOf(value)));
  }

  private static Number applyBinary(Node.BinaryOperator op, Number left, Number right) {
    switch (op) {
      case ADD:
        return Arithmetic.add(left, right);
      case SUB:
        return Arithmetic.subtract(left, right);
      case MUL:
        return Arithmetic.multiply(left, right);
      case DIV:
        return Arithmetic.divide(left, right);
      case FLOOR_DIV:
        return Arithmetic.floorDivide(left, right);
      case MOD:
        return Arithmetic.modulo(left, right);
      case POW:
        checkPowerLimits(left, right);
        return Arithmetic.power(left, right);
      default:
        throw new IllegalArgumentException("Unsupported operator: " + op);
    }
  }

  private static void checkPowerLimits(Number base, Number exponent) {
    boolean exponentTooLarge = exponent instanceof BigInteger e
        ? e.abs().compareTo(MAX_POW_EXPONENT_BIG) > 0
        : Math.abs(exponent.doubleValue()) > MAX_POW_EXPONENT;
    if (exponentTooLarge) {
      throw new IllegalArgumentException("Exponent too large");
    }
    if (base instanceof BigInteger b && exponent instanceof BigInteger e && e.signum() > 0) {
      long bits = Math.max(b.abs().bitLength(), 1);
      if (e.longValue() * bits > MAX_POW_RESULT_BITS) {
        throw new IllegalArgumentException("Power result too large");
      }
    }
  }

  private Number evaluateCall(Node.Call call, int depth) {
    MathFunction function = functions.get(call.name());
    if (function == null) {
      throw new IllegalArgumentException("Unsupported function call");
    }
    if (call.hasKeywords()) {
      throw new IllegalArgumentException("Keyword arguments are not supported");
    }
    double[] args = new double[call.args().size()];
    for (int i = 0; i < args.length; i++) {
      args[i] = Arithmetic.toDouble(evaluate(call.args().get(i), depth - 1));
    }
    if (!function.acceptsArgCount(args.length)) {
      throw new IllegalArgumentException(
          "Wrong number of arguments for " + call.name() + "()");
    }
    double result = function.apply(args);
    if (!Double.isFinite(result)) {
      throw new IllegalArgumentException("Result is not finite");
    }
    return result;
  }
}
