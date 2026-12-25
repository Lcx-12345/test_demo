package com.bytedance.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * 简易计算器界面：按钮事件统一交给 [Calculator] 处理，这里只负责刷新显示。
 */
class MainActivity : AppCompatActivity() {

    private val calculator = Calculator()

    private lateinit var displayView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        displayView = findViewById(R.id.tvDisplay)

        val buttonIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide,
            R.id.btnEquals, R.id.btnClear, R.id.btnBackspace, R.id.btnSign
        )
        for (id in buttonIds) {
            findViewById<Button>(id).setOnClickListener { view -> onButtonClick(view.id) }
        }
    }

    private fun onButtonClick(id: Int) {
        when (id) {
            R.id.btn0 -> calculator.inputDigit('0')
            R.id.btn1 -> calculator.inputDigit('1')
            R.id.btn2 -> calculator.inputDigit('2')
            R.id.btn3 -> calculator.inputDigit('3')
            R.id.btn4 -> calculator.inputDigit('4')
            R.id.btn5 -> calculator.inputDigit('5')
            R.id.btn6 -> calculator.inputDigit('6')
            R.id.btn7 -> calculator.inputDigit('7')
            R.id.btn8 -> calculator.inputDigit('8')
            R.id.btn9 -> calculator.inputDigit('9')
            R.id.btnDot -> calculator.inputDot()
            R.id.btnPlus -> calculator.inputOperator('+')
            R.id.btnMinus -> calculator.inputOperator('-')
            R.id.btnMultiply -> calculator.inputOperator('*')
            R.id.btnDivide -> calculator.inputOperator('/')
            R.id.btnEquals -> calculator.equalsPressed()
            R.id.btnClear -> calculator.clear()
            R.id.btnBackspace -> calculator.backspace()
            R.id.btnSign -> calculator.toggleSign()
        }
        displayView.text = calculator.display
    }
}