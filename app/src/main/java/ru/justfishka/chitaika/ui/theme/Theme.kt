package ru.justfishka.chitaika.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Яркая детская тема: крупный шрифт, контрастные цвета.
 * Цвета подсветки и ответов вынесены в константы — их используют экраны.
 */

val Brand = Color(0xFF5B5BD6)
val BrandDark = Color(0xFF3E3EA8)
val Sunny = Color(0xFFFFC93C)
val Coral = Color(0xFFE8505B)
val Mint = Color(0xFF2BB673)
val Sky = Color(0xFF3FA7F5)
val Paper = Color(0xFFFFF8EC)
val Ink = Color(0xFF26233A)

/** Фон подсвеченного (звучащего) сегмента. */
val HighlightBg = Color(0xFFFFE066)
/** Цвет «буквы-звука» внутри слова. */
val GraphemeColor = Coral

/** Цвета карточек модулей. */
val ModuleColors = listOf(
    Color(0xFFFF8A65), Color(0xFF4DB6AC), Color(0xFF7986CB),
    Color(0xFFBA68C8), Color(0xFFFFB74D), Color(0xFF4FC3F7)
)

private val Colors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    secondary = Sunny,
    onSecondary = Ink,
    tertiary = Mint,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    error = Coral
)

private val KidTypography = Typography(
    displayLarge = TextStyle(fontSize = 96.sp, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontSize = 64.sp, fontWeight = FontWeight.Bold),
    displaySmall = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
)

@Composable
fun ChitaikaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = KidTypography, content = content)
}
