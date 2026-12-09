# NKdraw

**NKdraw** es una aplicación Android nativa para **calcar dibujos con la cámara del teléfono**.
Elegís una imagen de tu galería, la app activa la cámara trasera y superpone la imagen con
transparencia ajustable para que puedas copiarla a mano sobre una hoja de papel.

- Nombre visible de la app: **NKdraw** · Identidad visual: **MW** · Repositorio: **MWdraw**
- Todo funciona **localmente y sin Internet**. La app no declara el permiso `INTERNET`, no guarda ni sube tus imágenes.
- No modifica tus fotos originales ni genera dibujos: solo da una referencia visual.

## Funciones

- **Inicio**: logo `MW`, botón **Donar** (ventana informativa con el alias `mw.prod`) y botón **Empezar**.
- **Configuración**: versión, estado del permiso de cámara y nota de privacidad.
- **Calco**: cámara a pantalla completa + imagen superpuesta + panel inferior:
  - **Opacidad** (0–100 %, inicial 50 %): afecta solo a la imagen, nunca al brillo de la cámara.
  - **Escala**, con tres modos independientes:
    - **Detallar**: pellizcá para ampliar cámara e imagen a la vez (zoom visual global, con estado propio).
      No cambia el zoom real de la cámara ni la escala/posición de la imagen. Con zoom aplicado, podés
      desplazarte arrastrando.
    - **Cámara**: pellizcá para cambiar solo el zoom real de CameraX (respeta los límites del dispositivo).
    - **Imagen**: arrastrá con un dedo y pellizcá con dos para mover y escalar solo la imagen.
  - Botón con flecha para **ocultar/mostrar** el panel y trabajar con la pantalla limpia.
  - **Finalizar**: confirma, libera la cámara, borra el estado y vuelve al inicio.
- La pantalla permanece encendida durante el calco.

## Tecnologías

| Componente | Versión |
|---|---|
| Kotlin (con Android Gradle Plugin 9, Kotlin integrado) | 2.4.21 |
| Android Gradle Plugin | 9.5.3 |
| Gradle (Wrapper incluido) | 9.6.1 |
| JDK | 17 |
| Jetpack Compose (BOM) + Material 3 | 2026.12.00 |
| CameraX (`camera-compose`, `CameraXViewfinder`) | 1.7.0 |
| Activity Compose / Lifecycle | 1.13.0 / 2.11.0 |
| `minSdk` / `targetSdk` / `compileSdk` | 24 / 36 / 37.0 |

Otros: Android Photo Picker (`PickVisualMedia`, sin pedir acceso a toda la galería), `graphicsLayer` y
`detectTransformGestures` para los gestos. Sin Firebase, bases de datos, servidores ni analítica.

## Estructura

```text
MWdraw/
├── .github/workflows/build-apk.yml   # Compilación del APK en GitHub Actions
├── assets/logo.png                   # Logo original (copia de referencia)
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── res/                  # logo (drawable-nodpi), iconos, launcher, strings, tema
│       │   └── java/com/mwprod/nkdraw/
│       │       ├── MainActivity.kt   # Única Activity
│       │       ├── NkDrawApp.kt      # Flujo Empezar -> imagen -> permiso -> calco, y navegación
│       │       ├── camera/           # CameraX: CameraManager, CameraPreview, permiso
│       │       ├── gallery/          # Photo Picker y decodificación eficiente (EXIF, tamaño)
│       │       ├── tracing/          # TransformHandler (matemática), TraceController, ImageOverlay
│       │       ├── screens/          # Home, Settings, Trace
│       │       ├── components/       # Controles inferiores, selector de escala, diálogos, logo
│       │       ├── state/            # TraceState, ViewModel, enums
│       │       └── ui/theme/         # Colores, tipografía, tema
│       └── test/                     # Pruebas unitarias de transformaciones y modos
├── gradle/                           # libs.versions.toml + Wrapper (gradle-wrapper.jar incluido)
├── gradlew · gradlew.bat
├── settings.gradle.kts · build.gradle.kts · gradle.properties
├── .gitignore · .gitattributes
└── README.md
```

## Subir el proyecto a GitHub (Windows PowerShell)

Requisitos: tener [Git](https://git-scm.com/download/win) instalado y el repositorio `MWdraw` ya creado en
GitHub. **No necesitás Android Studio ni el Android SDK**: el APK se compila en GitHub.

1. Abrí la carpeta del proyecto en Visual Studio Code y abrí una terminal (PowerShell) en ella:

   ```powershell
   cd C:\ruta\a\MWdraw
   ```

2. Si la carpeta todavía no está conectada al repositorio (si ya lo hiciste, salteá este paso):

   ```powershell
   git init
   git branch -M main
   git remote add origin https://github.com/TU_USUARIO/MWdraw.git
   ```

3. Subí los archivos:

   ```powershell
   git add .
   git commit -m "NKdraw: proyecto Android inicial"
   git push -u origin main
   ```

   Git pedirá que inicies sesión en GitHub la primera vez. Nunca pegues tokens ni contraseñas en archivos del proyecto.

4. *(Opcional, recomendado)* Marcá `gradlew` como ejecutable en Git. El workflow ya lo hace por su cuenta,
   así que esto es solo por prolijidad:

   ```powershell
   git update-index --chmod=+x gradlew
   git commit -m "gradlew ejecutable"
   git push
   ```

> El archivo `.gitattributes` evita que Windows corrompa los finales de línea de `gradlew` y que Git toque el `logo.png`.

## Cómo se compila el APK

El APK **no se genera en tu computadora**: lo genera **GitHub Actions** ejecutando Gradle en un servidor de GitHub.

Cada vez que subís cambios a la rama `main`, el workflow `.github/workflows/build-apk.yml`:

1. Descarga el repositorio y prepara **JDK 17** y el **Android SDK** (plataforma API 37.0, Build Tools 36.0.0).
2. La configuración `compileSdkMinor = 0` selecciona explícitamente la revisión 37.0 del SDK.
3. Valida el Gradle Wrapper y configura la caché de Gradle.
4. Ejecuta `./gradlew --no-daemon --stacktrace :app:assembleDebug`.
5. Comprueba que exista `app/build/outputs/apk/debug/app-debug.apk` (si no existe, falla con un mensaje claro).
6. Publica el APK como artifact **`NKdraw-debug-apk`** (se conserva 7 días).
7. Después ejecuta las pruebas unitarias y Lint y publica sus informes en el artifact `NKdraw-reports`.
   Se ejecutan *después* de publicar el APK, para que un fallo de calidad nunca te impida descargar la app.

### Dónde está el APK

1. En GitHub, abrí el repositorio → pestaña **Actions**.
2. Entrá en la ejecución más reciente de **Build NKdraw APK**.
3. Al final de la página, en **Artifacts**, descargá **`NKdraw-debug-apk`** (un `.zip` con `app-debug.apk` adentro).
4. Descomprimilo, pasá el APK al teléfono e instalalo (Android pedirá permitir instalar apps de orígenes desconocidos).

### Compilación manual

Pestaña **Actions** → **Build NKdraw APK** → botón **Run workflow** → elegí la rama `main` → **Run workflow**.

Si algo falla, abrí la ejecución y expandí el paso en rojo: los errores de Gradle aparecen completos en el log.

## Estado de verificación (importante)

- La **lógica de transformaciones, los tres modos y el estado** tienen pruebas unitarias
  (`app/src/test`), que además se ejecutan en cada compilación de GitHub Actions.
- Este proyecto fue generado en un entorno **sin Android SDK ni dispositivo**, por lo que **la primera
  compilación real ocurrirá en tu GitHub Actions** y **la app no fue probada en un teléfono físico**.
  Si Gradle reporta algún error en esa primera ejecución, el log lo mostrará completo.
- Conviene probar en tu teléfono: cámara en vivo, gestos de los tres modos, giro de pantalla y volver desde
  segundo plano.

## Notas

- **Logo**: se usa el `logo.png` original sin modificar (`assets/logo.png` y `app/src/main/res/drawable-nodpi/logo.png`).
  El icono adaptativo de Android lo usa como primer plano; los iconos de launcher para Android 7 son versiones
  reducidas del mismo archivo. El glifo del logo ya forma las letras M y W, por eso el texto "MW" no se repite
  al lado (si lo querés, cambiá `showWordmark = true` en `BrandLogo`).
- **Alias de donación**: está en `components/DonationDialog.kt` (`DONATION_ALIAS`) y el mensaje en `res/values/strings.xml`.
- **Colores**: centralizados en `ui/theme/Color.kt`.
- Esta compilación es **Debug**. La firma de producción y la publicación en Google Play no están implementadas.
