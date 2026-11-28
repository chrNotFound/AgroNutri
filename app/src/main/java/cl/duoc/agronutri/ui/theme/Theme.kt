package cl.duoc.agronutri.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = VerdeOscuro, onPrimary = Blanco,
    primaryContainer = Color(0xFFC8E6C9), onPrimaryContainer = Negro,
    secondary = Color(0xFF004D40), onSecondary = Blanco,
    secondaryContainer = Color(0xFFB2DFDB), onSecondaryContainer = Negro,
    background = Blanco, onBackground = Negro,
    surface = Blanco, onSurface = Negro,
    surfaceVariant = Color(0xFFE6EDE6), onSurfaceVariant = Color(0xFF1A1A1A),
    surfaceContainerHigh = Color(0xFFEDF2ED), surfaceContainerHighest = Color(0xFFE6EDE6),
    outline = Color(0xFF424242),
    error = Color(0xFFB00020), onError = Blanco,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)

private val EsquemaOscuro = darkColorScheme(
    primary = VerdeClaro, onPrimary = Negro,
    primaryContainer = Color(0xFF1F4D22), onPrimaryContainer = Blanco,
    secondary = Color(0xFF80CBC4), onSecondary = Negro,
    secondaryContainer = Color(0xFF004D40), onSecondaryContainer = Blanco,
    background = Negro, onBackground = Blanco,
    surface = Negro, onSurface = Blanco,
    surfaceVariant = Color(0xFF1F2A1F), onSurfaceVariant = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFF182218), surfaceContainerHighest = Color(0xFF1F2A1F),
    outline = Color(0xFFBDBDBD),
    error = Color(0xFFFF8A80), onError = Negro,
    errorContainer = Color(0xFF7A0010), onErrorContainer = Blanco
)

@Composable
fun AgroNutriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = esquemaAnimado(if (darkTheme) EsquemaOscuro else EsquemaClaro),
        content = content
    )
}

/** Cambia los colores con una transición suave al pasar de tema claro a oscuro (y viceversa). */
@Composable
private fun esquemaAnimado(destino: ColorScheme): ColorScheme {
    return destino.copy(
        primary = animar(destino.primary),
        onPrimary = animar(destino.onPrimary),
        primaryContainer = animar(destino.primaryContainer),
        onPrimaryContainer = animar(destino.onPrimaryContainer),
        secondary = animar(destino.secondary),
        onSecondary = animar(destino.onSecondary),
        secondaryContainer = animar(destino.secondaryContainer),
        onSecondaryContainer = animar(destino.onSecondaryContainer),
        background = animar(destino.background),
        onBackground = animar(destino.onBackground),
        surface = animar(destino.surface),
        onSurface = animar(destino.onSurface),
        surfaceVariant = animar(destino.surfaceVariant),
        onSurfaceVariant = animar(destino.onSurfaceVariant),
        surfaceContainer = animar(destino.surfaceContainer),
        surfaceContainerLow = animar(destino.surfaceContainerLow),
        surfaceContainerHigh = animar(destino.surfaceContainerHigh),
        surfaceContainerHighest = animar(destino.surfaceContainerHighest),
        outline = animar(destino.outline),
        error = animar(destino.error),
        onError = animar(destino.onError),
        errorContainer = animar(destino.errorContainer),
        onErrorContainer = animar(destino.onErrorContainer)
    )
}

@Composable
private fun animar(color: Color): Color = animateColorAsState(color, tween(500), label = "colorTema").value
