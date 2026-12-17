package com.example.calculator;

import java.util.function.ToDoubleFunction;

/**
 * A named mathematical function callable from an expression.
 *
 * @param minArgs minimum number of arguments accepted
 * @param maxArgs maximum number of arguments accepted
 * @param body implementation receiving exactly the supplied arguments
 */
record MathFunction(int minArgs, int maxArgs, ToDoubleFunction<double[]> body) {

  static MathFunction unary(java.util.function.DoubleUnaryOperator op) {
    return new MathFunction(1, 1, args -> op.applyAsDouble(args[0]));
  }

  boolean acceptsArgCount(int count) {
    return count >= minArgs && count <= maxArgs;
  }

  double apply(double[] args) {
    return body.applyAsDouble(args);
  }
}
