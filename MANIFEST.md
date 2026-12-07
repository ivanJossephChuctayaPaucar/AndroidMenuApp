# Contrato de colaboración

Este documento define el flujo de trabajo colaborativo entre **Kilo Code**, **OpenCode** y **Antigravity (agy)** para el repositorio **AndroidMenuApp** (proyecto Gradle: `MenuLauncher`, paquete: `com.example.menulauncher`).

## Roles y responsabilidades

- **Kilo Code** — *Programación*: implementación principal de funcionalidades Android, UI y lógica de la aplicación.
- **OpenCode** — *Programación y andamiaje*: implementación de funcionalidades, creación de la estructura del proyecto, código base, configuración de Gradle/tests y redacción de pruebas unitarias/de instrumentación.
- **Antigravity (agy)** — *Revisión, correcciones, QA y publicación en GitHub*: revisa los cambios de Kilo Code y OpenCode, corrige bugs, problemas de lint/build o violaciones de políticas, ejecuta el QA final y publica en GitHub los cambios aprobados.

### Coordinación y traspaso

- Evitar ediciones concurrentes sobre la misma funcionalidad o archivo sin un reparto de tareas explícito.
- Kilo Code y OpenCode implementan los cambios en ramas aisladas `feature/*` o `fix/*` (o parches claramente delimitados) y los dejan listos para revisión.
- Antigravity revisa el diff, aplica las correcciones necesarias, ejecuta las barreras de verificación, hace el merge y gestiona todos los push/releases en GitHub.

## Flujo de ramas y promoción

- `main` — Rama estable y publicable. Protegida: solo Antigravity hace merge/push a `main` tras el QA final.
- `dev` — Rama de integración para la próxima versión.
- `feature/*` (y `fix/*`) — Ramas de corta duración creadas a partir de `dev`.

Flujo:
1. Crear `feature/<tema>` o `fix/<tema>` a partir de `dev`.
2. Kilo Code / OpenCode implementan el cambio y sus tests.
3. Antigravity revisa, corrige cualquier problema y hace merge a `dev` cuando las comprobaciones pasan.
4. Antigravity realiza el QA de integración final en `dev`, luego hace merge y publica en `main` (y etiqueta releases en GitHub cuando corresponda).

## Toolchain y entorno de compilación (GitHub Actions CI)

> **IMPORTANTE**: El espacio de trabajo local de desarrollo se ejecuta en un dispositivo Android sin JDK, Gradle ni el SDK de Android instalados. **NO intentes compilar ni ejecutar Gradle localmente en el host Android.** Todas las compilaciones Android, pruebas unitarias, comprobaciones de lint y empaquetado del APK se ejecutan de forma remota en **GitHub Actions** ([`.github/workflows/android.yml`](.github/workflows/android.yml)).

Configuración actual del proyecto (`build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle.properties`):
- **AGP**: `8.2.0` | **Kotlin**: `1.9.20` | **Gradle (CI)**: `8.2`
- **SDK**: `compileSdk 34`, `targetSdk 34`, `minSdk 21`
- **Compatibilidad JVM**: `1.8` (GitHub Actions usa JDK 17 para las compilaciones con AGP 8.2)
- **Versión de la app**: `1.3` (`versionCode 4`)

Tareas Gradle estándar del CI ejecutadas en GitHub Actions (`ubuntu-latest`):
- `gradle assembleDebug` (o `./gradlew assembleDebug` cuando existe el wrapper) — Compila el APK debug (se sube como artifact `app-debug-apk`).
- `gradle test` — Ejecuta las pruebas unitarias de JVM.
- `gradle lint` — Ejecuta las comprobaciones de Android Lint.
- Con tags `v*`, un job `release` publica el APK debug en un GitHub Release para descarga directa (instalación manual personal; sin publicación en Play Store).

## Política de secretos e higiene de Git

- Nunca hacer commit de secretos, claves de API, tokens, `local.properties`, `secrets.properties` ni keystores de release (`*.jks`, `*.keystore`).
- Guardar las credenciales en variables de entorno o en un `secrets.properties` local incluido en `.gitignore`.
- Mantener un `secrets.properties.example` sin secretos cuando se introduzcan nuevas claves.
- Mantener `.gitignore` actualizado (`secrets.properties`, `local.properties`, `.gradle/`, `build/`, `*.jks`, `*.keystore`) antes de hacer commit o push.
- Rotar de inmediato cualquier credencial expuesta accidentalmente y limpiar el historial de Git antes de publicar.

## Barreras de calidad antes del merge a `main` / release

Antes de que Antigravity haga merge a `dev`/`main` o publique un release en GitHub:
- El workflow **Android CI** de GitHub Actions pasa en la rama/PR:
  - `assembleDebug` termina sin errores y produce `app-debug.apk`.
  - `test` pasa con cero fallos.
  - `lint` pasa con cero errores.
- Los cambios de funcionalidades y correcciones de bugs incluyen sus pruebas unitarias cuando aplique.
- No hay secretos sin trackear ni artefactos sin revisar en el staging.

## Estado de arranque y tareas pendientes

Completado:
- Repositorio Git inicializado (`main`), `.gitignore` configurado y remoto de GitHub `origin` (`ivanJossephChuctayaPaucar/AndroidMenuApp`) conectado.
- Workflow de GitHub Actions CI añadido en `.github/workflows/android.yml` (ejecuta `assembleDebug`, `test`, `lint` y sube `app-debug-apk`), ahora con `concurrency`, permisos de solo lectura por defecto, timeouts por job y un job de GitHub Release disparado por tag.
- `android.useAndroidX=true` añadido en `gradle.properties`, `app/proguard-rules.pro` creado y recurso de icono de launcher añadido.
- Dependencia `junit` y `MenuTargetsTest` cubren el orden de candidatos, la selección por alias y la integridad de las listas.
- Cuando todos los componentes están bloqueados, la app recurre al código de marcado `*#*#4636#*#*` y registra cada candidato fallido con `Log.w` para diagnóstico vía `adb logcat`.
- Los atajos estáticos de la app (`RadioInfoAlias` / `TestingMenuAlias`) abren directamente la información de radio o el menú de pruebas.

Pendiente (opcional):
- Hacer commit del Gradle Wrapper (`./gradlew` y `gradle/wrapper/`) solo si se vuelven necesarias las compilaciones locales; el CI fija Gradle `8.2` mediante `gradle/actions/setup-gradle@v4`.
- Crear la rama de integración `dev` a partir de `main` para el trabajo por funcionalidades.
