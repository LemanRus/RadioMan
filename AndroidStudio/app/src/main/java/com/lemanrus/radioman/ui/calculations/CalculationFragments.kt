package com.lemanrus.radioman.ui.calculations

import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.lemanrus.radioman.R
import com.lemanrus.radioman.domain.InductorCalculator
import com.lemanrus.radioman.domain.LedCalculator
import com.lemanrus.radioman.domain.LmRegulatorCalculator
import com.lemanrus.radioman.domain.ParallelResistorCalculator
import com.lemanrus.radioman.domain.SerialCapacitorCalculator
import com.lemanrus.radioman.domain.ValueFormatter
import com.lemanrus.radioman.domain.VoltageDividerCalculator
import com.lemanrus.radioman.ui.common.ToolbarContentFragment

private fun android.view.View.fieldHint(hint: String): TextInputEditText {
    val layout = TextInputLayout(context).apply {
        this.hint = hint
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 16 }
    }
    val edit = TextInputEditText(context).apply {
        gravity = android.view.Gravity.CENTER
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        imeOptions = EditorInfo.IME_ACTION_DONE
    }
    layout.addView(edit)
    findViewById<LinearLayout>(R.id.calcContainer).addView(layout)
    return edit
}

/** Строка результата с подписью, как в Kivy-версии: «Подпись: значение». */
private class ResultRow(private val view: TextView, private val label: String) {
    fun show(value: String) {
        view.text = when {
            value.isEmpty() -> ""
            ValueFormatter.isMessage(value) -> value
            else -> "$label $value"
        }
    }
}

private fun android.view.View.resultRow(label: String): ResultRow {
    val tv = TextView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 }
        gravity = android.view.Gravity.CENTER
    }
    findViewById<LinearLayout>(R.id.calcContainer).addView(tv)
    return ResultRow(tv, label)
}

private fun android.view.View.calcButton(onClick: () -> Unit): MaterialButton {
    return MaterialButton(context).apply {
        text = context.getString(R.string.calculate)
        setOnClickListener { onClick() }
    }.also { findViewById<LinearLayout>(R.id.calcContainer).addView(it) }
}

class LedResistorFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.led_title
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val vol = view.fieldHint("Напряжение источника питания, В")
        val ledVol = view.fieldHint("Напряжение питания светодиода, В")
        val ledCur = view.fieldHint("Ток светодиода, мА")
        val ledQuant = view.fieldHint("Количество светодиодов")
        val r1 = view.resultRow("Расчётное сопротивление:")
        val e24 = view.resultRow("Стандартное значение:")
        val power = view.resultRow("Рассеиваемая на резисторе мощность:")
        val cur = view.resultRow("Потребляемый ток:")
        view.calcButton {
            val res = LedCalculator.calculate(
                vol.text.toString(), ledVol.text.toString(),
                ledCur.text.toString(), ledQuant.text.toString()
            )
            r1.show(res.resistance)
            e24.show(res.e24)
            power.show(res.power)
            cur.show(res.current)
        }
    }
}

class InductorInductionFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.inductor_by_params
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val turns = view.fieldHint("Число витков")
        val diameter = view.fieldHint("Диаметр каркаса, мм")
        val length = view.fieldHint("Длина намотки, мм")
        val result = view.resultRow("Расчётная индуктивность:")
        view.calcButton {
            result.show(
                InductorCalculator.calculateHenrys(
                    turns.text.toString(), diameter.text.toString(), length.text.toString()
                )
            )
        }
    }
}

class InductorSizeFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.inductor_by_inductance
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val henrys = view.fieldHint("Индуктивность, мкГн")
        val diameter = view.fieldHint("Диаметр каркаса, мм")
        val wireDiameter = view.fieldHint("Диаметр провода, мм")
        val t1 = view.resultRow("Расчётное число витков:")
        val t2 = view.resultRow("Целое число витков:")
        val l1 = view.resultRow("Расчётная длина намотки, мм:")
        val l2 = view.resultRow("Длина намотки при целом числе витков, мм:")
        view.calcButton {
            val res = InductorCalculator.calculateTurns(
                henrys.text.toString(), diameter.text.toString(), wireDiameter.text.toString()
            )
            t1.show(res.turns)
            t2.show(res.turnsInt)
            l1.show(res.length)
            l2.show(res.lengthInt)
        }
    }
}

/**
 * Калькулятор со списком однотипных полей ввода: кнопки «Добавить», «Очистить»,
 * «Рассчитать», результат — под полями (как в Kivy-версии).
 */
abstract class DynamicInputsFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    private val inputs = mutableListOf<TextInputEditText>()
    private lateinit var fieldsContainer: LinearLayout
    private lateinit var resultRow: ResultRow

    /** Подсказка для поля с номером [number] (нумерация с 1). */
    protected abstract fun hintFor(number: Int): String
    protected abstract fun resultLabel(): String
    protected abstract fun addButtonText(): String
    protected abstract fun calculate(values: List<String>): String

    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val container = view.findViewById<LinearLayout>(R.id.calcContainer)
        fieldsContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(fieldsContainer)
        repeat(MIN_FIELDS) { addField() }

        fun button(text: String, onClick: () -> Unit) = MaterialButton(requireContext()).apply {
            this.text = text
            setOnClickListener { onClick() }
        }.also { container.addView(it) }

        button(addButtonText()) { addField() }
        button(getString(R.string.clear)) { reset() }
        button(getString(R.string.calculate)) {
            resultRow.show(calculate(inputs.map { it.text.toString() }))
        }
        resultRow = view.resultRow(resultLabel())
    }

    private fun addField() {
        val layout = TextInputLayout(requireContext()).apply {
            hint = hintFor(inputs.size + 1)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        val edit = TextInputEditText(requireContext()).apply {
            gravity = android.view.Gravity.CENTER
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(edit)
        fieldsContainer.addView(layout)
        inputs.add(edit)
    }

    /** Возвращает форму к исходному виду: два пустых поля, результат стёрт. */
    private fun reset() {
        fieldsContainer.removeAllViews()
        inputs.clear()
        repeat(MIN_FIELDS) { addField() }
        resultRow.show("")
    }

    private companion object {
        const val MIN_FIELDS = 2
    }
}

class ParallelResistorFragment : DynamicInputsFragment() {
    override fun screenTitleRes() = R.string.parallel_resistor_title
    override fun hintFor(number: Int) = "Резистор $number, Ом"
    override fun resultLabel() = "Сопротивление:"
    override fun addButtonText() = "Добавить резистор"
    override fun calculate(values: List<String>) = ParallelResistorCalculator.calculate(values)
}

class SerialCapacitorFragment : DynamicInputsFragment() {
    override fun screenTitleRes() = R.string.serial_capacitor_title
    override fun hintFor(number: Int) = "Конденсатор $number, пФ"
    override fun resultLabel() = "Ёмкость:"
    override fun addButtonText() = "Добавить конденсатор"
    override fun calculate(values: List<String>) = SerialCapacitorCalculator.calculate(values)
}

class VoltageDividerVoltageFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.divider_by_voltage
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val vin = view.fieldHint("Напряжение источника питания, В")
        val r1 = view.fieldHint("Сопротивление R1, Ом")
        val r2 = view.fieldHint("Сопротивление R2, Ом")
        val vout = view.resultRow("Выходное напряжение, В:")
        val rate = view.resultRow("Коэффициент делителя:")
        view.calcButton {
            val res = VoltageDividerCalculator.calculateVOut(vin.text.toString(), r1.text.toString(), r2.text.toString())
            vout.show(res.vOut)
            rate.show(res.rate)
        }
    }
}

class VoltageDividerResistanceFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.divider_by_resistance
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val vin = view.fieldHint("Напряжение источника питания, В")
        val vout = view.fieldHint("Выходное напряжение, В")
        val r1 = view.fieldHint("Сопротивление R1, Ом")
        val r2 = view.resultRow("Сопротивление R2, Ом:")
        val rate = view.resultRow("Коэффициент делителя:")
        val e24 = view.resultRow("Резистор стандартного ряда, Ом:")
        val corrected = view.resultRow("Выходное напряжение с резистором из стандартного ряда:")
        view.calcButton {
            val res = VoltageDividerCalculator.calculateR(vin.text.toString(), vout.text.toString(), r1.text.toString())
            r2.show(res.r2)
            rate.show(res.rate)
            e24.show(res.r2E24)
            corrected.show(res.vOutE24)
        }
    }
}

class LmRegulatorVoltageFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.lm_voltage
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val vout = view.fieldHint("Выходное напряжение, В")
        val r1 = view.fieldHint("Сопротивление R1, Ом")
        val iout = view.fieldHint("Ток нагрузки, А")
        val vin = view.fieldHint("Входное напряжение, В")
        val r2 = view.resultRow("Сопротивление R2, Ом:")
        val r2c = view.resultRow("Стандартное сопротивление R2, Ом:")
        val vo = view.resultRow("Выходное напряжение, В:")
        val rec = view.resultRow("Рекомендуемый тип стабилизатора:")
        val power = view.resultRow("Рассеиваемая мощность:")
        view.calcButton {
            val res = LmRegulatorCalculator.calculateVoltage(
                vout.text.toString(), r1.text.toString(), iout.text.toString(), vin.text.toString()
            )
            if (res.error != null) {
                r2.show(res.error)
                r2c.show(""); vo.show(""); rec.show(""); power.show("")
            } else {
                r2.show(res.r2)
                r2c.show(res.r2Corrected)
                vo.show(res.vOut)
                rec.show(res.recommend)
                power.show(res.power)
            }
        }
    }
}

class LmRegulatorCurrentFragment : ToolbarContentFragment(R.layout.fragment_calc_scroll) {
    override fun screenTitleRes() = R.string.lm_current
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val iout = view.fieldHint("Выходной ток, А")
        val vout = view.fieldHint("Падение напряжения на нагрузке, В (необязательно)")
        val r1 = view.resultRow("Сопротивление R1, Ом:")
        val r1c = view.resultRow("Сопротивление R1 из стандартного ряда, Ом:")
        val p1 = view.resultRow("Мощность, Вт:")
        val p1c = view.resultRow("Мощность с резистором из стандартного ряда, Вт:")
        val ic = view.resultRow("Выходной ток с резистором из стандартного ряда, А:")
        val rec = view.resultRow("Рекомендуемый тип стабилизатора:")
        val vin = view.resultRow("Входное напряжение, не менее, В:")
        view.calcButton {
            val vo = vout.text?.toString()?.trim().orEmpty()
            val res = LmRegulatorCalculator.calculateCurrent(iout.text.toString(), vo.ifEmpty { null })
            if (res.error != null) {
                r1.show(res.error)
                r1c.show(""); p1.show(""); p1c.show(""); ic.show(""); rec.show(""); vin.show("")
            } else {
                r1.show(res.r1)
                r1c.show(res.r1Corrected)
                p1.show(res.r1Power)
                p1c.show(res.r1PowerCorrected)
                ic.show(res.iOutCorrected)
                rec.show(res.recommend)
                vin.show(res.vin)
            }
        }
    }
}
