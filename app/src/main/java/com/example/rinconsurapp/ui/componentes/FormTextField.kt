package com.example.rinconsurapp.ui.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Number,
    password: Boolean = false,
    modifier: Modifier = Modifier
) {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(error) {
        if (error != null) {
            repeat(3) {
                offsetX.animateTo(10f, tween(40))
                offsetX.animateTo(-10f, tween(40))
            }
            offsetX.animateTo(0f, tween(40))
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        trailingIcon = {
            when {
                error != null -> Icon(Icons.Filled.Error, "Error", tint = MaterialTheme.colorScheme.error)
                value.isNotBlank() -> Icon(Icons.Filled.CheckCircle, "Válido", tint = MaterialTheme.colorScheme.primary)
            }
        },
        isError = error != null,
        supportingText = {
            AnimatedVisibility(visible = error != null) { Text(error ?: "") }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
    )
}
