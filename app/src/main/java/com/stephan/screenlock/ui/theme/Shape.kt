package com.stephan.screenlock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val ScreenLockShapes = Shapes(
    small = RoundedCornerShape(GlasDimens.radiusButton),
    medium = RoundedCornerShape(GlasDimens.radiusCard),
    large = RoundedCornerShape(GlasDimens.radiusTabBar)
)
