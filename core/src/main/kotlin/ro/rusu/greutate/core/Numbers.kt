package ro.rusu.greutate.core

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

/** Parses user input; accepts comma or dot as decimal separator. Null if blank or invalid. */
fun parseNumber(text: String): Double? {
    val s = text.trim().replace(',', '.')
    if (s.isEmpty()) return null
    val v = s.toDoubleOrNull() ?: return null
    return if (v.isFinite()) v else null
}

private fun roSymbols() = DecimalFormatSymbols().apply {
    decimalSeparator = ','
    groupingSeparator = '.'
}

/** Romanian display: comma decimals, dot thousands, fixed decimals, HALF_UP. */
fun formatNumber(v: Double, decimals: Int): String {
    val pattern = if (decimals > 0) "#,##0." + "0".repeat(decimals) else "#,##0"
    return DecimalFormat(pattern, roSymbols()).apply { roundingMode = RoundingMode.HALF_UP }.format(v)
}

/** Dimension display without trailing zeros and without grouping: 80.0 → "80", 2.5 → "2,5". */
fun formatDim(v: Double): String =
    DecimalFormat("0.###", roSymbols()).apply { roundingMode = RoundingMode.HALF_UP }.format(v)

fun formatKg(kg: Double): String {
    val base = "${formatNumber(kg, 2)} kg"
    return if (kg >= 1000.0) "$base (${formatNumber(kg / 1000.0, 2)} t)" else base
}

private val partialZero = Regex("^0+([.,]0*)?$")

/**
 * Error to show under a touched numeric field, or null. Values still being typed that start
 * with zero ("0", "0,", "0,0" on the way to "0,05") are not flagged.
 */
fun positiveFieldError(text: String): String? {
    val t = text.trim()
    if (partialZero.matches(t)) return null
    val v = parseNumber(t)
    return if (v == null || v <= 0.0) "Introdu o valoare mai mare decât 0" else null
}
