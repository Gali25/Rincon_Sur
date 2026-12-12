package com.example.rinconsurapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.model.Acceso
import com.example.rinconsurapp.model.Accesos
import com.example.rinconsurapp.model.Clima
import com.example.rinconsurapp.model.RangosEtarios
import com.example.rinconsurapp.model.TipoFlujo
import com.example.rinconsurapp.ui.theme.RinconSurAppTheme
import com.example.rinconsurapp.viewmodel.RegistroFlujoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegistroFlujoScreen(
    onCerrarSesion: () -> Unit,
    onVerDetalle: () -> Unit,
    puedeVerDetalle: Boolean = true,
    onVolver: (() -> Unit)? = null,
    viewModel: RegistroFlujoViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let { texto ->
            scope.launch { snackbarHostState.showSnackbar(texto) }
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Registro de flujo", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    onVolver?.let { volver ->
                        IconButton(onClick = volver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.sincronizar()
                        viewModel.cargarClima()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            if (estado.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            ClimaCard(clima = estado.clima)

            ResumenSesion(
                total = estado.total,
                transito = estado.totalTransito,
                compra = estado.totalCompra,
                onClick = { if (puedeVerDetalle) onVerDetalle() }
            )

            Seccion(titulo = "1. Acceso", error = estado.accesoError) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Accesos.lista.forEach { acceso ->
                        AccesoItem(
                            acceso = acceso,
                            seleccionado = acceso.id == estado.accesoId,
                            onClick = { viewModel.onAccesoChange(acceso.id) }
                        )
                    }
                }
            }

            Seccion(titulo = "2. Tipo de flujo") {
                val tipos = listOf(TipoFlujo.TRANSITO, TipoFlujo.COMPRA)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tipos.forEachIndexed { index, tipo ->
                        SegmentedButton(
                            selected = tipo == estado.tipoFlujo,
                            onClick = { viewModel.onTipoFlujoChange(tipo) },
                            shape = SegmentedButtonDefaults.itemShape(index, tipos.size),
                            label = { Text(TipoFlujo.etiqueta(tipo)) }
                        )
                    }
                }
            }

            Seccion(titulo = "3. Rango etario", error = estado.rangoError) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RangosEtarios.lista.forEach { rango ->
                        FilterChip(
                            selected = rango == estado.rangoEtario,
                            onClick = { viewModel.onRangoChange(rango) },
                            label = { Text(rango) }
                        )
                    }
                }
            }

            Button(
                onClick = viewModel::registrar,
                enabled = !estado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null)
                Text(
                    text = "Registrar persona",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun Seccion(
    titulo: String,
    error: String? = null,
    contenido: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        contenido()
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccesoItem(
    acceso: Acceso,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = if (seleccionado) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = seleccionado, onClick = null, modifier = Modifier.padding(horizontal = 8.dp))
            Column {
                Text(acceso.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    acceso.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumenSesion(total: Int, transito: Int, compra: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Dato(valor = total, etiqueta = "Total")
                Dato(valor = transito, etiqueta = "Tránsito")
                Dato(valor = compra, etiqueta = "Compra")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ver detalle", style = MaterialTheme.typography.labelLarge)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

/** Datos de la API externa (Open-Meteo). Si no hay datos, la tarjeta simplemente no se muestra. */
@Composable
private fun ClimaCard(clima: Clima?) {
    if (clima == null) return
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Clima en Santiago ahora",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${clima.temperaturaC.toInt()}°C · ${clima.descripcion}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Viento ${clima.vientoKmh.toInt()} km/h",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun Dato(valor: Int, etiqueta: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true, name = "Registro de flujo")
@Composable
private fun RegistroFlujoPreview() {
    RinconSurAppTheme(dynamicColor = false) {
        RegistroFlujoScreen(onCerrarSesion = {}, onVerDetalle = {})
    }
}
