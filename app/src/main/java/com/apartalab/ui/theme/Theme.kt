package com.apartalab.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = SobrePrimario,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = SobreAzulContenedor,
    secondary = VerdeSecundario,
    onSecondary = SobreSecundario,
    secondaryContainer = VerdeContenedor,
    onSecondaryContainer = SobreVerdeContenedor,
    tertiary = AmbarTerciario,
    onTertiary = SobreTerciario,
    tertiaryContainer = AmbarContenedor,
    onTertiaryContainer = SobreAmbarContenedor,
    error = ErrorClaro,
    errorContainer = ErrorContenedorClaro,
    background = FondoClaro,
    onBackground = SobreFondoClaro,
    surface = FondoClaro,
    onSurface = SobreFondoClaro,
    surfaceVariant = SuperficieVarianteClara,
    onSurfaceVariant = SobreSuperficieVarianteClara,
    outline = ContornoClaro,
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulPrimarioOscuro,
    onPrimary = SobrePrimarioOscuro,
    primaryContainer = AzulContenedorOscuro,
    onPrimaryContainer = SobreAzulContenedorOscuro,
    secondary = VerdeSecundarioOscuro,
    onSecondary = SobreSecundarioOscuro,
    secondaryContainer = VerdeContenedorOscuro,
    onSecondaryContainer = SobreVerdeContenedorOscuro,
    tertiary = AmbarTerciarioOscuro,
    onTertiary = SobreTerciarioOscuro,
    tertiaryContainer = AmbarContenedorOscuro,
    onTertiaryContainer = SobreAmbarContenedorOscuro,
    error = ErrorOscuro,
    errorContainer = ErrorContenedorOscuro,
    background = FondoOscuro,
    onBackground = SobreFondoOscuro,
    surface = FondoOscuro,
    onSurface = SobreFondoOscuro,
    surfaceVariant = SuperficieVarianteOscura,
    onSurfaceVariant = SobreSuperficieVarianteOscura,
    outline = ContornoOscuro,
)

/**
 * Tema Material 3 de ApartaLab.
 * No se usa el color dinámico (Material You) para que la app conserve
 * siempre sus colores de marca, sin importar el fondo de pantalla del teléfono.
 */
@Composable
fun ApartaLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
