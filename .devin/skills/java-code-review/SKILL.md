---
name: java-code-review
description: Review Java source code for compile errors, logic, exceptions, style, duplication, security, and performance issues
argument-hint: "[file or directory]"
allowed-tools:
  - read
  - grep
  - glob
  - exec
---

Perform a code review of Java source code. If the user specifies a file or
directory, review that target. Otherwise, review all Java files in the
current project (use glob to find `**/*.java`, skipping `target/`, build
output, and generated code).

## Review Areas

Check the code for all of the following:

1. **Compile errors** — Anything that would fail to compile. When useful,
   verify with `./mvnw -q compile` (or `./mvnw -q test-compile` for tests).
2. **Logical errors** — Incorrect conditions, off-by-one errors, wrong
   operators, unreachable code, incorrect return values, integer overflow,
   `==` vs `equals()` on objects, edge cases that produce wrong results.
3. **Exception handling** — Catching `Exception`/`Throwable` broadly,
   swallowed exceptions, empty `catch` blocks, missing cleanup
   (try-with-resources / `finally`), uncaught exceptions that can crash the
   program (e.g. `StackOverflowError` from unbounded recursion,
   `NumberFormatException`, `NullPointerException`), wrong exception types
   thrown or caught.
4. **Style compliance** — Google Java Style per `AGENTS.md`: naming
   conventions, indentation, line length, import ordering (no wildcards),
   Javadoc on public API. If a linter config exists (Checkstyle, PMD,
   SpotBugs, Spotless), prefer its rules and run it if available.
5. **Code duplication** — Repeated logic that should be extracted into a
   method or shared helper; near-identical branches; copy-pasted blocks.
6. **Security vulnerabilities** — Evaluating untrusted input via
   `ScriptEngine`/reflection, unsafe deserialization (`ObjectInputStream`),
   SQL injection, command injection (`Runtime.exec`, `ProcessBuilder` with a
   shell), hardcoded secrets, path traversal, insecure randomness
   (`java.util.Random` for tokens), weak crypto, unbounded resource
   consumption (e.g. huge `BigInteger.pow`, unbounded loops or recursion on
   user input).
7. **Performance issues** — O(n²) loops that could be O(n), repeated work in
   loops, unnecessary copies of large structures, string concatenation in
   loops (use `StringBuilder`), `O(n)` `List.contains` where a `Set`/`Map`
   would work, boxing in hot paths, blocking calls in hot paths.

## Output Format

Report each finding as a numbered item with all four parts:

1. **Issue description** — What the problem is and why it matters (severity:
   critical / major / minor / style).
2. **File and line number** — Exact location, e.g. `Evaluator.java:51`.
3. **Recommended correction** — What should change and why.
4. **Suggested code change** — A minimal diff or code snippet showing the fix.

Example finding:

```markdown
### 1. Unbounded recursion can crash the program (major)
- **Location:** `Parser.java:88`
- **Issue:** `factor()` recurses once per unary operator; input such as
  `"-".repeat(100_000) + "1"` throws `StackOverflowError`, which callers
  don't handle.
- **Recommendation:** Bound the nesting depth and throw
  `IllegalArgumentException` when it is exceeded.
- **Suggested change:**
  ```java
  if (++nesting > MAX_NESTING) {
    throw new IllegalArgumentException("Expression too deeply nested");
  }
  ```
```

End the review with a brief summary: overall code quality, count of issues by
severity, and the top recommended actions.

## Constraints

- **Do not modify code.** Report findings only. Never run `edit`, `write`, or
  `notebook_edit` on source files, and never apply fixes — even when the fix
  is obvious. Only change code if the user explicitly asks you to afterwards.
- Do not invent issues to pad the report. If an area is clean, say so briefly.
- Verify suspected runtime behavior (crashes, wrong results) by actually
  running the code in a scratch context where practical (e.g. `jshell
  --class-path target/classes`), rather than guessing.
