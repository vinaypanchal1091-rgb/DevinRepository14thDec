package com.example.calculator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.util.Locale;
import java.util.function.Function;

/** Command-line front end shared by the calculators. */
final class CalculatorCli {

  private final Function<String, Number> evaluator;
  private final String banner;
  private final String help;

  /**
   * Creates a CLI.
   *
   * @param evaluator evaluates an expression
   * @param banner first line printed in interactive mode
   * @param help usage text printed for {@code -h}/{@code --help}, or
   *     {@code null} if help is not supported
   */
  CalculatorCli(Function<String, Number> evaluator, String banner, String help) {
    this.evaluator = evaluator;
    this.banner = banner;
    this.help = help;
  }

  /**
   * Evaluates the expression given in {@code args}, or starts an interactive
   * session if {@code args} is empty.
   *
   * @return the process exit code
   */
  int run(String[] args, Reader in, PrintStream out, PrintStream err) {
    if (args.length > 0) {
      if (help != null && (args[0].equals("-h") || args[0].equals("--help"))) {
        out.println(help);
        return 0;
      }
      try {
        out.println(ResultFormatter.format(evaluator.apply(String.join(" ", args))));
      } catch (IllegalArgumentException | ArithmeticException exc) {
        err.println("Error: " + exc.getMessage());
        return 1;
      }
      return 0;
    }
    try {
      runRepl(new BufferedReader(in), out);
    } catch (IOException exc) {
      err.println("Error: " + exc.getMessage());
      return 1;
    }
    return 0;
  }

  private void runRepl(BufferedReader in, PrintStream out) throws IOException {
    out.println(banner);
    out.println("Type 'quit' or 'exit' (or press Ctrl-D) to leave.");
    while (true) {
      out.print(">>> ");
      out.flush();
      String line = in.readLine();
      if (line == null) {
        out.println();
        return;
      }
      line = line.strip();
      if (line.isEmpty()) {
        continue;
      }
      String command = line.toLowerCase(Locale.ROOT);
      if (command.equals("quit") || command.equals("exit")) {
        return;
      }
      try {
        out.println(ResultFormatter.format(evaluator.apply(line)));
      } catch (IllegalArgumentException | ArithmeticException exc) {
        out.println("Error: " + exc.getMessage());
      }
    }
  }
}
