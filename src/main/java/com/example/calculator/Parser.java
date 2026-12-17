package com.example.calculator;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Recursive-descent parser for arithmetic expressions.
 *
 * <p>Grammar (operator precedence and associativity follow Python):
 *
 * <pre>
 * expression := term (('+' | '-') term)*
 * term       := factor (('*' | '/' | '//' | '%') factor)*
 * factor     := ('+' | '-') factor | power
 * power      := primary ['**' factor]
 * primary    := NUMBER | STRING | NAME ['(' arguments ')'] | '(' expression ')'
 * arguments  := [argument (',' argument)* [',']]
 * argument   := [NAME '='] expression
 * </pre>
 */
final class Parser {

  private static final int MAX_NESTING = 1_000;

  private final String source;
  private final List<Token> tokens;
  private int position;
  private int nesting;

  private Parser(String source) {
    this.source = source;
    this.tokens = tokenize(source);
  }

  /**
   * Parses an expression into a syntax tree.
   *
   * @throws IllegalArgumentException if the expression is not valid
   */
  static Node parse(String expression) {
    Parser parser = new Parser(expression);
    Node node = parser.expression();
    if (parser.peek().type() != TokenType.END) {
      throw parser.invalid();
    }
    return node;
  }

  private Node expression() {
    Node node = term();
    while (true) {
      if (accept("+")) {
        node = new Node.BinaryOp(Node.BinaryOperator.ADD, node, term());
      } else if (accept("-")) {
        node = new Node.BinaryOp(Node.BinaryOperator.SUB, node, term());
      } else {
        return node;
      }
    }
  }

  private Node term() {
    Node node = factor();
    while (true) {
      Node.BinaryOperator op;
      if (accept("*")) {
        op = Node.BinaryOperator.MUL;
      } else if (accept("/")) {
        op = Node.BinaryOperator.DIV;
      } else if (accept("//")) {
        op = Node.BinaryOperator.FLOOR_DIV;
      } else if (accept("%")) {
        op = Node.BinaryOperator.MOD;
      } else {
        return node;
      }
      node = new Node.BinaryOp(op, node, factor());
    }
  }

  private Node factor() {
    enter();
    try {
      if (accept("+")) {
        return new Node.UnaryOp(Node.UnaryOperator.PLUS, factor());
      }
      if (accept("-")) {
        return new Node.UnaryOp(Node.UnaryOperator.MINUS, factor());
      }
      return power();
    } finally {
      nesting--;
    }
  }

  private Node power() {
    Node base = primary();
    if (accept("**")) {
      return new Node.BinaryOp(Node.BinaryOperator.POW, base, factor());
    }
    return base;
  }

  private Node primary() {
    Token token = next();
    switch (token.type()) {
      case INTEGER:
        return new Node.Constant(new BigInteger(token.text()));
      case FLOAT:
        return new Node.Constant(Double.parseDouble(token.text()));
      case STRING:
        return new Node.Constant(token.text());
      case NAME:
        if (accept("(")) {
          return call(token.text());
        }
        return new Node.Name(token.text());
      case SYMBOL:
        if (token.text().equals("(")) {
          enter();
          try {
            Node node = expression();
            expect(")");
            return node;
          } finally {
            nesting--;
          }
        }
        throw invalid();
      default:
        throw invalid();
    }
  }

  private Node call(String name) {
    List<Node> args = new ArrayList<>();
    boolean hasKeywords = false;
    while (!accept(")")) {
      Token token = peek();
      if (token.type() == TokenType.NAME && peekAhead(1).text().equals("=")) {
        position += 2;
        hasKeywords = true;
        expression();
      } else if (hasKeywords) {
        throw invalid();
      } else {
        args.add(expression());
      }
      if (!accept(",")) {
        expect(")");
        break;
      }
    }
    return new Node.Call(name, List.copyOf(args), hasKeywords);
  }

  private void enter() {
    if (++nesting > MAX_NESTING) {
      throw new IllegalArgumentException("Expression too deeply nested");
    }
  }

  private Token peek() {
    return tokens.get(position);
  }

  private Token peekAhead(int offset) {
    return tokens.get(Math.min(position + offset, tokens.size() - 1));
  }

  private Token next() {
    Token token = peek();
    if (token.type() != TokenType.END) {
      position++;
    }
    return token;
  }

  private boolean accept(String symbol) {
    Token token = peek();
    if (token.type() == TokenType.SYMBOL && token.text().equals(symbol)) {
      position++;
      return true;
    }
    return false;
  }

  private void expect(String symbol) {
    if (!accept(symbol)) {
      throw invalid();
    }
  }

  private IllegalArgumentException invalid() {
    return invalidExpression(source);
  }

  private static IllegalArgumentException invalidExpression(String source) {
    return new IllegalArgumentException(
        "Invalid expression: " + ResultFormatter.quote(source));
  }

  private static List<Token> tokenize(String source) {
    List<Token> tokens = new ArrayList<>();
    int i = 0;
    int length = source.length();
    while (i < length) {
      char c = source.charAt(i);
      if (Character.isWhitespace(c)) {
        i++;
      } else if (isDigit(c) || (c == '.' && i + 1 < length && isDigit(source.charAt(i + 1)))) {
        i = readNumber(source, i, tokens);
      } else if (Character.isLetter(c) || c == '_') {
        int start = i;
        while (i < length
            && (Character.isLetterOrDigit(source.charAt(i)) || source.charAt(i) == '_')) {
          i++;
        }
        tokens.add(new Token(TokenType.NAME, source.substring(start, i)));
      } else if (c == '\'' || c == '"') {
        int end = source.indexOf(c, i + 1);
        if (end < 0) {
          throw invalidExpression(source);
        }
        tokens.add(new Token(TokenType.STRING, source.substring(i + 1, end)));
        i = end + 1;
      } else if ((c == '*' || c == '/') && i + 1 < length && source.charAt(i + 1) == c) {
        tokens.add(new Token(TokenType.SYMBOL, source.substring(i, i + 2)));
        i += 2;
      } else if ("+-*/%(),=".indexOf(c) >= 0) {
        tokens.add(new Token(TokenType.SYMBOL, String.valueOf(c)));
        i++;
      } else {
        throw invalidExpression(source);
      }
    }
    tokens.add(new Token(TokenType.END, ""));
    return tokens;
  }

  private static int readNumber(String source, int start, List<Token> tokens) {
    int length = source.length();
    int i = start;
    boolean isFloat = false;
    while (i < length && isDigit(source.charAt(i))) {
      i++;
    }
    if (i < length && source.charAt(i) == '.') {
      isFloat = true;
      i++;
      while (i < length && isDigit(source.charAt(i))) {
        i++;
      }
    }
    if (i < length && (source.charAt(i) == 'e' || source.charAt(i) == 'E')) {
      int exponent = i + 1;
      if (exponent < length && (source.charAt(exponent) == '+' || source.charAt(exponent) == '-')) {
        exponent++;
      }
      if (exponent < length && isDigit(source.charAt(exponent))) {
        isFloat = true;
        i = exponent;
        while (i < length && isDigit(source.charAt(i))) {
          i++;
        }
      }
    }
    if (i < length && (Character.isLetterOrDigit(source.charAt(i)) || source.charAt(i) == '_')) {
      throw invalidExpression(source);
    }
    String text = source.substring(start, i);
    tokens.add(new Token(isFloat ? TokenType.FLOAT : TokenType.INTEGER, text));
    return i;
  }

  private static boolean isDigit(char c) {
    return c >= '0' && c <= '9';
  }

  private enum TokenType {
    INTEGER, FLOAT, STRING, NAME, SYMBOL, END
  }

  private record Token(TokenType type, String text) {}
}
