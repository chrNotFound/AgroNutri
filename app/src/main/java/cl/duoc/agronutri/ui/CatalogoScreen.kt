package cl.duoc.agronutri.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.agronutri.domain.Catalogo

@Composable
fun CatalogoScreen(onAtras: () -> Unit) {
    Scaffold(topBar = { BarraAtras("Catálogo", onAtras) }) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tituloFertilizantes") {
                Text("Fertilizantes comerciales", style = MaterialTheme.typography.titleLarge, modifier = Modifier.aparecer(0))
            }
            itemsIndexed(Catalogo.fertilizantes, key = { _, f -> f.nombre }) { indice, f ->
                Card(Modifier.fillMaxWidth().aparecer(indice + 1)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(f.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("Aporta: ${f.nutriente}")
                        Text("Composición: ${f.composicion}")
                    }
                }
            }

            item(key = "tituloCultivos") {
                Text(
                    "Requerimiento base por cultivo (kg/ha)",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.aparecer(Catalogo.fertilizantes.size + 1)
                )
            }
            itemsIndexed(Catalogo.cultivos, key = { _, c -> c }) { indice, cultivo ->
                val r = Catalogo.requerimientoBase(cultivo)
                Card(Modifier.fillMaxWidth().aparecer(Catalogo.fertilizantes.size + indice + 2)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(cultivo, style = MaterialTheme.typography.titleMedium)
                        Text("N ${r.n.fmt()} · P ${r.p.fmt()} · K ${r.k.fmt()} · Ca ${r.ca.fmt()} · Mg ${r.mg.fmt()}")
                    }
                }
            }

            item(key = "nota") {
                Text(
                    "Datos ficticios y referenciales para pruebas académicas.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.aparecer(Movimiento.MAX_CASCADA)
                )
            }
        }
    }
}
