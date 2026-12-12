package com.example.rinconsurapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.ui.componentes.FormTextField
import com.example.rinconsurapp.viewmodel.PerfilViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(estado.rol.etiqueta, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(estado.rol.descripcion, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Text("Datos personales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = estado.nombre,
                onValueChange = viewModel::onNombreChange,
                label = "Nombre",
                leadingIcon = Icons.Filled.Person,
                error = estado.nombreError,
                keyboardType = KeyboardType.Text
            )
            FormTextField(
                value = estado.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                leadingIcon = Icons.Filled.Email,
                error = estado.emailError,
                keyboardType = KeyboardType.Email
            )
            Button(
                onClick = viewModel::guardarPerfil,
                enabled = estado.puedeGuardarPerfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.guardandoPerfil) "Guardando..." else "Guardar cambios")
            }

            Spacer(Modifier.size(8.dp))
            Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = estado.contraseñaActual,
                onValueChange = viewModel::onActualChange,
                label = "Contraseña actual",
                leadingIcon = Icons.Filled.Lock,
                error = estado.actualError,
                keyboardType = KeyboardType.Password,
                password = true
            )
            FormTextField(
                value = estado.contraseñaNueva,
                onValueChange = viewModel::onNuevaChange,
                label = "Nueva contraseña",
                leadingIcon = Icons.Filled.Lock,
                error = estado.nuevaError,
                keyboardType = KeyboardType.Password,
                password = true
            )
            FormTextField(
                value = estado.confirmacion,
                onValueChange = viewModel::onConfirmacionChange,
                label = "Confirmar nueva contraseña",
                leadingIcon = Icons.Filled.Lock,
                error = estado.confirmacionError,
                keyboardType = KeyboardType.Password,
                password = true
            )
            Button(
                onClick = viewModel::cambiarContraseña,
                enabled = estado.puedeCambiarContraseña,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.cambiandoContraseña) "Cambiando..." else "Cambiar contraseña")
            }
        }
    }
}
