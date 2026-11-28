package cl.duoc.agronutri.ui

import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.data.EstadoPrograma
import cl.duoc.agronutri.data.Perfil
import cl.duoc.agronutri.data.TipoMuestra
import cl.duoc.agronutri.domain.CalculadoraFertirriego

@Composable
fun ProgramaScreen(vm: DetallePlanViewModel, perfil: String, onAtras: () -> Unit) {
    val context = LocalContext.current
    val plan by vm.plan.collectAsState()
    val analisis by vm.analisis.collectAsState()
    var observacion by rememberSaveable { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }

    val p = plan
    if (p == null) {
        Scaffold(topBar = { BarraAtras("Programa", onAtras) }) { pad ->
            Row(Modifier.padding(pad).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Calculando programa…")
            }
        }
        return
    }

    val suelo = analisis.firstOrNull { it.tipo == TipoMuestra.SUELO }
    val agua = analisis.firstOrNull { it.tipo == TipoMuestra.AGUA }
    val programa = CalculadoraFertirriego.calcular(p.cultivo, p.etapaFenologica, suelo, agua)
    val esAsesor = perfil == Perfil.ASESOR
    val textoCompartir = programa.comoTexto(p.cultivo, p.etapaFenologica, p.predio, p.cuartel)
    // Al abrir la pantalla, la tarjeta de alertas tiembla una vez para llamar la atención.
    var avisoAlertas by remember { mutableStateOf(0) }
    LaunchedEffect(programa.alertas.size) {
        if (programa.alertas.isNotEmpty()) {
            kotlinx.coroutines.delay(600)
            avisoAlertas++
        }
    }

    Scaffold(
        topBar = {
            BarraAtras("Programa de fertirriego", onAtras) {
                IconButton(onClick = { compartirTexto(context, textoCompartir) }) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir programa")
                }
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "resumen") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth().aparecer(0)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Esta semana aplica", style = MaterialTheme.typography.titleLarge)
                        for (linea in programa.lineas) {
                            // Las dosis "cuentan" desde 0 hasta su valor.
                            val kg = numeroAnimado(linea.kgProductoPorAplicacion)
                            Text("• ${linea.nutriente}: ${kg.fmt()} kg/ha de ${linea.fertilizante}")
                        }
                        Text(programa.frecuencia, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item(key = "base") {
                var base = if (suelo != null) {
                    "Ajustado con tu análisis de suelo del ${suelo.creadoEn.fecha()}."
                } else {
                    "Sin análisis de suelo: se usan las dosis base de la etapa."
                }
                if (agua != null) {
                    base += " Se consideró el análisis de agua del ${agua.creadoEn.fecha()} para las alertas."
                }
                Text(base, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.aparecer(1))
            }

            if (programa.alertas.isNotEmpty()) {
                item(key = "alertas") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth().aparecer(2).sacudir(avisoAlertas)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚠", style = MaterialTheme.typography.titleMedium, modifier = Modifier.latido())
                                Spacer(Modifier.width(8.dp))
                                Text("Alertas", style = MaterialTheme.typography.titleMedium)
                            }
                            for (alerta in programa.alertas) {
                                Text("• $alerta")
                            }
                        }
                    }
                }
            }

            itemsIndexed(programa.lineas, key = { _, linea -> linea.nutriente }) { indice, linea ->
                val kgNutriente = numeroAnimado(linea.kgNutrienteHa)
                val kgTotal = numeroAnimado(linea.kgProductoTotal)
                val kgAplicacion = numeroAnimado(linea.kgProductoPorAplicacion)
                Card(Modifier.fillMaxWidth().animateItem().aparecer(indice + 3)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${linea.nutriente} · ${linea.fertilizante}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            EtiquetaNivel(linea.nivel)
                        }
                        Text("Nutriente necesario: ${kgNutriente.fmt()} kg/ha")
                        Text("Producto en toda la etapa: ${kgTotal.fmt()} kg/ha")
                        Text(
                            "Por aplicación: ${kgAplicacion.fmt()} kg/ha",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(linea.observacion, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item(key = "aviso") {
                Text(
                    "Valores referenciales (versión beta). No reemplazan la recomendación de un asesor. " +
                        "No se descuentan los aportes cruzados de nitrógeno de otros fertilizantes.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.aparecer(8)
                )
            }

            if (esAsesor) {
                item(key = "observacion") {
                    OutlinedTextField(
                        value = observacion,
                        onValueChange = { observacion = it },
                        label = { Text("Observación del asesor (opcional)") },
                        modifier = Modifier.fillMaxWidth().aparecer(8)
                    )
                }
                item(key = "validar") {
                    val interaccion = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (!guardando) {
                                guardando = true
                                vm.guardarPrograma(p, programa, EstadoPrograma.VALIDADO, observacion) {
                                    Toast.makeText(context, "Programa validado y guardado", Toast.LENGTH_SHORT).show()
                                    onAtras()
                                }
                            }
                        },
                        interactionSource = interaccion,
                        modifier = Modifier.fillMaxWidth().aparecer(8).efectoPresion(interaccion)
                    ) { ContenidoBotonCarga("Validar y emitir recomendación", guardando) }
                }
            } else {
                item(key = "enviar") {
                    val interaccion = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            if (!guardando) {
                                guardando = true
                                vm.guardarPrograma(p, programa, EstadoPrograma.PENDIENTE, "") {
                                    Toast.makeText(context, "Programa guardado. Queda pendiente de validación", Toast.LENGTH_SHORT).show()
                                    onAtras()
                                }
                            }
                        },
                        interactionSource = interaccion,
                        modifier = Modifier.fillMaxWidth().aparecer(8).efectoPresion(interaccion)
                    ) { ContenidoBotonCarga("Guardar y enviar a validación del asesor", guardando) }
                }
            }
            item(key = "compartir") {
                val interaccion = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = { compartirTexto(context, textoCompartir) },
                    interactionSource = interaccion,
                    modifier = Modifier.fillMaxWidth().aparecer(8).efectoPresion(interaccion)
                ) { Text("Compartir por WhatsApp o correo") }
            }
        }
    }
}
