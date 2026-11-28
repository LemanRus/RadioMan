package com.lemanrus.radioman.domain

object ValueFormatter {
    const val INVALID = "Неверный ввод"

    /** Сообщение об ошибке/подсказка (его показываем без подписи результата). */
    fun isMessage(value: String): Boolean =
        value.startsWith("Неверный ввод") || value.endsWith("!") || value == "Непереводимые величины"

    fun formatResistor(resistance: Double): String = when {
        resistance == 0.0 -> "0 Ом (перемычка)"
        resistance < 1000 -> "${trimDouble(resistance)} Ом"
        resistance < 1_000_000 -> "${trimDouble(resistance / 1000)} кОм"
        else -> "${trimDouble(resistance / 1_000_000)} МОм"
    }

    fun formatCapacitor(capacitance: Double): String = when {
        capacitance == 0.0 -> "0 пФ (перемычка)"
        capacitance < 1000 -> "${trimDouble(capacitance)} пФ"
        capacitance < 1_000_000 -> "${trimDouble(capacitance / 1000)} нФ"
        else -> "${trimDouble(capacitance / 1_000_000)} мкФ"
    }

    fun formatCapacitorExtended(capacity: Double): String {
        return when {
            capacity == 0.0 -> "0 мкФ (перемычка)"
            capacity < 1000 -> "${trimDouble(capacity)} пФ"
            capacity < 1_000_000 -> "${trimDouble(capacity / 1000)} нФ"
            capacity < 1_000_000_000 -> "${trimDouble(capacity / 1_000_000)} мкФ"
            else -> "${trimDouble(capacity / 1_000_000_000)} мФ"
        }
    }

    private fun trimDouble(value: Double): String = g(value)

    /**
     * Аналог Python-форматирования "{:g}": 6 значащих цифр, без хвостовых нулей,
     * экспоненциальная запись при показателе < -4 или >= 6 (например, 1e+06, 1.5e-05).
     */
    fun g(value: Double, precision: Int = 6): String {
        if (value.isNaN()) return "nan"
        if (value.isInfinite()) return if (value > 0) "inf" else "-inf"
        if (value == 0.0) return if (1.0 / value < 0) "-0" else "0"
        val rounded = java.math.BigDecimal(value).round(java.math.MathContext(precision, java.math.RoundingMode.HALF_EVEN))
        val exp = rounded.precision() - rounded.scale() - 1
        return if (exp < -4 || exp >= precision) {
            val mantissa = rounded.movePointLeft(exp).stripTrailingZeros().toPlainString()
            val sign = if (exp < 0) "-" else "+"
            val absExp = kotlin.math.abs(exp)
            "${mantissa}e$sign${if (absExp < 10) "0$absExp" else "$absExp"}"
        } else {
            val plain = rounded.stripTrailingZeros().toPlainString()
            plain
        }
    }
}
