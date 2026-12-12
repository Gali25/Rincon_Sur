package com.example.rinconsurapp.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rinconsurapp.R
import com.example.rinconsurapp.ui.componentes.HuellaDigital
import com.example.rinconsurapp.ui.theme.BrandBlue
import com.example.rinconsurapp.ui.theme.BrandDark
import com.example.rinconsurapp.ui.theme.BrandOrange
import com.example.rinconsurapp.ui.theme.BrandTeal
import com.example.rinconsurapp.ui.theme.RinconSurAppTheme
import com.example.rinconsurapp.viewmodel.LoginUiState
import com.example.rinconsurapp.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginExitoso: () -> Unit,
    onIrARegistroPersonal: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            onLoginExitoso()
            viewModel.limpiarFormulario()
        }
    }

    val context = LocalContext.current
    val activity = context as? FragmentActivity

    val entrarConHuella = {
        if (!viewModel.hayUsuarioParaHuella()) {
            Toast.makeText(
                context,
                "Inicia sesión con tu contraseña al menos una vez para usar la huella",
                Toast.LENGTH_LONG
            ).show()
        } else if (activity != null && HuellaDigital.disponible(activity)) {
            HuellaDigital.autenticar(
                activity = activity,
                onExito = viewModel::iniciarConHuella,
                onError = { mensaje -> Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show() }
            )
        } else {
            Toast.makeText(context, "Este teléfono no tiene huella registrada", Toast.LENGTH_LONG).show()
        }
    }

    LoginContent(
        estado = estado,
        onEmailChange = viewModel::onEmailChange,
        onContrasenaChange = viewModel::onContrasenaChange,
        onEntrar = viewModel::iniciarSesion,
        onRegistrarPersonal = onIrARegistroPersonal,
        onEntrarConHuella = entrarConHuella,
        onOlvideContrasena = onOlvideContrasena
    )
}

@Composable
fun LoginContent(
    estado: LoginUiState,
    onEmailChange: (String) -> Unit,
    onContrasenaChange: (String) -> Unit,
    onEntrar: () -> Unit,
    onRegistrarPersonal: () -> Unit = {},
    onEntrarConHuella: () -> Unit = {},
    onOlvideContrasena: () -> Unit = {}
) {
    var mostrarContrasena by rememberSaveable { mutableStateOf(false) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val escalaLogo by animateFloatAsState(
        targetValue = if (visible) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "escalaLogo"
    )
    val pulso = rememberInfiniteTransition(label = "pulso")
    val escalaHalo by pulso.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escalaHalo"
    )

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
            .background(
                Brush.verticalGradient(listOf(BrandDark, BrandBlue, BrandTeal))
            )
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
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Logo con halo animado
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .graphicsLayer {
                        scaleX = escalaLogo
                        scaleY = escalaLogo
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer {
                            scaleX = escalaHalo
                            scaleY = escalaHalo
                            alpha = 0.30f
                        }
                        .background(Color.White, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .shadow(16.dp, CircleShape)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo_rcs),
                        contentDescription = "Logo Rincón Sur",
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700, delayMillis = 150))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Rincón Sur",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Control de flujo en accesos",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600, delayMillis = 250)) +
                        slideInVertically(tween(600, delayMillis = 250)) { it / 4 }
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "¡Bienvenido!",
                            color = BrandDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Inicia sesión para continuar",
                            color = Color(0xFF64748B),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(4.dp))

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
                            supportingText = estado.emailError?.let { error -> { Text(error) } },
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
                            supportingText = estado.contraseñaError?.let { error -> { Text(error) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onEntrar() }),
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
                                    Text(
                                        estado.mensajeError,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        val fondoBoton = if (estado.puedeEnviar)
                            Brush.horizontalGradient(listOf(BrandBlue, BrandTeal))
                        else SolidColor(Color(0xFFE2E8F0))
                        val colorTexto = if (estado.puedeEnviar) Color.White else Color(0xFF94A3B8)

                        Button(
                            onClick = onEntrar,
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
                                        Text(
                                            "Entrar",
                                            color = colorTexto,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = colorTexto,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            TextButton(onClick = onOlvideContrasena, enabled = !estado.cargando) {
                Text(
                    "¿Olvidaste tu contraseña?",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(4.dp))

            TextButton(onClick = onEntrarConHuella, enabled = !estado.cargando) {
                Icon(
                    Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Entrar con huella",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(onClick = onRegistrarPersonal, enabled = !estado.cargando) {
                Icon(
                    Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Registrar personal de la tienda",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Rincón Sur · Acceso solo para personal autorizado",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, name = "Login vacío")
@Composable
private fun LoginPreviewVacio() {
    RinconSurAppTheme(dynamicColor = false) {
        LoginContent(LoginUiState(), {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Login con error")
@Composable
private fun LoginPreviewError() {
    RinconSurAppTheme(dynamicColor = false) {
        LoginContent(
            estado = LoginUiState(
                email = "supervisor@rinconsur.cl",
                contraseña = "123456",
                puedeEnviar = true,
                mensajeError = "Credenciales inválidas"
            ),
            onEmailChange = {}, onContrasenaChange = {}, onEntrar = {}
        )
    }
}