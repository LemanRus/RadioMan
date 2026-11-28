package com.lemanrus.radioman.ui.markings

import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import com.lemanrus.radioman.R
import com.lemanrus.radioman.data.DataRepository
import com.lemanrus.radioman.domain.SmdResistorMarkingCalculator
import com.lemanrus.radioman.ui.common.ToolbarContentFragment

class SmdResistorsMarkingFragment : ToolbarContentFragment(R.layout.fragment_smd_resistors) {

    private lateinit var calculator: SmdResistorMarkingCalculator

    override fun screenTitleRes() = R.string.smd_resistors

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        calculator = SmdResistorMarkingCalculator(
            DataRepository.getInstance(requireContext()).loadSmdResistorMarkings()
        )
        val input = view.findViewById<EditText>(R.id.markingInput)
        val result = view.findViewById<TextView>(R.id.resultText)

        input.filters = arrayOf(
            InputFilter.LengthFilter(4),
            InputFilter { source, start, end, _, _, _ ->
                buildString {
                    for (i in start until end) {
                        val ch = source[i]
                        if (ch.isLetterOrDigit()) append(ch.uppercaseChar())
                    }
                }
            }
        )

        fun updateResult(raw: String) {
            val text = raw.trim()
            result.text = when {
                text.isEmpty() -> getString(R.string.result)
                // Short incomplete codes while typing — wait for a full marking.
                text.length < 3 &&
                    text.lowercase() !in listOf("0", "00") &&
                    'r' !in text.lowercase() -> getString(R.string.result)
                else -> calculator.calculate(text)
            }
        }

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                updateResult(s?.toString().orEmpty())
            }
        })
    }
}
