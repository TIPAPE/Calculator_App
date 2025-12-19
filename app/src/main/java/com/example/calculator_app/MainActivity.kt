package com.example.calculator_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                CalculatorApp()
            }
        }
    }
}

@Composable
fun CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFF9500),
            background = Color(0xFF1E1E1E),
            surface = Color(0xFF333333)
        ),
        content = content
    )
}

@Composable
fun CalculatorApp() {
    var currentInput by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }
    var firstValue by remember { mutableDoubleStateOf(0.0) }
    var isNewOperation by remember { mutableStateOf(true) }
    var lastOperator by remember { mutableStateOf("") }
    var lastValue by remember { mutableDoubleStateOf(0.0) }
    var shouldResetDisplay by remember { mutableStateOf(false) }
    var displayText by remember { mutableStateOf("0") }
    var operationText by remember { mutableStateOf("") }

    fun formatNumber(number: Double): String {
        return if (number % 1.0 == 0.0 && number < 1e10) {
            number.toLong().toString()
        } else {
            DecimalFormat("#.##########").format(number)
        }
    }

    fun updateDisplay(value: String) {
        displayText = if (value.length > 12) {
            String.format("%.4e", value.toDoubleOrNull() ?: 0.0)
        } else {
            value
        }
    }

    fun onNumberClick(number: String) {
        if (shouldResetDisplay || isNewOperation) {
            currentInput = ""
            shouldResetDisplay = false
            isNewOperation = false
        }

        if (currentInput == "0" && number == "0") return
        currentInput = if (currentInput == "0" && number != ".") {
            number
        } else {
            currentInput + number
        }
        updateDisplay(currentInput)
    }

    fun onDotClick() {
        if (shouldResetDisplay || isNewOperation) {
            currentInput = "0"
            shouldResetDisplay = false
            isNewOperation = false
        }

        if (!currentInput.contains(".")) {
            currentInput += if (currentInput.isEmpty()) "0." else "."
            updateDisplay(currentInput)
        }
    }

    fun calculateResult() {
        val secondValue = if (isNewOperation && lastValue != 0.0) {
            lastValue
        } else {
            currentInput.toDoubleOrNull() ?: 0.0
        }

        val result = when (operator) {
            "+" -> firstValue + secondValue
            "-" -> firstValue - secondValue
            "×" -> firstValue * secondValue
            "÷" -> {
                if (secondValue == 0.0) {
                    updateDisplay("Error")
                    operationText = "Cannot divide by zero"
                    return
                }
                firstValue / secondValue
            }
            else -> return
        }

        if (result.isNaN() || result.isInfinite()) {
            updateDisplay("Error")
            operationText = "Math Error"
            return
        }

        firstValue = result
        currentInput = result.toString()
        lastValue = secondValue
        updateDisplay(formatNumber(result))
    }

    fun onOperatorClick(op: String) {
        if (currentInput.isEmpty() && firstValue == 0.0) return

        if (currentInput.isNotEmpty()) {
            if (operator.isNotEmpty() && !isNewOperation) {
                calculateResult()
            } else {
                firstValue = currentInput.toDoubleOrNull() ?: 0.0
            }
        }

        operator = op
        lastOperator = op
        isNewOperation = true
        shouldResetDisplay = false
        operationText = "${formatNumber(firstValue)} $operator"
    }

    fun onEqualsClick() {
        if (currentInput.isEmpty() && lastValue == 0.0) return

        if (isNewOperation && lastOperator.isNotEmpty()) {
            currentInput = firstValue.toString()
            operator = lastOperator
        } else if (currentInput.isNotEmpty()) {
            lastValue = currentInput.toDoubleOrNull() ?: 0.0
            lastOperator = operator
        }

        if (operator.isNotEmpty()) {
            calculateResult()
            operationText = "${formatNumber(firstValue)} $operator ${formatNumber(lastValue)} ="
        }

        isNewOperation = true
        shouldResetDisplay = true
        operator = ""
    }

    fun onClearClick() {
        currentInput = ""
        operator = ""
        firstValue = 0.0
        lastValue = 0.0
        lastOperator = ""
        isNewOperation = true
        shouldResetDisplay = false
        operationText = ""
        updateDisplay("0")
    }

    fun onBackspaceClick() {
        if (currentInput.isNotEmpty() && !isNewOperation && !shouldResetDisplay) {
            currentInput = currentInput.dropLast(1)
            updateDisplay(if (currentInput.isEmpty() || currentInput == "-") "0" else currentInput)
            if (currentInput.isEmpty()) {
                currentInput = "0"
            }
        }
    }

    fun onPlusMinusClick() {
        if (currentInput.isNotEmpty() && currentInput != "0") {
            val value = currentInput.toDoubleOrNull() ?: return
            val negatedValue = -value
            currentInput = negatedValue.toString()
            updateDisplay(formatNumber(negatedValue))
        } else if (shouldResetDisplay) {
            val negatedValue = -firstValue
            firstValue = negatedValue
            currentInput = negatedValue.toString()
            updateDisplay(formatNumber(negatedValue))
            shouldResetDisplay = true
        }
    }

    fun onPercentClick() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDoubleOrNull() ?: return
            val percentValue = if (operator.isNotEmpty() && firstValue != 0.0) {
                when (operator) {
                    "+", "-" -> (firstValue * value) / 100
                    "×", "÷" -> value / 100
                    else -> value / 100
                }
            } else {
                value / 100
            }
            currentInput = percentValue.toString()
            updateDisplay(formatNumber(percentValue))
            isNewOperation = false
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Display Section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = operationText,
                    fontSize = 20.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = displayText,
                    fontSize = 48.sp,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }

            // Button Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcButton("C", Color(0xFFFF9500), modifier = Modifier.weight(1f)) { onClearClick() }
                    CalcButton("⌫", Color(0xFF505050), modifier = Modifier.weight(1f)) { onBackspaceClick() }
                    CalcButton("%", Color(0xFF505050), modifier = Modifier.weight(1f)) { onPercentClick() }
                    CalcButton("÷", Color(0xFFFF9500), modifier = Modifier.weight(1f)) { onOperatorClick("÷") }
                }

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcButton("7", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("7") }
                    CalcButton("8", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("8") }
                    CalcButton("9", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("9") }
                    CalcButton("×", Color(0xFFFF9500), modifier = Modifier.weight(1f)) { onOperatorClick("×") }
                }

                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcButton("4", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("4") }
                    CalcButton("5", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("5") }
                    CalcButton("6", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("6") }
                    CalcButton("-", Color(0xFFFF9500), modifier = Modifier.weight(1f)) { onOperatorClick("-") }
                }

                // Row 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcButton("1", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("1") }
                    CalcButton("2", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("2") }
                    CalcButton("3", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("3") }
                    CalcButton("+", Color(0xFFFF9500), modifier = Modifier.weight(1f)) { onOperatorClick("+") }
                }

                // Row 5
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcButton("+/-", Color(0xFF505050), modifier = Modifier.weight(1f)) { onPlusMinusClick() }
                    CalcButton("0", Color(0xFF333333), modifier = Modifier.weight(1f)) { onNumberClick("0") }
                    CalcButton(".", Color(0xFF333333), modifier = Modifier.weight(1f)) { onDotClick() }
                    CalcButton("=", Color(0xFF4CAF50), modifier = Modifier.weight(1f)) { onEqualsClick() }
                }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            color = Color.White
        )
    }
}