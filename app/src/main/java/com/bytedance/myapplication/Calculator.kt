package com.bytedance.myapplication

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 简易计算器核心逻辑。
 *
 * 不依赖任何 Android 组件，方便直接写单元测试。
 * 采用「即时计算」方式：每按下一次运算符，就先结算上一步结果。
 */
class Calculator {

    /** 当前显示内容，仅供读取 */
    var display: String = ZERO
        private set

    /** 上一次结算后的累计值 */
    private var accumulator: BigDecimal = BigDecimal.ZERO

    /** 待执行的运算符：+ - * / */
    private var pendingOperator: Char? = null

    /** 是否正在等待输入新的操作数（刚按完运算符或等号） */
    private var waitingForOperand = true

    /** 是否处于错误状态（例如除以 0） */
    private var hasError = false

    /** 输入一个数字字符，非 0-9 的字符会被忽略 */
    fun inputDigit(digit: Char) {
        if (digit < '0' || digit > '9') return
        if (hasError) reset()

        when {
            waitingForOperand -> {
                display = digit.toString()
                waitingForOperand = false
            }
            display == ZERO -> display = digit.toString()
            display == "-$ZERO" -> display = "-$digit"
            digitCount(display) < MAX_DIGITS -> display += digit
        }
    }

    /** 输入小数点，重复输入会被忽略 */
    fun inputDot() {
        if (hasError) reset()
        when {
            waitingForOperand -> {
                display = "$ZERO."
                waitingForOperand = false
            }
            !display.contains(".") -> display += "."
        }
    }

    /** 输入运算符，支持 + - * /（也接受 × ÷ 与全角符号） */
    fun inputOperator(operator: Char) {
        if (hasError) return
        val op = normalize(operator) ?: return

        if (pendingOperator != null && !waitingForOperand) {
            if (!calculate(currentValue())) return
        } else {
            accumulator = currentValue()
        }
        pendingOperator = op
        waitingForOperand = true
    }

    /** 按下等号，结算当前表达式 */
    fun equalsPressed() {
        if (hasError || pendingOperator == null) return
        if (!calculate(currentValue())) return
        pendingOperator = null
        waitingForOperand = true
    }

    /** 后退一格 */
    fun backspace() {
        if (hasError) {
            reset()
            return
        }
        if (waitingForOperand) return
        display = when {
            display.length <= 1 -> ZERO
            display.length == 2 && display.startsWith("-") -> "-$ZERO"
            else -> display.substring(0, display.length - 1)
        }
    }

    /** 正负号切换 */
    fun toggleSign() {
        if (hasError) return
        if (waitingForOperand) {
            display = "-$ZERO"
            waitingForOperand = false
            return
        }
        display = if (display.startsWith("-")) display.substring(1) else "-$display"
    }

    /** 全部清零 */
    fun clear() {
        reset()
    }

    // ---------------------------------------------------------------- 内部实现

    /** 结算 accumulator 与 value，失败（除以 0）时返回 false */
    private fun calculate(value: BigDecimal): Boolean {
        val op = pendingOperator ?: return true
        val result = when (op) {
            '+' -> accumulator.add(value)
            '-' -> accumulator.subtract(value)
            '*' -> accumulator.multiply(value)
            '/' -> {
                if (value.compareTo(BigDecimal.ZERO) == 0) {
                    showError()
                    return false
                }
                accumulator.divide(value, DIVISION_SCALE, RoundingMode.HALF_UP)
            }
            else -> return true
        }
        accumulator = result
        display = format(result)
        return true
    }

    /** 把显示内容解析成数值，异常输入按 0 处理 */
    private fun currentValue(): BigDecimal {
        val text = when {
            display.isEmpty() || display == "-" || display == "错误" -> ZERO
            display.endsWith(".") -> display.substring(0, display.length - 1)
            else -> display
        }
        return try {
            BigDecimal(text)
        } catch (e: NumberFormatException) {
            BigDecimal.ZERO
        }
    }

    /** 去掉多余的尾随 0，避免出现 3.0 这类结果 */
    private fun format(value: BigDecimal): String {
        val rounded = value.setScale(DISPLAY_SCALE, RoundingMode.HALF_UP).stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) ZERO else rounded.toPlainString()
    }

    private fun normalize(operator: Char): Char? = when (operator) {
        '+', '-', '*', '/' -> operator
        '×', 'x', 'X' -> '*'
        '÷' -> '/'
        else -> null
    }

    private fun digitCount(text: String): Int {
        var count = 0
        for (c in text) {
            if (c >= '0' && c <= '9') count++
        }
        return count
    }

    private fun showError() {
        display = ERROR
        accumulator = BigDecimal.ZERO
        pendingOperator = null
        waitingForOperand = true
        hasError = true
    }

    private fun reset() {
        display = ZERO
        accumulator = BigDecimal.ZERO
        pendingOperator = null
        waitingForOperand = true
        hasError = false
    }

    companion object {
        private const val ZERO = "0"
        private const val ERROR = "错误"

        /** 最多输入的数字位数，避免无限增长 */
        private const val MAX_DIGITS = 15

        /** 除法与最终显示保留的小数位数 */
        private const val DIVISION_SCALE = 10
        private const val DISPLAY_SCALE = 10
    }
}