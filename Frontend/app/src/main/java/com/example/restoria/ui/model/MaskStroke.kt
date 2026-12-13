package com.example.restoria.ui.model

import androidx.compose.ui.geometry.Offset

data class MaskStroke(
    val points: List<Offset>,
    val size: Float,
    val erase: Boolean
)