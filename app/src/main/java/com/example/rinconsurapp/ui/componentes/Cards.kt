package com.example.rinconsurapp.ui.componentes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun KpiCard(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelMedium)
            Text(valor, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun animada(objetivo: Float): Float {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(objetivo) { t = objetivo }
    return animateFloatAsState(t, tween(800), label = "barra").value
}

@Composable
fun BarraFlujo(titulo: String, transito: Int, ingresos: Int) {
    val frac = if (ingresos == 0) 0f else transito / ingresos.toFloat()
    val a = animada(frac)
    val pct = (frac * 100).roundToInt()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(titulo)
            Text("Tránsito $pct% · Compra ${100 - pct}%", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp))
            .background(MaterialTheme.colorScheme.primary)) {
            Box(Modifier.fillMaxWidth(a).fillMaxHeight().background(MaterialTheme.colorScheme.tertiary))
        }
    }
}

@Composable
fun BarraSimple(titulo: String, valor: Int, fraccion: Float) {
    val a = animada(fraccion)
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(titulo); Text("$valor", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(a).fillMaxHeight().background(MaterialTheme.colorScheme.secondary))
        }
    }
}
