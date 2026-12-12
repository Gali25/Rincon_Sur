package com.example.rinconsurapp.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.ui.componentes.FormTextField
import com.example.rinconsurapp.viewmodel.RecuperarContrasenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarContrasenaScreen(
    onVolver: () -> Unit,
    onRestablecida: () -> Unit,
    viewModel: RecuperarContrasenaViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            Toast.makeText(context, "Contraseña restablecida. Ya puedes iniciar sesión", Toast.LENGTH_LONG).show()
            onRestablecida()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña", fontWeight = FontWeight.SemiBold) },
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
                .padding(16.dp)
        ) {
            AnimatedContent(
                targetState = estado.paso,
                transitionSpec = {
                    (slideInHorizontally(tween(300)) { it } + fadeIn(tween(300))) togetherWith
                            (slideOutHorizontally(tween(300)) { -it } + fadeOut(tween(300)))
                },
                label = "pasoRecuperacion"
            ) { paso ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (paso == 1) {
                        Text(
                            "Ingresa el email de tu cuenta y te generaremos un código de verificación.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        FormTextField(
                            value = estado.email,
                            onValueChange = viewModel::onEmailChange,
                            label = "Email",
                            leadingIcon = Icons.Filled.Email,
                            error = estado.emailError,
                            keyboardType = KeyboardType.Email
                        )
                        MensajeError(estado.mensajeError)
                        Button(
                            onClick = viewModel::solicitarCodigo,
                            enabled = estado.puedeSolicitar,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (estado.cargando) "Enviando..." else "Enviar código")
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Código de verificación (modo demostración)", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    estado.codigoDemo ?: "",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Esta app no tiene servidor de correo; en producción el código llegaría a tu email. Vale 15 minutos.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        FormTextField(
                            value = estado.codigo,
                            onValueChange = viewModel::onCodigoChange,
                            label = "Código de 6 dígitos",
                            leadingIcon = Icons.Filled.Lock,
                            error = estado.codigoError,
                            keyboardType = KeyboardType.Number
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
                            label = "Confirmar contraseña",
                            leadingIcon = Icons.Filled.Lock,
                            error = estado.confirmacionError,
                            keyboardType = KeyboardType.Password,
                            password = true
                        )
                        MensajeError(estado.mensajeError)
                        Button(
                            onClick = viewModel::restablecer,
                            enabled = estado.puedeRestablecer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (estado.cargando) "Guardando..." else "Restablecer contraseña")
                        }
                        TextButton(onClick = viewModel::volverAlPaso1, modifier = Modifier.fillMaxWidth()) {
                            Text("Usar otro email")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MensajeError(mensaje: String?) {
    if (mensaje != null) {
        Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}
