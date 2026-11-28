package cl.duoc.agronutri.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.data.Perfil

@Composable
fun BienvenidaScreen(onElegir: (String) -> Unit) {
    // El brote "crece" con rebote al abrir la app.
    val escalaBrote = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        escalaBrote.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "🌱",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = escalaBrote.value
                    scaleY = escalaBrote.value
                }
                .latido()
        )
        Text("AgroNutri", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.aparecer(1))
        Text(
            "Registro y estimación nutricional en terreno, incluso sin internet.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.aparecer(2)
        )
        Spacer(Modifier.height(32.dp))
        Text("¿Cómo vas a usar la app?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.aparecer(3))
        Spacer(Modifier.height(12.dp))

        TarjetaPerfil(
            titulo = "Soy agricultor / productor",
            detalle = "Registro mis predios, análisis y fotos, y consulto mi programa.",
            indice = 4
        ) { onElegir(Perfil.AGRICULTOR) }
        Spacer(Modifier.height(12.dp))
        TarjetaPerfil(
            titulo = "Soy asesor / técnico agrónomo",
            detalle = "Verifico los análisis y valido las dosis que emite la app.",
            indice = 5
        ) { onElegir(Perfil.ASESOR) }
        Spacer(Modifier.height(24.dp))
        Text(
            "Puedes cambiarlo después en Ajustes.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.aparecer(6)
        )
    }
}

@Composable
private fun TarjetaPerfil(titulo: String, detalle: String, indice: Int, onClick: () -> Unit) {
    val interaccion = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = Modifier.fillMaxWidth().aparecer(indice).efectoPresion(interaccion)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text(detalle)
        }
    }
}
