package cl.duoc.agronutri.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animaciones reutilizables de AgroNutri.
 * Todas usan Jetpack Compose Animation (incluida en el BOM de Compose).
 */
object Movimiento {
    const val RAPIDO = 180
    const val NORMAL = 300
    const val LENTO = 450

    /** Retraso entre elementos de una lista al aparecer en cascada. */
    const val CASCADA = 60

    /** Máximo de elementos que esperan en la cascada, para que la lista no tarde en aparecer. */
    const val MAX_CASCADA = 8
}

/**
 * Hace que el elemento aparezca subiendo y con fundido la primera vez que se dibuja.
 * [indice] sirve para crear un efecto en cascada en listas.
 */
fun Modifier.aparecer(indice: Int = 0): Modifier = composed {
    val alfa = remember { Animatable(0f) }
    val desplazamiento = remember { Animatable(40f) }
    LaunchedEffect(Unit) {
        delay((indice.coerceIn(0, Movimiento.MAX_CASCADA) * Movimiento.CASCADA).toLong())
        launch { alfa.animateTo(1f, tween(Movimiento.LENTO, easing = FastOutSlowInEasing)) }
        desplazamiento.animateTo(
            0f,
            spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
        )
    }
    graphicsLayer {
        alpha = alfa.value
        translationY = desplazamiento.value * density
    }
}

/**
 * Efecto de "presión": el elemento se achica un poco mientras se mantiene presionado.
 * Se usa junto con el mismo [interaccion] que recibe la tarjeta o el botón.
 */
fun Modifier.efectoPresion(interaccion: MutableInteractionSource): Modifier = composed {
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "escalaPresion"
    )
    graphicsLayer {
        scaleX = escala
        scaleY = escala
    }
}

/** Latido suave y continuo para llamar la atención (por ejemplo, el paso "Siguiente"). */
fun Modifier.latido(activo: Boolean = true): Modifier = composed {
    if (!activo) {
        this
    } else {
        val transicion = rememberInfiniteTransition(label = "latido")
        val escala by transicion.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "escalaLatido"
        )
        graphicsLayer {
            scaleX = escala
            scaleY = escala
        }
    }
}

/**
 * Sacudida horizontal. Cada vez que [disparo] aumenta el elemento tiembla, siempre que [activo]
 * sea verdadero en ese momento. Útil para avisar errores en formularios.
 */
fun Modifier.sacudir(disparo: Int, activo: Boolean = true): Modifier = composed {
    val desplazamiento = remember { Animatable(0f) }
    val activoActual by rememberUpdatedState(activo)
    LaunchedEffect(disparo) {
        if (disparo > 0 && activoActual) {
            for (x in listOf(14f, -12f, 9f, -6f, 3f, 0f)) {
                desplazamiento.animateTo(x, tween(45))
            }
        }
    }
    graphicsLayer { translationX = desplazamiento.value * density }
}

/** Transición estándar entre dos contenidos: el nuevo entra subiendo y el anterior sale con fundido. */
fun <S> AnimatedContentTransitionScope<S>.transicionSuave(): ContentTransform =
    (fadeIn(tween(Movimiento.NORMAL)) + slideInVertically(tween(Movimiento.NORMAL)) { it / 4 })
        .togetherWith(fadeOut(tween(Movimiento.RAPIDO)) + slideOutVertically(tween(Movimiento.RAPIDO)) { -it / 4 })

/** Transición con rebote de escala, pensada para íconos y etiquetas que cambian de estado. */
fun <S> AnimatedContentTransitionScope<S>.transicionRebote(): ContentTransform =
    (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn())
        .togetherWith(scaleOut(tween(Movimiento.RAPIDO)) + fadeOut(tween(Movimiento.RAPIDO)))

/**
 * Texto de botón que cambia a un indicador de carga mientras [cargando] es verdadero.
 */
@Composable
fun ContenidoBotonCarga(texto: String, cargando: Boolean, textoCargando: String = "Guardando…") {
    AnimatedContent(
        targetState = cargando,
        transitionSpec = { transicionSuave() },
        label = "botonCarga"
    ) { estaCargando ->
        if (estaCargando) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
                Spacer(Modifier.width(10.dp))
                Text(textoCargando)
            }
        } else {
            Text(texto)
        }
    }
}

/**
 * Número que se anima contando desde 0 hasta [valor] la primera vez,
 * y luego desde el valor anterior cuando cambia.
 */
@Composable
fun numeroAnimado(valor: Double, duracion: Int = 900): Double {
    val animado = remember { Animatable(0f) }
    LaunchedEffect(valor) {
        animado.animateTo(valor.toFloat(), tween(duracion, easing = FastOutSlowInEasing))
    }
    return animado.value.toDouble()
}
