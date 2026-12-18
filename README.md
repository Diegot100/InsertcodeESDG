# Modo Guardián — InsertcodeESDG

Aplicación móvil Android desarrollada en Kotlin y Jetpack Compose para el monitoreo, gestión de cámaras, eventos y control de acceso por roles. Proyecto académico de Ingeniería en Informática — Duoc UC.

## Integrantes
- Enzo Salas (`s4ckb0yy`)
- Diego Gonzalez (`Diegot100`)

## Tecnologías y arquitectura
- **Lenguaje y UI:** Kotlin, Jetpack Compose, Material 3
- **Arquitectura:** MVVM (`model`, `viewmodel`, `repository`, `ui`, `navigation`, `network`)
- **Backend y autenticación:** Supabase (REST / Auth), Google OAuth
- **Persistencia local y red:** Room, DataStore Preferences, Retrofit, OkHttp, Gson, Coil
- **Pruebas unitarias:** JUnit 4, MockK, `kotlinx-coroutines-test`

## Funcionalidades principales
- Inicio de sesión con correo/contraseña y Google OAuth, con recuperación de contraseña y opción *Recordarme*.
- Registro de usuarios con validación de correo, contraseña y confirmación.
- Control de acceso basado en roles (**Admin**, **Supervisor**, **Operador**, **Guardián**).
- Gestión de perfil con captura/selección de foto de perfil (`FileProvider` y Coil).
- Pantallas adaptativas para tamaños compacto, mediano y expandido (`HomeScreenCompacta`, `HomeScreenMediana`, `HomeScreenExpandida`).
- Consumo de APIs de cámaras, eventos y clima.

## Cuentas de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Admin | `admin@guardian.test` | `123456` |
| Supervisor | `supervisor@guardian.test` | `123456` |
| Operador | `operador@guardian.test` | `123456` |
| Guardián | `guardian@guardian.test` | `123456` |

## Pruebas unitarias
El proyecto cuenta con **41 pruebas unitarias** en verde (`testDebugUnitTest` y `testReleaseUnitTest`), cubriendo:
- Validaciones de correo y campos (`ValidacionCorreoTest`, `ValidadoresTest`)
- Roles y permisos (`RolesYPermisosTest`)
- ViewModels con MockK y corrutinas (`LoginViewModelTest`, `RegistroViewModelTest`, `PerfilViewModelTest`)
- Repositorio de autenticación (`AuthRepositoryTest`)

Para ejecutarlas en Android Studio: **Gradle > app > Tasks > verification/other > `testDebugUnitTest`** o clic derecho sobre `app/src/test` > **Run Tests**.

## APK firmado y compilación
El APK firmado en modo `release` y el keystore se encuentran en la carpeta `apk/`:
- `apk/modo-guardian-release.apk`
- `apk/modo-guardian` (keystore, alias `modo-guardian`)

## Gestión del proyecto
- **Tablero de Trello:** [pegar enlace al tablero de Trello si aplica]

## Historial de contribuciones
```text
    16  Diegot100
    13  s4ckb0yy
     9  Diego.Gonzalez