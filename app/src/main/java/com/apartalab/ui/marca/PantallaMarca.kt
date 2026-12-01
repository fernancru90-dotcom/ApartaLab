package com.apartalab.ui.marca

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apartalab.R
import com.apartalab.ui.theme.ApartaLabTheme

/** Degradado de marca: el mismo azul del ícono y del splash. */
private val DegradadoMarca = Brush.verticalGradient(
    listOf(Color(0xFF2A6BC2), Color(0xFF15467F))
)

/**
 * Pantalla de marca que aparece justo después del splash del sistema.
 * Muestra el logotipo (el mismo calendario con palomita del ícono),
 * el nombre de la app y su lema, con una breve animación de entrada.
 */
@Composable
fun PantallaMarca(modifier: Modifier = Modifier) {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progreso.animateTo(1f, animationSpec = tween(durationMillis = 600))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DegradadoMarca),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .graphicsLayer {
                    alpha = progreso.value
                    val escala = 0.9f + 0.1f * progreso.value
                    scaleX = escala
                    scaleY = escala
                }
        ) {
            LogoApartaLab(tamano = 132.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lema),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Logotipo reutilizable: el calendario con palomita sobre un cuadro redondeado
 * con el degradado de marca. Se ve bien tanto en fondos claros como oscuros.
 */
@Composable
fun LogoApartaLab(tamano: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(RoundedCornerShape(tamano / 4))
            .background(DegradadoMarca),
        contentAlignment = Alignment.Center
    ) {
        // El dibujo del ícono ocupa el centro de un lienzo de 108 dp con márgenes,
        // por eso se amplía un poco y el recorte del cuadro elimina el sobrante.
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.descripcion_logo),
            modifier = Modifier.requiredSize(tamano * 1.5f)
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PantallaMarcaPreview() {
    ApartaLabTheme { PantallaMarca() }
}
