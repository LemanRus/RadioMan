package com.lemanrus.radioman.ui.markings

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import com.lemanrus.radioman.R
import com.lemanrus.radioman.data.DataRepository
import com.lemanrus.radioman.domain.ThResistorMarkingCalculator
import com.lemanrus.radioman.ui.common.ResistorColorPopup
import com.lemanrus.radioman.ui.common.ThroughHoleResistorView
import com.lemanrus.radioman.ui.common.ToolbarContentFragment

class ThResistorsMarkingFragment : ToolbarContentFragment(R.layout.fragment_th_resistors) {

    private lateinit var calculator: ThResistorMarkingCalculator
    private lateinit var resistorView: ThroughHoleResistorView
    private var bandCount = 3

    override fun screenTitleRes() = R.string.th_resistors

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        calculator = ThResistorMarkingCalculator(
            DataRepository.getInstance(requireContext()).loadResistorMarkings()
        )
        resistorView = view.findViewById(R.id.resistorView)
        resistorView.onColorsChanged = { calculate(view) }
        resistorView.onBandClick = { index ->
            ResistorColorPopup.show(resistorView, bandCount, index) { color ->
                resistorView.setBandColor(index, color)
            }
        }

        val options = listOf("3", "4", "5", "6")
        val dropdown = view.findViewById<AutoCompleteTextView>(R.id.bandCountDropdown)
        val adapter = ArrayAdapter(requireContext(), R.layout.item_band_count, options)
        dropdown.setAdapter(adapter)
        dropdown.setText(bandCount.toString(), false)
        dropdown.threshold = 100
        dropdown.post {
            dropdown.dropDownWidth = dropdown.width
            dropdown.dropDownVerticalOffset = 4
        }
        dropdown.setOnClickListener { dropdown.showDropDown() }
        dropdown.setOnItemClickListener { _, _, position, _ ->
            bandCount = position + 3
            dropdown.setText(bandCount.toString(), false)
            resistorView.setBands(bandCount)
        }
        resistorView.setBands(bandCount)
    }

    private fun calculate(view: View) {
        val result = calculator.calculate(resistorView.getBandColorNames(), bandCount)
        view.findViewById<TextView>(R.id.resultText).text = result
    }
}
