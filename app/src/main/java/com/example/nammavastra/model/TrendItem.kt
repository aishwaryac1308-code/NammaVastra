package com.example.nammavastra.model

import androidx.compose.ui.graphics.Color

data class TrendItem(
    val title: String = "",
    val description: String = "",
    val colors: List<Color> = emptyList()
)