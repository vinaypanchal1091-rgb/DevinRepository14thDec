# AGENTS.md

Rules for all coding work in this repository.

## Rules

1. **Follow Python PEP 8 coding standards** — naming conventions, 4-space
   indentation, ≤79 char lines, ordered imports, PEP 257 docstrings.
2. **Use type hints for functions** — annotate all parameters and return
   types on public functions (e.g. `def evaluate(expression: str) -> float:`).
3. **Use pytest for unit testing** — write tests with pytest in files named
   `test_*.py`; run them with `.venv/bin/python -m pytest`.
4. **Add exception handling** — catch specific exceptions, never bare
   `except:`; don't swallow errors silently; handle expected failure modes
   (bad input, I/O, recursion, domain errors).
5. **Avoid hardcoded credentials** — no API keys, passwords, or tokens in
   source; read secrets from environment variables or a secrets manager.
6. **Run tests before completing a task** — execute the test suite and
   confirm it passes before considering any change done.

## Project commands

```bash
# Run the existing unittest suite (pre-dates the pytest rule)
python3 -m unittest test_calculator -v

# Run pytest (preferred for new tests; pytest lives in .venv)
.venv/bin/python -m pytest

# First-time setup: python3 -m venv .venv && .venv/bin/pip install pytest
```
