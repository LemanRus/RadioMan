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
import com.lemanrus.radioman.domain.ThCapacitorMarkingCalculator
import com.lemanrus.radioman.ui.common.ToolbarContentFragment

class ThCapacitorsMarkingFragment : ToolbarContentFragment(R.layout.fragment_th_capacitors) {

    private lateinit var calculator: ThCapacitorMarkingCalculator

    override fun screenTitleRes() = R.string.th_capacitors

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        calculator = ThCapacitorMarkingCalculator(
            DataRepository.getInstance(requireContext()).loadCapacitorMarkings()
        )
        val input = view.findViewById<EditText>(R.id.markingInput)
        val result = view.findViewById<TextView>(R.id.resultText)

        // Cap markings use lowercase unit letters: 1u0, 2n2, etc.
        input.filters = arrayOf(
            InputFilter.LengthFilter(5),
            InputFilter { source, start, end, _, _, _ ->
                buildString {
                    for (i in start until end) {
                        val ch = source[i]
                        if (ch.isLetterOrDigit()) append(ch.lowercaseChar())
                    }
                }
            }
        )

        fun updateResult(raw: String) {
            val text = raw.trim()
            result.text = when {
                text.isEmpty() -> getString(R.string.result)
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

class SmdCapacitorsMarkingFragment : ToolbarContentFragment(R.layout.fragment_smd_capacitors) {

    private lateinit var calculator: com.lemanrus.radioman.domain.SmdCapacitorMarkingCalculator

    override fun screenTitleRes() = R.string.smd_capacitors

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        calculator = com.lemanrus.radioman.domain.SmdCapacitorMarkingCalculator(
            DataRepository.getInstance(requireContext()).loadCapacitorMarkings()
        )
        val input = view.findViewById<EditText>(R.id.markingInput)
        val result = view.findViewById<TextView>(R.id.resultText)

        // Case matters for SMD caps (A ≠ a in capacity codes).
        input.filters = arrayOf(
            InputFilter.LengthFilter(4),
            InputFilter { source, start, end, _, _, _ ->
                buildString {
                    for (i in start until end) {
                        val ch = source[i]
                        if (ch.isLetterOrDigit()) append(ch)
                    }
                }
            }
        )

        fun updateResult(raw: String) {
            val text = raw.trim()
            result.text = when {
                text.isEmpty() -> getString(R.string.result)
                text.length < 2 -> getString(R.string.result)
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
