package com.example.rinconsurapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.rinconsurapp.ui.componentes.CompartirArchivo
import com.example.rinconsurapp.util.ReporteCsv
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.data.RegistroFlujoEntity
import com.example.rinconsurapp.model.Accesos
import com.example.rinconsurapp.model.RangosEtarios
import com.example.rinconsurapp.model.TipoFlujo
import com.example.rinconsurapp.viewmodel.RegistroFlujoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleFlujoScreen(
    onVolver: () -> Unit,
    puedeEditar: Boolean = true,
    puedeExportar: Boolean = false,
    viewModel: RegistroFlujoViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var registroAEditar by remember { mutableStateOf<RegistroFlujoEntity?>(null) }
    var registroAEliminar by remember { mutableStateOf<RegistroFlujoEntity?>(null) }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let { texto ->
            scope.launch { snackbarHostState.showSnackbar(texto) }
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detalle de registros", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (puedeExportar) {
                        IconButton(
                            onClick = {
                                CompartirArchivo.compartirCsv(
                                    context,
                                    "reporte_flujo.csv",
                                    ReporteCsv.construir(estado.registros)
                                )
                            },
                            enabled = estado.registros.isNotEmpty()
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Exportar reporte CSV")
                        }
                    }
                    IconButton(onClick = viewModel::sincronizar) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (estado.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (estado.registros.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros aún",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.registros, key = { it.id }) { registro ->
                        RegistroItemCard(
                            registro = registro,
                            dateFormat = dateFormat,
                            mostrarAcciones = puedeEditar,
                            onEditar = { registroAEditar = registro },
                            onEliminar = { registroAEliminar = registro }
                        )
                    }
                }
            }
        }
    }

    registroAEditar?.let { registro ->
        EditarRegistroDialog(
            registro = registro,
            onDismiss = { registroAEditar = null },
            onGuardar = { acceso, tipo, rango ->
                viewModel.actualizar(registro.id, acceso, tipo, rango)
                registroAEditar = null
            }
        )
    }

    registroAEliminar?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroAEliminar = null },
            title = { Text("Eliminar registro") },
            text = { Text("¿Seguro que quieres eliminar este registro? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(registro.id)
                    registroAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { registroAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun RegistroItemCard(
    registro: RegistroFlujoEntity,
    dateFormat: SimpleDateFormat,
    mostrarAcciones: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val acceso = Accesos.porId(registro.accesoId)?.nombre ?: "Acceso #${registro.accesoId}"
    val tipoFlujoTexto = TipoFlujo.etiqueta(registro.tipoFlujo)
    val fechaStr = dateFormat.format(Date(registro.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = acceso,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tipoFlujoTexto,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "Rango etario: ${registro.rangoEtario}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = fechaStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (mostrarAcciones) {
                    Row {
                        IconButton(onClick = onEditar) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar registro")
                        }
                        IconButton(onClick = onEliminar) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Eliminar registro",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditarRegistroDialog(
    registro: RegistroFlujoEntity,
    onDismiss: () -> Unit,
    onGuardar: (accesoId: Int, tipoFlujo: String, rangoEtario: String) -> Unit
) {
    var acceso by remember { mutableIntStateOf(registro.accesoId) }
    var tipo by remember { mutableStateOf(registro.tipoFlujo) }
    var rango by remember { mutableStateOf(registro.rangoEtario) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar registro") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Acceso", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Accesos.lista.forEach { a ->
                        FilterChip(
                            selected = a.id == acceso,
                            onClick = { acceso = a.id },
                            label = { Text(a.nombre) }
                        )
                    }
                }
                Text("Tipo de flujo", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(TipoFlujo.TRANSITO, TipoFlujo.COMPRA).forEach { t ->
                        FilterChip(
                            selected = t == tipo,
                            onClick = { tipo = t },
                            label = { Text(TipoFlujo.etiqueta(t)) }
                        )
                    }
                }
                Text("Rango etario", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RangosEtarios.lista.forEach { r ->
                        FilterChip(
                            selected = r == rango,
                            onClick = { rango = r },
                            label = { Text(r) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(acceso, tipo, rango) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
