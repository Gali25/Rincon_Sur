package com.example.rinconsurapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rinconsurapp.R
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.ui.theme.BrandBlue
import com.example.rinconsurapp.ui.theme.BrandDark
import com.example.rinconsurapp.ui.theme.BrandOrange
import com.example.rinconsurapp.ui.theme.RinconSurAppTheme

private data class OpcionHome(
    val titulo: String,
    val detalle: String,
    val icono: ImageVector,
    val onClick: () -> Unit
)

/** Pantalla de inicio: muestra solo las opciones que el rol del usuario puede usar. */
@Composable
fun HomeScreen(
    usuario: Usuario,
    onRegistrarFlujo: () -> Unit,
    onEstadisticas: () -> Unit,
    onGestionUsuarios: () -> Unit,
    onPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val rol = usuario.rol
    val opciones = buildList {
        if (rol.puedeRegistrarFlujo) {
            add(OpcionHome("Registrar flujo", "Cuenta a las personas que pasan por cada acceso", Icons.Filled.EditNote, onRegistrarFlujo))
        }
        if (rol.puedeVerEstadisticas) {
            val extra = if (rol.puedeExportarReportes) " y reporte CSV" else ""
            add(OpcionHome("Estadísticas y registros", "Gráficos, listado$extra", Icons.Filled.BarChart, onEstadisticas))
        }
        if (rol.puedeGestionarUsuarios) {
            add(OpcionHome("Gestión de usuarios", "Cambia roles o elimina cuentas del personal", Icons.Filled.Groups, onGestionUsuarios))
        }
        add(OpcionHome("Mi perfil", "Edita tus datos y cambia tu contraseña", Icons.Filled.AccountCircle, onPerfil))
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BrandDark, BrandBlue)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.size(64.dp).background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo_rcs),
                        contentDescription = "Logo Rincón Sur",
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${usuario.nombre.substringBefore(' ')}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.size(6.dp))
                    Surface(shape = RoundedCornerShape(50), color = BrandOrange) {
                        Text(
                            text = rol.etiqueta,
                            color = BrandDark,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onCerrarSesion) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión", tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = rol.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            opciones.forEachIndexed { indice, opcion ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(450, delayMillis = indice * 90)) +
                            slideInVertically(tween(450, delayMillis = indice * 90)) { it / 3 }
                ) {
                    TarjetaOpcion(opcion)
                }
            }
        }
    }
}

@Composable
private fun TarjetaOpcion(opcion: OpcionHome) {
    ElevatedCard(onClick = opcion.onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(opcion.icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(opcion.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    opcion.detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Preview(showBackground = true, name = "Home administrador")
@Composable
private fun HomePreviewAdmin() {
    RinconSurAppTheme(dynamicColor = false) {
        HomeScreen(Usuario("Administrador Tienda", "admin@rinconsur.cl", "", 1, Rol.ADMINISTRADOR), {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Home operador")
@Composable
private fun HomePreviewOperador() {
    RinconSurAppTheme(dynamicColor = false) {
        HomeScreen(Usuario("Personal Acceso", "personal@rinconsur.cl", "", 3, Rol.OPERADOR), {}, {}, {}, {}, {})
    }
}
