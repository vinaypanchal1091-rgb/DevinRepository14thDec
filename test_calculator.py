import unittest

from calculator import evaluate


class TestEvaluate(unittest.TestCase):
    def test_addition(self):
        self.assertEqual(evaluate("2 + 3"), 5)

    def test_subtraction(self):
        self.assertEqual(evaluate("10 - 4"), 6)

    def test_multiplication(self):
        self.assertEqual(evaluate("6 * 7"), 42)

    def test_division(self):
        self.assertEqual(evaluate("8 / 2"), 4)

    def test_floor_division(self):
        self.assertEqual(evaluate("7 // 2"), 3)

    def test_modulo(self):
        self.assertEqual(evaluate("7 % 2"), 1)

    def test_power(self):
        self.assertEqual(evaluate("2 ** 10"), 1024)

    def test_operator_precedence(self):
        self.assertEqual(evaluate("2 + 3 * 4"), 14)

    def test_parentheses(self):
        self.assertEqual(evaluate("(2 + 3) * 4"), 20)

    def test_unary_minus(self):
        self.assertEqual(evaluate("-5 + 2"), -3)

    def test_unary_plus(self):
        self.assertEqual(evaluate("+5"), 5)

    def test_floats(self):
        self.assertAlmostEqual(evaluate("0.1 + 0.2"), 0.3)

    def test_nested_expression(self):
        self.assertEqual(evaluate("((1 + 2) * (3 + 4)) / 7"), 3)

    def test_division_by_zero(self):
        with self.assertRaises(ZeroDivisionError):
            evaluate("1 / 0")

    def test_invalid_syntax(self):
        with self.assertRaises(ValueError):
            evaluate("2 +")

    def test_empty_expression(self):
        with self.assertRaises(ValueError):
            evaluate("")

    def test_rejects_names(self):
        with self.assertRaises(ValueError):
            evaluate("x + 1")

    def test_rejects_function_calls(self):
        with self.assertRaises(ValueError):
            evaluate("__import__('os').system('echo hi')")

    def test_rejects_strings(self):
        with self.assertRaises(ValueError):
            evaluate("'abc'")

    def test_rejects_booleans(self):
        with self.assertRaises(ValueError):
            evaluate("True + 1")


if __name__ == "__main__":
    unittest.main()
