package com.example.audioapplication.presentation.main.controller

import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior

class PlayerSheetController(
    private val bottomSheetBehavior: BottomSheetBehavior<*>,
    private val recyclerView: RecyclerView,
    private val collapsedPlayerHeight: Int
) {
    private var bottomInset: Int = 0
    private var isTrackSelected: Boolean = false

    fun onBottomInsetChanged(value: Int) {
        bottomInset = value
        updateInsets()
    }

    fun onTrackSelectionChanged(isSelected: Boolean) {
        if (isTrackSelected != isSelected) {
            isTrackSelected = isSelected
            updateInsets()
        }
    }

    private fun updateInsets() {
        val peekHeight = (if (isTrackSelected) collapsedPlayerHeight else 0) + bottomInset

        bottomSheetBehavior.setPeekHeight(peekHeight, false)
        recyclerView.updatePadding(bottom = peekHeight)
    }
}