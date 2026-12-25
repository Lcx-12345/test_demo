package com.bytedance.myapplication

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * [Calculator] 的单元测试，覆盖基本四则运算与常见边界情况。
 */
class CalculatorTest {

    @Test
    fun initialState_isZero() {
        assertEquals("0", Calculator().display)
    }

    @Test
    fun add_isCorrect() {
        val calculator = Calculator()
        calculator.inputDigit('1')
        calculator.inputOperator('+')
        calculator.inputDigit('2')
        calculator.equalsPressed()
        assertEquals("3", calculator.display)
    }

    @Test
    fun decimalAdd_hasNoFloatError() {
        val calculator = Calculator()
        calculator.inputDigit('0')
        calculator.inputDot()
        calculator.inputDigit('1')
        calculator.inputOperator('+')
        calculator.inputDigit('0')
        calculator.inputDot()
        calculator.inputDigit('2')
        calculator.equalsPressed()
        assertEquals("0.3", calculator.display)
    }

    @Test
    fun divide_isCorrect() {
        val calculator = Calculator()
        calculator.inputDigit('1')
        calculator.inputDigit('2')
        calculator.inputOperator('/')
        calculator.inputDigit('4')
        calculator.equalsPressed()
        assertEquals("3", calculator.display)
    }

    @Test
    fun chainedOperator_calculatesImmediately() {
        val calculator = Calculator()
        calculator.inputDigit('2')
        calculator.inputOperator('+')
        calculator.inputDigit('3')
        calculator.inputOperator('*')
        calculator.inputDigit('4')
        calculator.equalsPressed()
        // 即时结算：(2 + 3) * 4
        assertEquals("20", calculator.display)
    }

    @Test
    fun subtract_givesNegativeResult() {
        val calculator = Calculator()
        calculator.inputDigit('3')
        calculator.inputOperator('-')
        calculator.inputDigit('7')
        calculator.equalsPressed()
        assertEquals("-4", calculator.display)
    }

    @Test
    fun divideByZero_showsErrorAndRecovers() {
        val calculator = Calculator()
        calculator.inputDigit('8')
        calculator.inputOperator('/')
        calculator.inputDigit('0')
        calculator.equalsPressed()
        assertEquals("错误", calculator.display)

        calculator.inputDigit('7')
        assertEquals("7", calculator.display)
    }

    @Test
    fun backspace_removesLastCharacter() {
        val calculator = Calculator()
        calculator.inputDigit('1')
        calculator.inputDigit('2')
        calculator.inputDigit('3')
        calculator.backspace()
        assertEquals("12", calculator.display)
        calculator.backspace()
        calculator.backspace()
        assertEquals("0", calculator.display)
    }

    @Test
    fun dot_canOnlyAppearOnce() {
        val calculator = Calculator()
        calculator.inputDigit('1')
        calculator.inputDot()
        calculator.inputDigit('5')
        calculator.inputDot()
        assertEquals("1.5", calculator.display)
    }

    @Test
    fun dotFirst_startsWithZero() {
        val calculator = Calculator()
        calculator.inputDot()
        calculator.inputDigit('5')
        assertEquals("0.5", calculator.display)
    }

    @Test
    fun toggleSign_negatesPendingOperand() {
        val calculator = Calculator()
        calculator.inputDigit('5')
        calculator.inputOperator('+')
        calculator.toggleSign()
        calculator.inputDigit('3')
        calculator.equalsPressed()
        assertEquals("2", calculator.display)
    }

    @Test
    fun clear_resetsEverything() {
        val calculator = Calculator()
        calculator.inputDigit('9')
        calculator.inputOperator('+')
        calculator.inputDigit('1')
        calculator.clear()
        assertEquals("0", calculator.display)

        calculator.inputDigit('2')
        calculator.equalsPressed()
        assertEquals("2", calculator.display)
    }

    @Test
    fun input_isLimitedToMaxDigits() {
        val calculator = Calculator()
        for (i in 1..20) {
            calculator.inputDigit('9')
        }
        assertEquals("999999999999999", calculator.display)
    }

    @Test
    fun longDivision_isRoundedToTenDecimals() {
        val calculator = Calculator()
        calculator.inputDigit('1')
        calculator.inputOperator('/')
        calculator.inputDigit('3')
        calculator.equalsPressed()
        assertEquals("0.3333333333", calculator.display)
    }
}