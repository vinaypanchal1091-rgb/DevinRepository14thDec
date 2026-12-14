import math

import pytest

from extended_calculator import evaluate


class TestConstants:
    def test_e(self):
        assert evaluate("e") == pytest.approx(math.e)

    def test_pi(self):
        assert evaluate("pi") == pytest.approx(math.pi)

    def test_tau(self):
        assert evaluate("tau") == pytest.approx(math.tau)

    def test_rejects_unknown_name(self):
        with pytest.raises(ValueError):
            evaluate("x + 1")


class TestFunctions:
    def test_exp(self):
        assert evaluate("exp(2)") == pytest.approx(math.exp(2))

    def test_exp_zero(self):
        assert evaluate("exp(0)") == 1

    def test_ln_of_e(self):
        assert evaluate("ln(e)") == pytest.approx(1)

    def test_log_default_base(self):
        assert evaluate("log(100)") == pytest.approx(math.log(100))

    def test_log_with_base(self):
        assert evaluate("log(8, 2)") == pytest.approx(3)

    def test_log2(self):
        assert evaluate("log2(1024)") == pytest.approx(10)

    def test_log10(self):
        assert evaluate("log10(1000)") == pytest.approx(3)

    def test_sqrt(self):
        assert evaluate("sqrt(144)") == pytest.approx(12)

    def test_pow(self):
        assert evaluate("pow(2, 10)") == pytest.approx(1024)

    def test_wrong_arg_count(self):
        with pytest.raises(ValueError, match="Wrong number of arguments"):
            evaluate("exp(1, 2)")

    def test_keyword_args_rejected(self):
        with pytest.raises(ValueError, match="Keyword"):
            evaluate("log(x=2)")

    def test_log_of_negative(self):
        with pytest.raises(ValueError, match="domain"):
            evaluate("log(-1)")

    def test_sqrt_of_negative(self):
        with pytest.raises(ValueError, match="domain"):
            evaluate("sqrt(-1)")

    def test_log_of_zero(self):
        with pytest.raises(ValueError, match="domain"):
            evaluate("log(0)")

    def test_exp_overflow(self):
        with pytest.raises(OverflowError):
            evaluate("exp(10000)")


class TestComposition:
    def test_functions_with_arithmetic(self):
        assert evaluate("exp(1) + sqrt(9) * log10(1000)") == pytest.approx(
            math.e + 3 * 3
        )

    def test_power_of_e(self):
        assert evaluate("e ** 2") == pytest.approx(math.e**2)

    def test_unary_minus_on_call(self):
        assert evaluate("-exp(0)") == -1

    def test_nested_calls(self):
        assert evaluate("sqrt(sqrt(81))") == pytest.approx(3)

    def test_function_result_in_expression(self):
        assert evaluate("2 + 3 * sqrt(16)") == pytest.approx(14)

    def test_ln_exp_inverse(self):
        assert evaluate("ln(exp(5))") == pytest.approx(5)


class TestInheritedArithmetic:
    def test_basic_ops_still_work(self):
        assert evaluate("2 + 3 * 4") == 14
        assert evaluate("(10 - 4) / 2") == 3
        assert evaluate("7 % 3") == 1
        assert evaluate("-5 + 2") == -3


class TestSecurity:
    def test_rejects_arbitrary_call(self):
        with pytest.raises(ValueError):
            evaluate("os.system('id')")

    def test_rejects_import(self):
        with pytest.raises(ValueError):
            evaluate("__import__('os')")

    def test_rejects_attribute_access(self):
        with pytest.raises(ValueError):
            evaluate("math.sqrt(4)")

    def test_rejects_string_constant(self):
        with pytest.raises(ValueError):
            evaluate("'abc'")

    def test_rejects_bool(self):
        with pytest.raises(ValueError):
            evaluate("True + 1")

    def test_rejects_lambda(self):
        with pytest.raises(ValueError):
            evaluate("(lambda x: x)(1)")


class TestGuards:
    def test_non_finite_literal(self):
        with pytest.raises(ValueError, match="Non-finite"):
            evaluate("1e999")

    def test_exponent_bomb_blocked(self):
        with pytest.raises(ValueError, match="Exponent too large"):
            evaluate("9 ** 9 ** 9")

    def test_exponent_bomb_via_huge_base_blocked(self):
        with pytest.raises(ValueError, match="too large"):
            evaluate("(9 ** 9999) ** 9999")

    def test_reasonable_power_allowed(self):
        assert evaluate("10 ** 100") == 10**100

    def test_deep_expression_raises_valueerror_not_crash(self):
        with pytest.raises(ValueError, match="deeply nested"):
            evaluate("1+" * 3000 + "1")

    def test_invalid_syntax(self):
        with pytest.raises(ValueError, match="Invalid expression"):
            evaluate("2 +")

    def test_empty_expression(self):
        with pytest.raises(ValueError):
            evaluate("")

    def test_division_by_zero(self):
        with pytest.raises(ZeroDivisionError):
            evaluate("1 / 0")
