package com.tauana.adotegatos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EsquemaEscuro = darkColorScheme(
    primary = Laranja,
    onPrimary = SobreLaranja,
    primaryContainer = Laranja,
    onPrimaryContainer = SobreLaranja,
    secondary = LaranjaClaro,
    onSecondary = SobreLaranja,
    tertiary = LaranjaEscuro,
    background = Fundo,
    onBackground = Texto,
    surface = Superficie,
    onSurface = TextoSuave,
)

@Composable
fun AdoteGatosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaEscuro,
        typography = Typography,
        content = content
    )
}
