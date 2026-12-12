package com.tauana.adotegatos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.tauana.adotegatos.R

/** Fonte principal (Syne), a mesma usada no tema XML. */
val FonteSyne = FontFamily(Font(R.font.syne))

/** Fonte monoespaçada (JetBrains Mono) para etiquetas, etapas e percentuais. */
val FonteMono = FontFamily(Font(R.font.jetbrains_mono))

private val EstilosPadrao = Typography()

val Typography = Typography(
    displayLarge = EstilosPadrao.displayLarge.copy(fontFamily = FonteSyne),
    displayMedium = EstilosPadrao.displayMedium.copy(fontFamily = FonteSyne),
    displaySmall = EstilosPadrao.displaySmall.copy(fontFamily = FonteSyne),
    headlineLarge = EstilosPadrao.headlineLarge.copy(fontFamily = FonteSyne),
    headlineMedium = EstilosPadrao.headlineMedium.copy(fontFamily = FonteSyne),
    headlineSmall = EstilosPadrao.headlineSmall.copy(fontFamily = FonteSyne),
    titleLarge = EstilosPadrao.titleLarge.copy(fontFamily = FonteSyne),
    titleMedium = EstilosPadrao.titleMedium.copy(fontFamily = FonteSyne),
    titleSmall = EstilosPadrao.titleSmall.copy(fontFamily = FonteSyne),
    bodyLarge = EstilosPadrao.bodyLarge.copy(fontFamily = FonteSyne),
    bodyMedium = EstilosPadrao.bodyMedium.copy(fontFamily = FonteSyne),
    bodySmall = EstilosPadrao.bodySmall.copy(fontFamily = FonteSyne),
    labelLarge = EstilosPadrao.labelLarge.copy(fontFamily = FonteSyne),
    labelMedium = EstilosPadrao.labelMedium.copy(fontFamily = FonteSyne),
    labelSmall = EstilosPadrao.labelSmall.copy(fontFamily = FonteSyne),
)
