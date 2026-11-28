package cl.duoc.agronutri.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.data.AnalisisEntity
import cl.duoc.agronutri.data.EstadoPrograma
import cl.duoc.agronutri.data.PlanEntity
import cl.duoc.agronutri.data.ProgramaEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanesScreen(
    vm: PlanesViewModel,
    onNuevo: () -> Unit,
    onAbrir: (String) -> Unit,
    onCatalogo: () -> Unit,
    onAjustes: () -> Unit
) {
    val planes by vm.planes.collectAsState()
    val analisis by vm.analisis.collectAsState()
    val programas by vm.programas.collectAsState()
    val enLinea by vm.enLinea.collectAsState()
    var busqueda by rememberSaveable { mutableStateOf("") }
    // El botón flotante entra con rebote un instante después de abrir la pantalla.
    var mostrarFab by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrarFab = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis predios") },
                actions = {
                    TextButton(onClick = onCatalogo) { Text("Fertilizantes") }
                    IconButton(onClick = onAjustes) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = mostrarFab,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
            ) {
                val interaccion = remember { MutableInteractionSource() }
                ExtendedFloatingActionButton(
                    onClick = onNuevo,
                    interactionSource = interaccion,
                    modifier = Modifier.efectoPresion(interaccion)
                ) {
                    Text("+ Nuevo predio")
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {

            BannerConexion(enLinea)

            AnimatedContent(
                targetState = planes.isEmpty(),
                transitionSpec = { transicionSuave() },
                label = "vacioOLista"
            ) { vacio ->
                if (vacio) {
                    EstadoVacio(onNuevo)
                } else {
                    val filtrados = planes.filter {
                        it.predio.contains(busqueda, ignoreCase = true) ||
                            it.cuartel.contains(busqueda, ignoreCase = true) ||
                            it.cultivo.contains(busqueda, ignoreCase = true)
                    }

                    LazyColumn(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "buscador") {
                            OutlinedTextField(
                                value = busqueda,
                                onValueChange = { busqueda = it },
                                label = { Text("Buscar predio, sector o cultivo") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().aparecer()
                            )
                        }
                        if (filtrados.isEmpty()) {
                            item(key = "sinResultados") {
                                Text(
                                    "No hay predios que coincidan con la búsqueda.",
                                    modifier = Modifier.animateItem().aparecer()
                                )
                            }
                        }
                        itemsIndexed(filtrados, key = { _, plan -> plan.id }) { indice, plan ->
                            // animateItem: las tarjetas se reordenan, entran y salen suavemente al filtrar.
                            PlanCard(
                                plan,
                                analisis,
                                programas,
                                modifier = Modifier.animateItem().aparecer(indice + 1)
                            ) { onAbrir(plan.id) }
                        }
                        item(key = "espacio") { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerConexion(enLinea: Boolean) {
    // El aviso se despliega o se recoge cuando cambia la conexión.
    AnimatedVisibility(
        visible = !enLinea,
        enter = expandVertically(tween(Movimiento.NORMAL)) + fadeIn(tween(Movimiento.NORMAL)),
        exit = shrinkVertically(tween(Movimiento.NORMAL)) + fadeOut(tween(Movimiento.RAPIDO))
    ) {
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.latido())
                Spacer(Modifier.width(8.dp))
                Text("Sin conexión: todo se guarda en el teléfono.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EstadoVacio(onNuevo: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌾", style = MaterialTheme.typography.displaySmall, modifier = Modifier.aparecer(0).latido())
        Text("Aún no tienes predios", style = MaterialTheme.typography.titleLarge, modifier = Modifier.aparecer(1))
        Text(
            "Crea el primero para registrar análisis y calcular tu programa de fertirriego.",
            modifier = Modifier.aparecer(2)
        )
        Spacer(Modifier.height(16.dp))
        val interaccion = remember { MutableInteractionSource() }
        Button(
            onClick = onNuevo,
            interactionSource = interaccion,
            modifier = Modifier.aparecer(3).efectoPresion(interaccion)
        ) { Text("Crear mi primer predio") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanCard(
    plan: PlanEntity,
    analisis: List<AnalisisEntity>,
    programas: List<ProgramaEntity>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val susAnalisis = analisis.filter { it.planId == plan.id }
    val susProgramas = programas.filter { it.planId == plan.id }
    val tieneValidado = susProgramas.any { it.estado == EstadoPrograma.VALIDADO }

    val interaccion = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth().efectoPresion(interaccion)
    ) {
        Row(Modifier.padding(16.dp).animateContentSize(), verticalAlignment = Alignment.Top) {
            Column {
                Text(plan.predio, style = MaterialTheme.typography.titleMedium)
                Text("${plan.cuartel} · ${plan.cultivo} · ${plan.etapaFenologica}")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimatedContent(
                        targetState = susAnalisis.isEmpty(),
                        transitionSpec = { transicionRebote() },
                        label = "etiquetaAnalisis"
                    ) { sinAnalisis ->
                        if (sinAnalisis) {
                            EtiquetaAmbar("Sin análisis")
                        } else {
                            EtiquetaVerde("Con análisis")
                        }
                    }
                    val estadoPrograma = when {
                        tieneValidado -> 2
                        susProgramas.isNotEmpty() -> 1
                        else -> 0
                    }
                    AnimatedContent(
                        targetState = estadoPrograma,
                        transitionSpec = { transicionRebote() },
                        label = "etiquetaPrograma"
                    ) { estado ->
                        when (estado) {
                            2 -> EtiquetaVerde("Programa validado")
                            1 -> EtiquetaAmbar("Programa por validar")
                            else -> Spacer(Modifier.width(0.dp))
                        }
                    }
                }
            }
        }
    }
}
