package cl.duoc.agronutri.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.data.EstadoPrograma
import cl.duoc.agronutri.data.Perfil
import cl.duoc.agronutri.data.ProgramaEntity

@Composable
fun HistorialScreen(vm: DetallePlanViewModel, perfil: String, onAtras: () -> Unit) {
    val context = LocalContext.current
    val programas by vm.programas.collectAsState()
    var programaAValidar by remember { mutableStateOf<ProgramaEntity?>(null) }
    var observacion by remember { mutableStateOf("") }
    val esAsesor = perfil == Perfil.ASESOR

    Scaffold(topBar = { BarraAtras("Historial de programas", onAtras) }) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (programas.isEmpty()) {
                item(key = "vacio") {
                    Text("Aún no hay programas guardados para este predio.", modifier = Modifier.animateItem().aparecer())
                }
            }
            itemsIndexed(programas, key = { _, prog -> prog.id }) { indice, prog ->
                Card(Modifier.fillMaxWidth().animateItem().aparecer(indice)) {
                    // animateContentSize: la tarjeta crece suavemente cuando aparece la observación del asesor.
                    Column(
                        Modifier.padding(16.dp).animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${prog.cultivo} · ${prog.etapa}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedContent(
                                targetState = prog.estado == EstadoPrograma.VALIDADO,
                                transitionSpec = { transicionRebote() },
                                label = "estadoPrograma"
                            ) { validado ->
                                if (validado) {
                                    EtiquetaVerde("Validado")
                                } else {
                                    EtiquetaAmbar("Por validar")
                                }
                            }
                        }
                        Text(prog.creadoEn.fecha(), style = MaterialTheme.typography.bodySmall)
                        Text(prog.detalle)
                        if (prog.alertas.isNotBlank()) {
                            Text("Alertas:\n${prog.alertas}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (prog.observacionAsesor != null) {
                            Text("Asesor: ${prog.observacionAsesor}", style = MaterialTheme.typography.bodyMedium)
                        }
                        // El botón de validar desaparece con animación una vez validado.
                        AnimatedVisibility(visible = esAsesor && prog.estado == EstadoPrograma.PENDIENTE) {
                            val interaccion = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    observacion = ""
                                    programaAValidar = prog
                                },
                                interactionSource = interaccion,
                                modifier = Modifier.efectoPresion(interaccion)
                            ) { Text("Validar este programa") }
                        }
                        val interaccionCompartir = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = {
                                val texto = "AgroNutri · ${prog.cultivo} (${prog.etapa})\n${prog.detalle}"
                                compartirTexto(context, texto)
                            },
                            interactionSource = interaccionCompartir,
                            modifier = Modifier.efectoPresion(interaccionCompartir)
                        ) { Text("Compartir") }
                    }
                }
            }
        }
    }

    val aValidar = programaAValidar
    if (aValidar != null) {
        AlertDialog(
            onDismissRequest = { programaAValidar = null },
            title = { Text("Validar programa") },
            text = {
                OutlinedTextField(
                    value = observacion,
                    onValueChange = { observacion = it },
                    label = { Text("Observación (opcional)") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.validarPrograma(aValidar, observacion)
                    programaAValidar = null
                    Toast.makeText(context, "Programa validado", Toast.LENGTH_SHORT).show()
                }) { Text("Validar") }
            },
            dismissButton = {
                TextButton(onClick = { programaAValidar = null }) { Text("Cancelar") }
            }
        )
    }
}
