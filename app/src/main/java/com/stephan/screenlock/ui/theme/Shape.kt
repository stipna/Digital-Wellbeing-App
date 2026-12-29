package com.stephan.screenlock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val ScreenLockShapes = Shapes(
    extraSmall = RoundedCornerShape(Dimens.radiusSm),
    small = RoundedCornerShape(Dimens.radiusMd),
    medium = RoundedCornerShape(Dimens.radiusLg),
    large = RoundedCornerShape(Dimens.radiusTabBar)
)
