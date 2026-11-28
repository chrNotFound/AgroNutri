package cl.duoc.agronutri.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.data.Perfil
import kotlinx.coroutines.launch

@Composable
fun AjustesScreen(
    tema: Int,
    perfil: String,
    servidor: String,
    onTema: (Int) -> Unit,
    onPerfil: (String) -> Unit,
    onProbar: suspend (String) -> String,
    onAtras: () -> Unit
) {
    val nombresTema = listOf("Según el sistema", "Claro", "Oscuro")
    val perfiles = listOf(Perfil.AGRICULTOR, Perfil.ASESOR)

    var direccion by remember(servidor) { mutableStateOf(servidor) }
    var resultado by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { BarraAtras("Ajustes", onAtras) }) { pad ->
        Column(
            modifier = Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(Modifier.aparecer(0), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipsSelector(
                    titulo = "Mi perfil",
                    opciones = perfiles,
                    seleccion = perfil,
                    etiqueta = { if (it == Perfil.ASESOR) "Asesor / técnico" else "Agricultor / productor" }
                ) { onPerfil(it) }
            }
            AnimatedContent(perfil, transitionSpec = { transicionRebote() }, label = "iconoPerfil") { p ->
                Text(
                    (if (p == Perfil.ASESOR) "🧑‍🔬 " else "🧑‍🌾 ") +
                            "El asesor puede verificar análisis y validar programas.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Column(Modifier.aparecer(1), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipsSelector(
                    titulo = "Tema",
                    opciones = nombresTema,
                    seleccion = nombresTema[tema]
                ) { onTema(nombresTema.indexOf(it)) }
            }

            Column(Modifier.aparecer(2), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Servidor", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = { Text("Dirección (ej: 192.168.1.50:8080)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        scope.launch {
                            resultado = "Probando…"
                            resultado = onProbar(direccion)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar y probar conexión")
                }
                if (resultado.isNotEmpty()) {
                    Text(resultado, style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                "AgroNutri 1.0 · Datos simulados para pruebas académicas.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 24.dp).aparecer(3)
            )
        }
    }
}