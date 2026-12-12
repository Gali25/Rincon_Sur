package com.example.rinconsurapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.ui.theme.BrandBlue
import com.example.rinconsurapp.ui.theme.BrandDark
import com.example.rinconsurapp.ui.theme.BrandOrange
import com.example.rinconsurapp.ui.theme.BrandTeal
import com.example.rinconsurapp.ui.theme.RinconSurAppTheme
import com.example.rinconsurapp.viewmodel.RegistroPersonalUiState
import com.example.rinconsurapp.viewmodel.RegistroPersonalViewModel

@Composable
fun RegistroPersonalScreen(
    onVolver: () -> Unit,
    viewModel: RegistroPersonalViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    RegistroPersonalContent(
        estado = estado,
        onNombreChange = viewModel::onNombreChange,
        onEmailChange = viewModel::onEmailChange,
        onContrasenaChange = viewModel::onContrasenaChange,
        onConfirmacionChange = viewModel::onConfirmacionChange,
        onRegistrar = viewModel::registrar,
        onVolver = onVolver,
        onRegistrarOtro = viewModel::limpiarFormulario,
        onIrAlLogin = {
            viewModel.limpiarFormulario()
            onVolver()
        }
    )
}

@Composable
fun RegistroPersonalContent(
    estado: RegistroPersonalUiState,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onContrasenaChange: (String) -> Unit,
    onConfirmacionChange: (String) -> Unit,
    onRegistrar: () -> Unit,
    onVolver: () -> Unit,
    onRegistrarOtro: () -> Unit = {},
    onIrAlLogin: () -> Unit = {}
) {
    var mostrarContrasena by rememberSaveable { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val colorCampos = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandTeal,
        focusedLabelColor = BrandTeal,
        focusedLeadingIconColor = BrandTeal,
        cursorColor = BrandTeal,
        focusedTextColor = BrandDark,
        unfocusedTextColor = BrandDark,
        unfocusedBorderColor = Color(0xFFCBD5E1),
        unfocusedLeadingIconColor = Color(0xFF64748B),
        unfocusedLabelColor = Color(0xFF64748B),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xFFF8FAFC)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandDark, BrandBlue, BrandTeal)))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = (-50).dp)
                .size(240.dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-90).dp, y = (-120).dp)
                .size(200.dp)
                .background(BrandOrange.copy(alpha = 0.12f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .size(220.dp)
                .background(Color.White.copy(alpha = 0.06f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onVolver, enabled = !estado.cargando) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al login",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(14.dp, CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = BrandBlue,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Registrar personal",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Crea la cuenta de un nuevo integrante de la tienda",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 6 }
            ) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = estado.nombre,
                            onValueChange = onNombreChange,
                            label = { Text("Nombre completo") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = colorCampos,
                            enabled = !estado.cargando,
                            isError = estado.nombreError != null,
                            supportingText = estado.nombreError?.let { e -> { Text(e) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.email,
                            onValueChange = onEmailChange,
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = colorCampos,
                            enabled = !estado.cargando,
                            isError = estado.emailError != null,
                            supportingText = estado.emailError?.let { e -> { Text(e) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.contraseña,
                            onValueChange = onContrasenaChange,
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                                    Icon(
                                        imageVector = if (mostrarContrasena) Icons.Filled.VisibilityOff
                                        else Icons.Filled.Visibility,
                                        contentDescription = if (mostrarContrasena) "Ocultar contraseña"
                                        else "Mostrar contraseña"
                                    )
                                }
                            },
                            visualTransformation = if (mostrarContrasena) VisualTransformation.None
                            else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = colorCampos,
                            enabled = !estado.cargando,
                            isError = estado.contraseñaError != null,
                            supportingText = estado.contraseñaError?.let { e -> { Text(e) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.confirmacion,
                            onValueChange = onConfirmacionChange,
                            label = { Text("Confirmar contraseña") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            visualTransformation = if (mostrarContrasena) VisualTransformation.None
                            else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = colorCampos,
                            enabled = !estado.cargando,
                            isError = estado.confirmacionError != null,
                            supportingText = estado.confirmacionError?.let { e -> { Text(e) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onRegistrar() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (estado.mensajeError != null) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null)
                                    Text(estado.mensajeError, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        val fondoBoton = if (estado.puedeEnviar)
                            Brush.horizontalGradient(listOf(BrandBlue, BrandTeal))
                        else SolidColor(Color(0xFFE2E8F0))
                        val colorTexto = if (estado.puedeEnviar) Color.White else Color(0xFF94A3B8)

                        Button(
                            onClick = onRegistrar,
                            enabled = estado.puedeEnviar && !estado.cargando,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = colorTexto
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(fondoBoton),
                                contentAlignment = Alignment.Center
                            ) {
                                if (estado.cargando) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.PersonAdd,
                                            contentDescription = null,
                                            tint = colorTexto,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "Registrar",
                                            color = colorTexto,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onVolver, enabled = !estado.cargando) {
                Text(
                    "¿Ya tienes cuenta? Volver al login",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (estado.exito) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = BrandTeal,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("Personal registrado") },
            text = { Text("La cuenta de ${estado.nombre.trim()} quedó creada. Ya puede iniciar sesión con su email.") },
            confirmButton = {
                TextButton(onClick = onIrAlLogin) { Text("Ir al login") }
            },
            dismissButton = {
                TextButton(onClick = onRegistrarOtro) { Text("Registrar otro") }
            }
        )
    }
}

@Preview(showBackground = true, name = "Registro personal vacío")
@Composable
private fun RegistroPersonalPreviewVacio() {
    RinconSurAppTheme(dynamicColor = false) {
        RegistroPersonalContent(
            RegistroPersonalUiState(), {}, {}, {}, {}, {}, {}
        )
    }
}

@Preview(showBackground = true, name = "Registro personal con error")
@Composable
private fun RegistroPersonalPreviewError() {
    RinconSurAppTheme(dynamicColor = false) {
        RegistroPersonalContent(
            estado = RegistroPersonalUiState(
                nombre = "María Pérez",
                email = "personal@rinconsur.cl",
                contraseña = "123456",
                confirmacion = "123456",
                puedeEnviar = true,
                mensajeError = "Ese email ya está registrado"
            ),
            onNombreChange = {}, onEmailChange = {}, onContrasenaChange = {},
            onConfirmacionChange = {}, onRegistrar = {}, onVolver = {}
        )
    }
}
