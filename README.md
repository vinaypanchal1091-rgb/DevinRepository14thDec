# Simple Calculator

A simple calculator app written in Python (standard library only).

Supports addition, subtraction, multiplication, division, floor division,
modulo, exponentiation, parentheses, and unary `+`/`-`. Expressions are
evaluated safely via Python's `ast` module — no `eval()` is used.

## Requirements

- Python 3.8+

## Usage

Interactive mode:

```bash
python3 calculator.py
```

```
>>> 2 + 3 * 4
14
>>> (10 - 4) / 2
3
>>> quit
```

Evaluate a single expression:

```bash
python3 calculator.py "2 + 3 * 4"
# 14
```

## Running tests

```bash
python3 -m unittest test_calculator -v
```
