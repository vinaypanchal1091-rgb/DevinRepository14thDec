# AGENTS.md

Rules for all coding work in this repository.

## Rules

1. **Follow standard Java coding conventions** (Google Java Style) —
   `UpperCamelCase` types, `lowerCamelCase` methods/fields,
   `UPPER_SNAKE_CASE` constants, 2-space indentation, ≤100 char lines, no
   wildcard imports, Javadoc on public types and methods.
2. **Use precise types** — declare explicit parameter and return types on
   public methods; avoid raw types and unchecked casts; keep classes and
   members as narrowly visible as possible.
3. **Use JUnit 5 for unit testing** — put tests under `src/test/java` in
   classes named `*Test`; run them with `./mvnw test`.
4. **Add exception handling** — catch specific exceptions, never catch
   `Exception`/`Throwable` broadly; don't swallow errors silently; handle
   expected failure modes (bad input, I/O, deep nesting, domain errors).
5. **Avoid hardcoded credentials** — no API keys, passwords, or tokens in
   source; read secrets from environment variables or a secrets manager.
6. **Run tests before completing a task** — execute the test suite and
   confirm it passes before considering any change done.

## Project commands

```bash
# Build, run tests and package target/calculator.jar
./mvnw package

# Run the test suite only
./mvnw test

# Run the calculators
java -jar target/calculator.jar "2 + 3 * 4"
java -cp target/calculator.jar com.example.calculator.ExtendedCalculator "exp(2) * e"
```
