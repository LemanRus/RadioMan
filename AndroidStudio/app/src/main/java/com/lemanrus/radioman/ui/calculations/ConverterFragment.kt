package com.lemanrus.radioman.ui.calculations

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.textfield.TextInputEditText
import com.lemanrus.radioman.R
import com.lemanrus.radioman.domain.UnitConverter
import com.lemanrus.radioman.ui.common.ToolbarContentFragment

class ConverterFragment : ToolbarContentFragment(R.layout.fragment_converter) {

    private lateinit var fromSpinner: Spinner
    private lateinit var toSpinner: Spinner
    private lateinit var input: TextInputEditText
    private lateinit var result: TextView
    private var updatingToSpinner = false

    private companion object {
        const val DEFAULT_TO_UNIT = "дюйм"
    }

    override fun screenTitleRes() = R.string.converter_title

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fromSpinner = view.findViewById(R.id.fromUnitSpinner)
        toSpinner = view.findViewById(R.id.toUnitSpinner)
        input = view.findViewById(R.id.valueInput)
        result = view.findViewById(R.id.resultText)

        fromSpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            UnitConverter.allUnits
        )

        refreshToUnits(preserveSelection = false)

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = calculate()
        })

        fromSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                refreshToUnits(preserveSelection = true)
                calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        toSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (!updatingToSpinner) calculate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun refreshToUnits(preserveSelection: Boolean) {
        val fromUnit = fromSpinner.selectedItem?.toString() ?: return
        val compatible = UnitConverter.compatibleUnits(fromUnit)
        val previousTo = if (preserveSelection) toSpinner.selectedItem?.toString() else null

        updatingToSpinner = true
        toSpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            compatible
        )
        val index = when {
            previousTo != null && previousTo in compatible -> compatible.indexOf(previousTo)
            // Как в Kivy: по умолчанию «мил» → «дюйм»
            previousTo == null && DEFAULT_TO_UNIT in compatible && fromUnit != DEFAULT_TO_UNIT ->
                compatible.indexOf(DEFAULT_TO_UNIT)
            fromUnit in compatible -> compatible.indexOf(fromUnit).coerceAtLeast(0)
            else -> 0
        }
        toSpinner.setSelection(index)
        updatingToSpinner = false
    }

    private fun calculate() {
        val fromUnit = fromSpinner.selectedItem?.toString() ?: return
        val toUnit = toSpinner.selectedItem?.toString() ?: return
        result.text = UnitConverter.convert(
            input.text?.toString()?.trim().orEmpty(),
            fromUnit,
            toUnit
        )
    }
}
