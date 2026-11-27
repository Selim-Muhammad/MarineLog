package com.selim.marinelog.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object MarineLogDimens {

    val FabScrollClearance: Dp = 112.dp
}

private const val LARGE_FONT_SCALE = 1.3f

@Composable
@ReadOnlyComposable
fun isLargeFontScale(): Boolean =
    LocalDensity.current.fontScale > LARGE_FONT_SCALE