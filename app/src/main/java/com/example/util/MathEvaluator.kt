package com.example.util

import com.example.model.UnitConversionItem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent scientific math expression evaluator.
 * Supports +, -, ×, *, ÷, /, ^, %, √, parentheses, π, e, sin, cos, tan (degrees), log, ln.
 */
object MathEvaluator {

    fun evaluate(rawExpression: String): Result<Double> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", PI.toString())
            .replace("√", "sqrt")
            .replace(",", "")
            .trim()
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Enter an expression"))
        return try {
            val parser = Parser(cleaned)
            val value = parser.parse()
            if (value.isNaN() || value.isInfinite()) {
                Result.failure(ArithmeticException("Undefined result"))
            } else {
                Result.success(value)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun format(value: Double): String {
        if (value == value.toLong().toDouble() && kotlin.math.abs(value) < 1e12) {
            return value.toLong().toString()
        }
        return String.format(java.util.Locale.US, "%.8f", value)
            .trimEnd('0')
            .trimEnd('.')
            .ifEmpty { "0" }
    }

    private class Parser(private val src: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < src.length) src[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < src.length) {
                throw IllegalArgumentException("Unexpected character: '${ch.toChar()}'")
            }
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> {
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Cannot divide by zero")
                        x / d
                    }
                    eat('%'.code) -> {
                        val d = parseFactor()
                        x * d / 100.0
                    }
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing ')'")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = src.substring(startPos, pos).toDouble()
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                val name = src.substring(startPos, pos).lowercase()
                if (name == "e") {
                    x = Math.E
                } else {
                    val arg = parseFactor()
                    x = when (name) {
                        "sqrt" -> {
                            if (arg < 0.0) throw ArithmeticException("Negative sqrt")
                            sqrt(arg)
                        }
                        "sin" -> sin(Math.toRadians(arg))
                        "cos" -> cos(Math.toRadians(arg))
                        "tan" -> tan(Math.toRadians(arg))
                        "log" -> log10(arg)
                        "ln" -> ln(arg)
                        else -> throw IllegalArgumentException("Unknown function: $name")
                    }
                }
            } else {
                throw IllegalArgumentException("Unexpected syntax")
            }

            if (eat('^'.code)) {
                x = x.pow(parseFactor())
            }
            return x
        }
    }

    fun convertUnits(category: String, rawValue: Double): List<UnitConversionItem> = when (category) {
        "Land (PK)" -> {
            // Input treated as Marla (standard 272.25 sq ft per Marla)
            val sqFt = rawValue * 272.25
            listOf(
                UnitConversionItem("Marla (272.25 sq ft)", format(rawValue)),
                UnitConversionItem("Kanal (20 Marla)", format(rawValue / 20.0)),
                UnitConversionItem("Acre (8 Kanal)", format(rawValue / 160.0)),
                UnitConversionItem("Square Feet", format(sqFt)),
                UnitConversionItem("Square Yards (Gaz)", format(sqFt / 9.0)),
            )
        }
        "Weight" -> {
            // Input treated as kg
            listOf(
                UnitConversionItem("Kilograms (kg)", format(rawValue)),
                UnitConversionItem("Maund (40 kg)", format(rawValue / 40.0)),
                UnitConversionItem("Grams (g)", format(rawValue * 1000.0)),
                UnitConversionItem("Tola (11.664 g)", format((rawValue * 1000.0) / 11.6638)),
                UnitConversionItem("Pounds (lb)", format(rawValue * 2.20462)),
            )
        }
        "Distance" -> {
            // Input treated as km
            listOf(
                UnitConversionItem("Kilometers (km)", format(rawValue)),
                UnitConversionItem("Meters (m)", format(rawValue * 1000.0)),
                UnitConversionItem("Miles (mi)", format(rawValue * 0.621371)),
                UnitConversionItem("Feet (ft)", format(rawValue * 3280.84)),
            )
        }
        else -> {
            // Temperature (°C)
            listOf(
                UnitConversionItem("Celsius (°C)", format(rawValue)),
                UnitConversionItem("Fahrenheit (°F)", format(rawValue * 9.0 / 5.0 + 32.0)),
                UnitConversionItem("Kelvin (K)", format(rawValue + 273.15)),
            )
        }
    }
}
