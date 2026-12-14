#!/usr/bin/env python3
"""Extended calculator with exponential and logarithmic operations.

Adds constants (e, pi, tau) and functions (exp, ln, log, log2, log10,
sqrt, pow) on top of the arithmetic supported by calculator.py.

Usage:
    python3 extended_calculator.py                  # interactive mode
    python3 extended_calculator.py "exp(2) * e"     # evaluate a single expression
"""

from __future__ import annotations

import ast
import math
import sys

from calculator import _BINARY_OPERATORS, _UNARY_OPERATORS, _format_result

_CONSTANTS = {
    "e": math.e,
    "pi": math.pi,
    "tau": math.tau,
}

_FUNCTIONS = {
    "exp": math.exp,
    "ln": math.log,
    "log": math.log,
    "log2": math.log2,
    "log10": math.log10,
    "sqrt": math.sqrt,
    "pow": math.pow,
}

_HANDLED_ERRORS = (ValueError, ZeroDivisionError, OverflowError, RecursionError)

_MAX_DEPTH = 200
_MAX_POW_EXPONENT = 10_000
_MAX_POW_RESULT_BITS = 1_000_000


def evaluate(expression: str) -> int | float:
    """Evaluate an expression string and return the result.

    Supports +, -, *, /, //, %, **, parentheses, unary +/-,
    constants e/pi/tau, and the functions in _FUNCTIONS.
    Raises ValueError for invalid or unsupported expressions.
    """
    try:
        tree = ast.parse(expression, mode="eval")
    except SyntaxError as exc:
        raise ValueError(f"Invalid expression: {expression!r}") from exc
    return _eval_node(tree.body, _MAX_DEPTH)


def _eval_node(node: ast.AST, depth: int) -> int | float:
    if depth <= 0:
        raise ValueError("Expression too deeply nested")
    if isinstance(node, ast.Constant):
        if isinstance(node.value, bool) or not isinstance(node.value, (int, float)):
            raise ValueError(f"Unsupported value: {node.value!r}")
        if isinstance(node.value, float) and not math.isfinite(node.value):
            raise ValueError(f"Non-finite value: {node.value!r}")
        return node.value
    if isinstance(node, ast.Name):
        if node.id not in _CONSTANTS:
            raise ValueError(f"Unknown name: {node.id!r}")
        return _CONSTANTS[node.id]
    if isinstance(node, ast.BinOp):
        op = _BINARY_OPERATORS.get(type(node.op))
        if op is None:
            raise ValueError(f"Unsupported operator: {ast.dump(node.op)}")
        left = _eval_node(node.left, depth - 1)
        right = _eval_node(node.right, depth - 1)
        if isinstance(node.op, ast.Pow):
            if isinstance(right, (int, float)) and abs(right) > _MAX_POW_EXPONENT:
                raise ValueError("Exponent too large")
            if isinstance(left, int) and isinstance(right, int) and right > 0:
                if right * max(left.bit_length(), 1) > _MAX_POW_RESULT_BITS:
                    raise ValueError("Power result too large")
        return op(left, right)
    if isinstance(node, ast.UnaryOp):
        op = _UNARY_OPERATORS.get(type(node.op))
        if op is None:
            raise ValueError(f"Unsupported operator: {ast.dump(node.op)}")
        return op(_eval_node(node.operand, depth - 1))
    if isinstance(node, ast.Call):
        if not isinstance(node.func, ast.Name) or node.func.id not in _FUNCTIONS:
            raise ValueError("Unsupported function call")
        if node.keywords:
            raise ValueError("Keyword arguments are not supported")
        func = _FUNCTIONS[node.func.id]
        args = [_eval_node(arg, depth - 1) for arg in node.args]
        try:
            result = func(*args)
        except TypeError as exc:
            raise ValueError(f"Wrong number of arguments for {node.func.id}()") from exc
        if isinstance(result, float) and not math.isfinite(result):
            raise ValueError("Result is not finite")
        return result
    raise ValueError(f"Unsupported expression: {ast.dump(node)}")


def run_repl() -> None:
    print("Extended Calculator — supports e, pi, tau and exp/ln/log/log2/log10/sqrt/pow.")
    print("Type 'quit' or 'exit' (or press Ctrl-D) to leave.")
    while True:
        try:
            line = input(">>> ").strip()
        except (EOFError, KeyboardInterrupt):
            print()
            break
        if not line:
            continue
        if line.lower() in ("quit", "exit"):
            break
        try:
            print(_format_result(evaluate(line)))
        except _HANDLED_ERRORS as exc:
            print(f"Error: {exc}")


def main(argv: list[str]) -> int:
    if len(argv) > 1:
        if argv[1] in ("-h", "--help"):
            print(__doc__)
            return 0
        expression = " ".join(argv[1:])
        try:
            print(_format_result(evaluate(expression)))
        except _HANDLED_ERRORS as exc:
            print(f"Error: {exc}", file=sys.stderr)
            return 1
        return 0
    run_repl()
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
