package com.inigo.puestaapunto

enum class Level { ADS, SAFE, OPTIONAL }

data class Bloat(val pkg: String, val name: String, val desc: String, val level: Level)

/**
 * Lista pensada para Xiaomi/Redmi con HyperOS 1 global.
 * Solo se muestran los paquetes que existan en el móvil.
 * Quitar = "pm uninstall --user 0": no borra el sistema y se puede restaurar.
 */
val BLOAT = listOf(
    // Publicidad y rastreo
    Bloat("com.miui.msa.global", "MSA (anuncios del sistema)", "El servicio que mete la publicidad en las apps de Xiaomi.", Level.ADS),
    Bloat("com.miui.systemAdSolution", "MSA (versión china)", "Servicio de anuncios en ROMs chinas.", Level.ADS),
    Bloat("com.miui.analytics", "Analytics de Xiaomi", "Envía estadísticas de uso a Xiaomi.", Level.ADS),
    Bloat("com.miui.daemon", "MIUI Daemon", "Recoge datos de uso y rendimiento para Xiaomi.", Level.ADS),
    Bloat("com.xiaomi.mipicks", "GetApps", "Tienda de Xiaomi con anuncios y notificaciones.", Level.ADS),
    Bloat("com.miui.android.fashiongallery", "Carrusel de fondos", "Fondos con publicidad en la pantalla de bloqueo.", Level.ADS),
    Bloat("com.mfashiongallery.emag", "Carrusel de fondos (alt.)", "Otra versión del carrusel de fondos.", Level.ADS),

    // Seguros de quitar
    Bloat("com.miui.hybrid", "Quick Apps", "Mini-apps de Xiaomi que se abren solas desde anuncios.", Level.SAFE),
    Bloat("com.miui.hybrid.accessory", "Quick Apps (accesorio)", "Complemento de Quick Apps.", Level.SAFE),
    Bloat("com.miui.yellowpage", "Páginas amarillas", "Identificador de empresas de Xiaomi.", Level.SAFE),
    Bloat("com.facemoji.lite.xiaomi", "Teclado Facemoji", "Teclado preinstalado; Gboard no se toca.", Level.SAFE),
    Bloat("com.miui.bugreport", "Informe de errores", "Envío de fallos a Xiaomi.", Level.SAFE),
    Bloat("com.miui.miservice", "Servicios y comentarios", "Atención al cliente de Xiaomi.", Level.SAFE),
    Bloat("com.mi.global.bbs", "Xiaomi Community", "Foro de Xiaomi.", Level.SAFE),
    Bloat("com.mi.global.shop", "Xiaomi Store", "Tienda online de Xiaomi.", Level.SAFE),
    Bloat("com.xiaomi.glgm", "Juegos de Xiaomi", "Portal de juegos con anuncios.", Level.SAFE),
    Bloat("com.mi.globalminusscreen", "Bóveda de aplicaciones", "Pantalla a la izquierda del escritorio (App Vault).", Level.SAFE),
    Bloat("com.facebook.appmanager", "Facebook App Manager", "Servicio preinstalado de Facebook (no es la app).", Level.SAFE),
    Bloat("com.facebook.services", "Facebook Services", "Servicio preinstalado de Facebook (no es la app).", Level.SAFE),
    Bloat("com.facebook.system", "Facebook App Installer", "Instalador preinstalado de Facebook.", Level.SAFE),
    Bloat("com.netflix.partner.activation", "Activador de Netflix", "Servicio de fábrica de Netflix.", Level.SAFE),

    // Opcionales: solo si no los usas
    Bloat("com.miui.videoplayer", "Mi Video", "Ojo: la Galería puede usarlo para reproducir vídeos.", Level.OPTIONAL),
    Bloat("com.miui.player", "Mi Música", "Reproductor de música de Xiaomi.", Level.OPTIONAL),
    Bloat("com.miui.compass", "Brújula", "", Level.OPTIONAL),
    Bloat("com.miui.fm", "Radio FM", "", Level.OPTIONAL),
    Bloat("com.xiaomi.scanner", "Escáner", "Lector de QR y documentos de Xiaomi.", Level.OPTIONAL),
    Bloat("com.miui.notes", "Notas", "Si tienes notas guardadas, cópialas antes.", Level.OPTIONAL),
    Bloat("com.miui.weather2", "Tiempo", "El widget del tiempo dejará de funcionar.", Level.OPTIONAL),
    Bloat("com.xiaomi.midrop", "ShareMe", "Envío de archivos entre móviles Xiaomi.", Level.OPTIONAL),
    Bloat("com.google.android.apps.tachyon", "Google Meet", "", Level.OPTIONAL),
    Bloat("com.google.android.videos", "Google TV", "", Level.OPTIONAL),
    Bloat("com.google.android.apps.youtube.music", "YouTube Music", "", Level.OPTIONAL),
)

const val ADGUARD_DNS = "dns.adguard-dns.com"
