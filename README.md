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
| `minSdk` / `targetSdk` / `compileSdk` | 24 / 36 / 37.1 |

Otros: Android Photo Picker (`PickVisualMedia`, sin pedir acceso a toda la galería), `graphicsLayer` y
`detectTransformGestures` para los gestos. Sin Firebase, bases de datos, servidores ni analítica.
  El icono adaptativo de Android lo usa como primer plano; los iconos de launcher para Android 7 son versiones
  reducidas del mismo archivo. El glifo del logo ya forma las letras M y W, por eso el texto "MW" no se repite
  al lado (si lo querés, cambiá `showWordmark = true` en `BrandLogo`).
- **Alias de donación**: está en `components/DonationDialog.kt` (`DONATION_ALIAS`) y el mensaje en `res/values/strings.xml`.
- **Colores**: centralizados en `ui/theme/Color.kt`.
- Esta compilación es **Debug**. La firma de producción y la publicación en Google Play no están implementadas.
