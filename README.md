# Puesta a Punto

App propia para quitar publicidad y bloatware y acelerar un Xiaomi Redmi Note 11S (HyperOS 1, Android 13), sin root.

## Qué hace
- **Anuncios**: activa/desactiva AdGuard DNS en todo el sistema y quita los servicios de publicidad de Xiaomi (msa, analytics…).
- **Bloatware**: quita apps preinstaladas de Xiaomi y otras, con botón de restaurar.
- **Rendimiento**: escala de animaciones (1x / 0,5x / sin) y limpieza de caché de todas las apps.

Usa **Shizuku** para obtener permisos de ADB desde el propio móvil (sin PC).

## Instalación
1. Descarga `PuestaAPunto.apk` desde **Releases** (versión «ultima») e instálala.
2. Instala **Shizuku** desde Google Play.
3. Ajustes → Sobre el teléfono → pulsa 7 veces en «Versión de HyperOS» (activa Opciones de desarrollador).
4. Ajustes → Ajustes adicionales → Opciones de desarrollador → activa **Depuración inalámbrica** (conéctate a una wifi).
5. En Shizuku: «Iniciar mediante depuración inalámbrica» → «Emparejamiento» y sigue los pasos con la notificación.
6. Abre Puesta a Punto → «Dar permiso».

Tras cada reinicio del móvil hay que volver a pulsar «Iniciar» en Shizuku.

## Deshacer
Todo lo quitado se restaura desde la propia app. Un restablecimiento de fábrica también lo devuelve todo.

La APK se compila sola con GitHub Actions en cada cambio.
