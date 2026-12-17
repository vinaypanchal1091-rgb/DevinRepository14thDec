package com.example.calculator;

import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Map;

/**
 * A simple calculator.
 *
 * <p>Supports {@code + - * / // % **}, parentheses and unary {@code +}/{@code -}.
 *
 * <pre>
 * java -jar target/calculator.jar              # interactive mode
 * java -jar target/calculator.jar "2 + 3 * 4"  # evaluate a single expression
 * </pre>
 */
public final class Calculator {

  private static final Evaluator EVALUATOR = new Evaluator(Map.of(), Map.of());

  private Calculator() {}

  /**
   * Evaluates an arithmetic expression.
   *
   * @param expression the expression, e.g. {@code "(2 + 3) * 4"}
   * @return the result as a {@link java.math.BigInteger} or {@link Double}
   * @throws IllegalArgumentException for invalid or unsupported expressions
   * @throws ArithmeticException for division by zero or numeric overflow
   */
  public static Number evaluate(String expression) {
    return EVALUATOR.evaluate(expression);
  }

  /** Runs the calculator from the command line. */
  public static void main(String[] args) {
    CalculatorCli cli = new CalculatorCli(Calculator::evaluate,
        "Simple Calculator — type an expression and press Enter.", null);
    System.exit(cli.run(args, new InputStreamReader(System.in, Charset.defaultCharset()),
        System.out, System.err));
  }
}
