#!/usr/bin/env python3
"""A simple calculator app.

Usage:
    python3 calculator.py              # interactive mode
    python3 calculator.py "2 + 3 * 4"  # evaluate a single expression
"""

import ast
import operator
import sys

_BINARY_OPERATORS = {
    ast.Add: operator.add,
    ast.Sub: operator.sub,
    ast.Mult: operator.mul,
    ast.Div: operator.truediv,
    ast.FloorDiv: operator.floordiv,
    ast.Mod: operator.mod,
    ast.Pow: operator.pow,
}

_UNARY_OPERATORS = {
    ast.UAdd: operator.pos,
    ast.USub: operator.neg,
}


def evaluate(expression):
    """Evaluate an arithmetic expression string and return the result.

    Supports +, -, *, /, //, %, **, parentheses and unary +/-.
    Raises ValueError for invalid or unsupported expressions.
    """
    try:
        tree = ast.parse(expression, mode="eval")
    except SyntaxError as exc:
        raise ValueError(f"Invalid expression: {expression!r}") from exc
    return _eval_node(tree.body)


def _eval_node(node):
    if isinstance(node, ast.Constant):
        if isinstance(node.value, bool) or not isinstance(node.value, (int, float)):
            raise ValueError(f"Unsupported value: {node.value!r}")
        return node.value
    if isinstance(node, ast.BinOp):
        op = _BINARY_OPERATORS.get(type(node.op))
        if op is None:
            raise ValueError(f"Unsupported operator: {ast.dump(node.op)}")
        return op(_eval_node(node.left), _eval_node(node.right))
    if isinstance(node, ast.UnaryOp):
        op = _UNARY_OPERATORS.get(type(node.op))
        if op is None:
            raise ValueError(f"Unsupported operator: {ast.dump(node.op)}")
        return op(_eval_node(node.operand))
    raise ValueError(f"Unsupported expression: {ast.dump(node)}")


def _format_result(value):
    if isinstance(value, float) and value.is_integer():
        return str(int(value))
    return str(value)


def run_repl():
    print("Simple Calculator — type an expression and press Enter.")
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
        except (ValueError, ZeroDivisionError, OverflowError) as exc:
            print(f"Error: {exc}")


def main(argv):
    if len(argv) > 1:
        expression = " ".join(argv[1:])
        try:
            print(_format_result(evaluate(expression)))
        except (ValueError, ZeroDivisionError, OverflowError) as exc:
            print(f"Error: {exc}", file=sys.stderr)
            return 1
        return 0
    run_repl()
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
