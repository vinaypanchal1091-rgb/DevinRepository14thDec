# Simple Calculator

A simple calculator app written in Java (standard library only at runtime).

Supports addition, subtraction, multiplication, division, floor division,
modulo, exponentiation, parentheses, and unary `+`/`-`. Expressions are parsed
by a small recursive-descent parser and evaluated safely — no scripting engine
or reflection is used. Integers have arbitrary precision (`10 ** 100` is
exact); `/` always returns a floating point result.

An extended calculator adds the constants `e`, `pi`, `tau` and the functions
`exp`, `ln`, `log` (optional base), `log2`, `log10`, `sqrt` and `pow`.

## Requirements

- Java 17+
- Maven is optional: the bundled wrapper (`./mvnw`) downloads it on first use.

## Build

```bash
./mvnw package
```

This runs the tests and produces `target/calculator.jar`.

## Usage

Interactive mode:

```bash
java -jar target/calculator.jar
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
java -jar target/calculator.jar "2 + 3 * 4"
# 14
```

Extended calculator:

```bash
java -cp target/calculator.jar com.example.calculator.ExtendedCalculator "exp(1) + sqrt(9)"
# 5.718281828459045
```

## Running tests

```bash
./mvnw test
```

## Project layout

```
src/main/java/com/example/calculator/
  Calculator.java          basic calculator (CLI entry point and evaluate())
  ExtendedCalculator.java  adds constants and math functions
  Parser.java, Node.java   tokenizer, parser and syntax tree
  Evaluator.java           safe tree evaluation with depth/exponent guards
  Arithmetic.java          integer/float arithmetic semantics
  ResultFormatter.java     result formatting
  CalculatorCli.java       shared command-line / REPL handling
src/test/java/com/example/calculator/  JUnit 5 tests
```
