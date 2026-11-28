package com.lemanrus.radioman.ui.common

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.lemanrus.radioman.R
import kotlin.math.min

object ResistorColorPopup {

    fun show(
        anchor: View,
        bandCount: Int,
        bandIndex: Int,
        onSelected: (ResistorColor) -> Unit
    ) {
        val context = anchor.context
        val colors = ResistorColor.allowedColors(bandCount, bandIndex)
        val itemHeight = context.resources.getDimensionPixelSize(R.dimen.resistor_color_item_height)
        val maxHeight = context.resources.displayMetrics.heightPixels / 2
        val contentHeight = itemHeight * colors.size

        val popup = ListPopupWindow(context).apply {
            anchorView = anchor
            width = context.resources.getDimensionPixelSize(R.dimen.resistor_color_menu_width)
            height = min(contentHeight, maxHeight)
            isModal = true
            setAdapter(ColorMenuAdapter(context, colors))
            setOnItemClickListener { _, _, position, _ ->
                onSelected(colors[position])
                dismiss()
            }
        }
        popup.show()
    }

    private class ColorMenuAdapter(
        context: Context,
        private val colors: List<ResistorColor>
    ) : ArrayAdapter<ResistorColor>(context, R.layout.item_resistor_color, colors) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.item_resistor_color, parent, false)
            val color = colors[position]
            val label = view as TextView
            label.text = color.displayName
            label.setBackgroundColor(ContextCompat.getColor(context, color.colorRes))
            val textColor = if (color.darkText) R.color.black else R.color.white
            label.setTextColor(ContextCompat.getColor(context, textColor))
            return label
        }
    }
}
