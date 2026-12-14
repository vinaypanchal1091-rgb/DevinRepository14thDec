---
name: python-code-review
description: Review Python source code for syntax, logic, exceptions, PEP 8, duplication, security, and performance issues
argument-hint: "[file or directory]"
allowed-tools:
  - read
  - grep
  - glob
  - exec
---

Perform a code review of Python source code. If the user specifies a file or
directory, review that target. Otherwise, review all Python files in the
current project (use glob to find `**/*.py`, skipping virtualenvs, caches, and
generated code).

## Review Areas

Check the code for all of the following:

1. **Syntax errors** — Anything that would fail to compile or parse. When
   useful, verify with `python3 -m py_compile <file>`.
2. **Logical errors** — Incorrect conditions, off-by-one errors, wrong
   operators, unreachable code, incorrect return values, edge cases that
   produce wrong results.
3. **Exception handling** — Bare `except:`, overly broad `except Exception`,
   swallowed exceptions, missing cleanup (`try/finally` or context managers),
   uncaught exceptions that can crash the program (e.g. `RecursionError`,
   `KeyError`), wrong exception types raised or caught.
4. **PEP 8 compliance** — Naming conventions, indentation, line length (≤79/88
   per project convention), import ordering, whitespace, docstring style
   (PEP 257). If a linter config exists in the project (`ruff`, `flake8`,
   `pylint`, `pyproject.toml`), prefer its rules and run it if available.
5. **Code duplication** — Repeated logic that should be extracted into a
   function or shared helper; near-identical branches; copy-pasted blocks.
6. **Security vulnerabilities** — `eval`/`exec` on untrusted input, unsafe
   deserialization (`pickle`, `yaml.load`), SQL injection, command injection
   (`os.system`, `subprocess` with `shell=True`), hardcoded secrets, path
   traversal, insecure randomness (`random` for tokens), weak crypto,
   unbounded resource consumption (e.g. huge exponentiation, unbounded loops
   or recursion on user input).
7. **Performance issues** — O(n²) loops that could be O(n), repeated work in
   loops, unnecessary copies of large structures, string concatenation in
   loops, `O(n)` membership tests on lists where a `set`/`dict` would work,
   unbounded recursion, blocking calls in hot paths.

## Output Format

Report each finding as a numbered item with all four parts:

1. **Issue description** — What the problem is and why it matters (severity:
   critical / major / minor / style).
2. **File and line number** — Exact location, e.g. `calculator.py:51`.
3. **Recommended correction** — What should change and why.
4. **Suggested code change** — A minimal diff or code snippet showing the fix.

Example finding:

```markdown
### 1. Uncaught RecursionError can crash the program (major)
- **Location:** `calculator.py:51`
- **Issue:** `_eval_node` recurses per AST node; deep expressions like
  `"1+" * 2000 + "1"` exceed the recursion limit and `RecursionError` is not
  caught by callers.
- **Recommendation:** Catch `RecursionError` alongside the other handled
  exceptions, or add an explicit depth limit in `_eval_node`.
- **Suggested change:**
  ```python
  except (ValueError, ZeroDivisionError, OverflowError, RecursionError) as exc:
      print(f"Error: {exc}")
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
  running the code in a scratch context where practical, rather than guessing.
