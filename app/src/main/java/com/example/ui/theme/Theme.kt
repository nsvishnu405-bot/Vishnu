package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val BermudaDarkColorScheme =
  darkColorScheme(
    primary = BermudaGold,
    onPrimary = Color(0xFF1A1000),
    secondary = SakuraPink,
    onSecondary = Color.White,
    tertiary = DiamondCyan,
    background = NightSlate,
    surface = CardSlate,
    onBackground = Color.White,
    onSurface = Color.White,
  )

@Composable
fun MyApplicationTheme(
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      dynamicDarkColorScheme(LocalContext.current)
    } else {
      BermudaDarkColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
