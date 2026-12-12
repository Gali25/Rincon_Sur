package com.example.rinconsurapp.viewmodel

import com.example.rinconsurapp.model.Usuario

data class UsuariosAdminUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
