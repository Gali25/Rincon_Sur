# Rincón Sur Flujo

App Android (Kotlin + Jetpack Compose) para el personal de la Tienda Rincón Sur: registra a las personas que pasan por los 4 accesos de la tienda (tránsito o compra), por rango etario, y entrega estadísticas según el rol de cada usuario. Se conecta a dos microservicios Spring Boot y consume una API externa de clima.

## 1. Nombre del proyecto
**Rincón Sur Flujo** — app `RinconSurApp` + microservicios `usuarios-service` y `flujo-service` (carpeta `Microservicios_Rincon`).

## 2. Integrantes
- Lucciano Alarcon
- Galidson Munique

## 3. Funcionalidades

- Inicio de sesión, registro de personal, recuperación de contraseña y modificación de perfil.
- 4 roles con privilegios diferenciados. La pantalla de inicio y la navegación muestran solo lo que el rol permite; si un rol intenta entrar a una ruta ajena, la app lo devuelve.

| Capacidad | Administrador | Supervisor | Operador de acceso | Analista |
|---|:-:|:-:|:-:|:-:|
| Registrar flujo por acceso | ✅ | ✅ | ✅ | — |
| Ver estadísticas y listado | ✅ | ✅ | — | ✅ |
| Editar / eliminar registros | ✅ | ✅ | — | — |
| Exportar reporte CSV | ✅ | ✅ | — | ✅ |
| Gestionar usuarios (cambiar rol, eliminar) | ✅ | — | — | — |
| Mi perfil (datos y contraseña) | ✅ | ✅ | ✅ | ✅ |

- Formularios validados: con ícono, mensaje de error y animación; las reglas viven en `Validaciones.kt` y en los ViewModel, no en los componentes visuales.
- Dos recursos nativos: (1) huella digital (BiometricPrompt) para reabrir la sesión del último usuario; (2) menú Compartir de Android para enviar el reporte CSV por correo, Drive o WhatsApp (FileProvider).
- API externa por Retrofit: clima actual de Santiago en la pantalla de registro; si falla, solo se oculta la tarjeta.
- Animaciones: transiciones entre pantallas, entrada escalonada del menú, barras animadas, "sacudida" de los campos con error y cambio de paso en la recuperación de contraseña.
- Identidad visual propia: logo, ícono de la app, nombre y paleta de colores del equipo.

## 4. Endpoints utilizados

### API externa (Open-Meteo, sin API key)
| Método | URL |
|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current_weather=true` |

### usuarios-service (puerto 8081)
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/usuarios/registro` | Registrar personal (rol inicial `OPERADOR`) |
| POST | `/api/usuarios/login` | Iniciar sesión (devuelve el rol) |
| GET | `/api/usuarios` | Listar usuarios |
| GET / PUT / DELETE | `/api/usuarios/{id}` | Obtener, actualizar perfil o eliminar |
| PUT | `/api/usuarios/{id}/rol` | Cambiar rol (solo administrador, header `X-Usuario-Id`) |
| PUT | `/api/usuarios/{id}/contrasena` | Cambiar contraseña |
| POST | `/api/usuarios/recuperar` | Pedir código de recuperación |
| POST | `/api/usuarios/recuperar/confirmar` | Restablecer contraseña con el código |

### flujo-service (puerto 8082)
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/flujos` | Crear registro |
| GET | `/api/flujos[?accesoId=]` | Listar registros |
| GET | `/api/flujos/resumen` | Resumen estadístico |
| GET / PUT / DELETE | `/api/flujos/{id}` | Obtener, actualizar o eliminar |
| DELETE | `/api/flujos` | Eliminar todos |

## 5. Pasos para ejecutar

Requisitos: JDK 17+, Maven 3.9+, Android Studio y un emulador (Android 7+).

1. Microservicios (una terminal por servicio):
   ```bash
   cd Microservicios_Rincon/usuarios-service && mvn spring-boot:run
   cd Microservicios_Rincon/flujo-service    && mvn spring-boot:run
   ```
   Las bases H2 se crean solas, junto con un usuario de prueba por rol.
2. App: abrir la carpeta `RinconSurApp` en Android Studio, esperar el Gradle Sync y ejecutar.
   - Emulador: no hay que configurar nada. `RetrofitClients.kt` detecta el emulador y usa `10.0.2.2` (el PC visto desde el emulador).
   - Celular físico: la app usa la constante `IP_PC` de `RetrofitClients.kt` (hoy `192.168.1.6`). Hay que cambiarla por la IP del PC (`ipconfig`, campo *Dirección IPv4*) antes de generar el APK. El celular y el PC deben estar en la misma red WiFi, los dos microservicios encendidos y los puertos 8081 y 8082 abiertos en el firewall de Windows.
   - Comprobación rápida desde el navegador del celular: `http://IP_DEL_PC:8081/api/usuarios` debe mostrar la lista de usuarios.
3. Usuarios de prueba:

| Rol | Email | Contraseña |
|---|---|---|
| Administrador | `admin@rinconsur.cl` | `Admin123!` |
| Supervisor | `supervisor@rinconsur.cl` | `Rincon123!` |
| Operador de acceso | `personal@rinconsur.cl` | `Acceso123!` |
| Analista | `analista@rinconsur.cl` | `Analista123!` |

4. Pruebas:
   ```bash
   ./gradlew testDebugUnitTest                                   # app
   cd ../Microservicios_Rincon/usuarios-service && mvn test      # microservicios
   cd ../flujo-service && mvn test
   ```

### Probar la recuperación de contraseña
En el login, "¿Olvidaste tu contraseña?" → ingresa el email → la app muestra un código de 6 dígitos (modo demostración: el proyecto no tiene servidor de correo; en producción llegaría por email) → ingresa el código y la nueva contraseña.

## 6. APK firmado y llave (.jks)

- Llave: `entrega/firmaDeveloper.jks` (alias: `key0`). Las contraseñas se entregan por separado.
- Configuración de firma: `app/build.gradle.kts` (bloque `signingConfigs`) lee `keystore.properties`; copia `keystore.properties.example`, completa alias y claves y ejecuta `./gradlew assembleRelease`. También funciona desde Build > Generate Signed App Bundle / APK.
- APK firmado: `entrega/app-release.apk`
- Instalación por QR: `entrega/qr-instalacion.png`, que apunta al APK en Drive.
- Enlace directo al APK en Drive: `https://drive.google.com/file/d/1mI5APHT1vwrre8O653wOZ9krWH4iWCEU/view?usp=sharing`
- Para instalar: abrir el enlace en un celular Android, pulsar Descargar (Drive no muestra vista previa de los APK), abrir el archivo y permitir la instalación de esta fuente.

![QR de instalación](entrega/qr-instalacion.png)

| APK | Llave |
|---|---|
| ![APK](evidencias/apk.png) | ![JKS](evidencias/jks.png) |

## 7. Almacenamiento local y externo

| Dónde | Qué guarda | Por qué |
|---|---|---|
| Microservicios + base H2/MySQL (externo) | Cuentas con rol y contraseña en BCrypt, y todos los registros de flujo | Es la fuente de verdad compartida entre todos los dispositivos y roles; el supervisor ve lo que registró el operador. |
| Room (local, SQLite) | Copia de los registros de flujo | Permite mostrar y consultar el listado al instante y sin conexión; se sincroniza con el servidor al abrir o al pulsar Actualizar. |
| SharedPreferences (local) | Solo id, nombre, email y rol del último usuario | Permite entrar con huella sin volver a escribir la contraseña. Nunca se guardan contraseñas ni tokens. |

## 8. Arquitectura

MVVM con estado desacoplado (`StateFlow` + `UiState`):

```
ui/ (pantallas Compose, navegación con guardas por rol)
viewmodel/ (estado y validaciones: Login, Perfil, Recuperar, UsuariosAdmin, RegistroFlujo, ...)
repository/ (UsuarioRepository, FlujoRepository, ClimaRepository)
data/ (Room local · remote: Retrofit + DTO)
sesion/ (SesionManager: usuario activo y su rol)
model/ (Rol, Usuario, Acceso, ...)
```

## 9. Pruebas unitarias
JUnit 4 + MockK + coroutines-test sobre ViewModel, Repository, modelo de roles, sesión y generación del CSV; JUnit 5 + Mockito en los microservicios (servicio y controlador). Capturas del resultado y de la cobertura de la lógica (`viewmodel`, `repository`, `model`):

| Resultado | Cobertura |
|---|---|
| ![Tests](evidencias/tests-app.png) | ![Cobertura](evidencias/coverage.png) |

## 10. Planificación y trabajo en equipo
- Trello: `https://trello.com/b/xghKhfaf/rincon-sur-flujo`

![Tablero Trello](evidencias/trello.png)

- Commits por integrante: pestaña Commits de cada repositorio (app y microservicios).

## Límites conocidos
- Sin JWT: los privilegios de cada rol se aplican en la app y, en el servidor, el cambio de rol exige ser administrador. Un siguiente paso sería autenticar cada petición con un token.
- La recuperación de contraseña muestra el código en pantalla por no haber servidor de correo.