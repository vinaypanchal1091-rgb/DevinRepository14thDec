package com.example.calculator;

import java.util.List;

/** Syntax tree produced by {@link Parser} and consumed by {@link Evaluator}. */
sealed interface Node {

  /** A literal: {@link java.math.BigInteger}, {@link Double} or {@link String}. */
  record Constant(Object value) implements Node {}

  /** A bare identifier such as {@code pi}. */
  record Name(String id) implements Node {}

  /** A binary operation such as {@code a + b}. */
  record BinaryOp(BinaryOperator op, Node left, Node right) implements Node {}

  /** A unary operation such as {@code -a}. */
  record UnaryOp(UnaryOperator op, Node operand) implements Node {}

  /** A call such as {@code log(8, 2)}. */
  record Call(String name, List<Node> args, boolean hasKeywords) implements Node {}

  /** Supported binary operators. */
  enum BinaryOperator {
    ADD, SUB, MUL, DIV, FLOOR_DIV, MOD, POW
  }

  /** Supported unary operators. */
  enum UnaryOperator {
    PLUS, MINUS
  }
}
