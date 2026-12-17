package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class CalculatorCliTest {

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();
  private final ByteArrayOutputStream err = new ByteArrayOutputStream();

  private int run(CalculatorCli cli, String input, String... args) {
    return cli.run(args, new StringReader(input),
        new PrintStream(out, true, StandardCharsets.UTF_8),
        new PrintStream(err, true, StandardCharsets.UTF_8));
  }

  private static CalculatorCli extendedCli() {
    return new CalculatorCli(ExtendedCalculator::evaluate, "banner", "usage text");
  }

  @Test
  void evaluatesArgumentsJoinedBySpaces() {
    assertEquals(0, run(extendedCli(), "", "2", "+", "3", "*", "4"));
    assertEquals("14", out.toString(StandardCharsets.UTF_8).strip());
  }

  @Test
  void reportsErrorsOnStderr() {
    assertEquals(1, run(extendedCli(), "", "1 / 0"));
    assertEquals("Error: division by zero", err.toString(StandardCharsets.UTF_8).strip());
  }

  @Test
  void printsHelpWhenSupported() {
    assertEquals(0, run(extendedCli(), "", "--help"));
    assertEquals("usage text", out.toString(StandardCharsets.UTF_8).strip());
  }

  @Test
  void replEvaluatesLinesUntilQuit() {
    assertEquals(0, run(extendedCli(), "2 + 3\n\nsqrt(-1)\nquit\n9 * 9\n"));
    String output = out.toString(StandardCharsets.UTF_8);
    assertTrue(output.startsWith("banner"));
    assertTrue(output.contains(">>> 5"));
    assertTrue(output.contains("Error: math domain error"));
    assertTrue(!output.contains("81"));
  }

  @Test
  void replStopsAtEndOfInput() {
    assertEquals(0, run(extendedCli(), "(10 - 4) / 2"));
    assertTrue(out.toString(StandardCharsets.UTF_8).contains(">>> 3"));
  }
}
