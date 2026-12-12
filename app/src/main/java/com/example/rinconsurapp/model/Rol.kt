package com.example.rinconsurapp.model

/**
 * Roles del personal de Rincón Sur. Cada rol define qué puede hacer en la app:
 *
 * | Capacidad               | Admin | Supervisor | Operador | Analista |
 * |-------------------------|:-----:|:----------:|:--------:|:--------:|
 * | Registrar flujo         |  sí   |    sí      |   sí     |   no     |
 * | Ver estadísticas        |  sí   |    sí      |   no     |   sí     |
 * | Editar/eliminar         |  sí   |    sí      |   no     |   no     |
 * | Exportar reporte CSV    |  sí   |    sí      |   no     |   sí     |
 * | Gestionar usuarios      |  sí   |    no      |   no     |   no     |
 */
enum class Rol(val etiqueta: String, val descripcion: String) {
    ADMINISTRADOR("Administrador", "Acceso total: registros, reportes y gestión de usuarios"),
    SUPERVISOR("Supervisor", "Registra flujo, edita o elimina registros y exporta reportes"),
    OPERADOR("Operador de acceso", "Registra el flujo de personas en su acceso"),
    ANALISTA("Analista", "Consulta estadísticas y exporta reportes (solo lectura)");

    val puedeRegistrarFlujo: Boolean get() = this != ANALISTA
    val puedeVerEstadisticas: Boolean get() = this != OPERADOR
    val puedeEditarRegistros: Boolean get() = this == ADMINISTRADOR || this == SUPERVISOR
    val puedeExportarReportes: Boolean get() = this != OPERADOR
    val puedeGestionarUsuarios: Boolean get() = this == ADMINISTRADOR

    companion object {
        /** Convierte el texto del servidor; si viene vacío o desconocido se asume OPERADOR (el rol de menor privilegio de escritura). */
        fun desde(valor: String?): Rol =
            values().firstOrNull { it.name.equals(valor, ignoreCase = true) } ?: OPERADOR
    }
}
