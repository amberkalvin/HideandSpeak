package com.hideandspeak.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Modern/iPhone-esque rounded corners
val Shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp), // For cards
    large = RoundedCornerShape(28.dp) // For bottom sheets / big dialogs
)
