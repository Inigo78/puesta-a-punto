package com.inigo.puestaapunto

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private val shizukuState = mutableStateOf(Shell.State.NOT_RUNNING)
    private val binderReceived = Shizuku.OnBinderReceivedListener { refresh() }
    private val binderDead = Shizuku.OnBinderDeadListener { refresh() }
    private val permResult = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

    private fun refresh() = runOnUiThread { shizukuState.value = Shell.state() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        Shizuku.addRequestPermissionResultListener(permResult)
        setContent { AppTheme { App(shizukuState.value) { refresh() } } }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
        Shizuku.removeRequestPermissionResultListener(permResult)
        super.onDestroy()
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val dark = isSystemInDarkTheme()
    val scheme = when {
        Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(ctx)
        Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(ctx)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(state: Shell.State, onRefresh: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Anuncios", "Bloatware", "Rendimiento")
    val ready = state == Shell.State.READY
    Scaffold(topBar = { TopAppBar(title = { Text("Puesta a Punto") }) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            ShizukuCard(state, onRefresh)
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                }
            }
            when (tab) {
                0 -> AdsTab(ready)
                1 -> BloatTab(ready)
                else -> PerfTab(ready)
            }
        }
    }
}

// ---------- Shizuku ----------

@Composable
fun ShizukuCard(state: Shell.State, onRefresh: () -> Unit) {
    val ctx = LocalContext.current
    if (state == Shell.State.READY) {
        Text(
            "✅ Shizuku conectado",
            Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
        return
    }
    val notRunning = state == Shell.State.NOT_RUNNING
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (notRunning) "Shizuku no está en marcha" else "Falta dar permiso",
                fontWeight = FontWeight.Bold
            )
            Text(
                if (notRunning)
                    "Abre Shizuku, activa la depuración inalámbrica y pulsa «Iniciar». " +
                        "Hay que repetirlo cada vez que reinicies el móvil."
                else
                    "Pulsa «Dar permiso» y acepta en la ventana de Shizuku.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (notRunning) {
                    Button(onClick = { openShizuku(ctx) }) { Text("Abrir Shizuku") }
                } else {
                    Button(onClick = {
                        try { Shizuku.requestPermission(1) } catch (_: Throwable) { }
                    }) { Text("Dar permiso") }
                }
                OutlinedButton(onClick = onRefresh) { Text("Comprobar") }
            }
        }
    }
}

fun openShizuku(ctx: Context) {
    val launch = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
    val intent = launch ?: Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api")
    )
    ctx.startActivity(intent)
}

// ---------- Componentes comunes ----------

@Composable
fun Section(title: String, desc: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (desc.isNotBlank()) Text(desc, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}

@Composable
fun PackageRow(b: Bloat, active: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(b.name, fontWeight = FontWeight.SemiBold)
            if (b.desc.isNotBlank()) Text(b.desc, style = MaterialTheme.typography.bodySmall)
            Text(
                b.pkg,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Spacer(Modifier.width(8.dp))
        if (active) {
            OutlinedButton(enabled = enabled, onClick = onClick) { Text("Quitar") }
        } else {
            FilledTonalButton(enabled = enabled, onClick = onClick) { Text("Restaurar") }
        }
    }
}

/** Estado compartido de paquetes: los presentes en el sistema y los activos. */
class PkgModel {
    var present by mutableStateOf<Set<String>>(emptySet())
    var active by mutableStateOf<Set<String>>(emptySet())
    var busy by mutableStateOf(false)
    var message by mutableStateOf("")

    suspend fun load() {
        val (p, a) = Shell.packages()
        present = p
        active = a
    }

    suspend fun toggle(b: Bloat) {
        busy = true
        val wasActive = b.pkg in active
        val r = if (wasActive) Shell.removePkg(b.pkg) else Shell.restorePkg(b.pkg)
        message = if (r.ok) {
            if (wasActive) "Quitado: ${b.name}" else "Restaurado: ${b.name}"
        } else "No se pudo: ${r.message}"
        load()
        busy = false
    }

    suspend fun removeAll(list: List<Bloat>) {
        busy = true
        var ok = 0
        for (b in list) if (Shell.removePkg(b.pkg).ok) ok++
        message = "Quitados $ok de ${list.size}"
        load()
        busy = false
    }
}

// ---------- Pestaña Anuncios ----------

@Composable
fun AdsTab(ready: Boolean) {
    val scope = rememberCoroutineScope()
    val model = remember { PkgModel() }
    var dnsMode by remember { mutableStateOf("") }
    var dnsHost by remember { mutableStateOf("") }
    var dnsMsg by remember { mutableStateOf("") }

    suspend fun loadDns() {
        dnsMode = Shell.runIO("settings get global private_dns_mode").out
        dnsHost = Shell.runIO("settings get global private_dns_specifier").out
    }

    LaunchedEffect(ready) {
        if (ready) {
            loadDns()
            model.load()
        }
    }

    val adguardOn = dnsMode == "hostname" && dnsHost == ADGUARD_DNS

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Section(
            "DNS que bloquea anuncios",
            "Filtra publicidad y rastreadores en todo el móvil: sistema, navegador y muchas apps. " +
                "Si alguna app deja de cargar, desactívalo aquí."
        ) {
            Text(
                when {
                    !ready -> "Conecta Shizuku para ver el estado."
                    adguardOn -> "Estado: ACTIVADO (AdGuard DNS)"
                    dnsMode == "hostname" -> "Estado: DNS privado propio ($dnsHost)"
                    else -> "Estado: desactivado"
                },
                fontWeight = FontWeight.SemiBold
            )
            Button(enabled = ready, onClick = {
                scope.launch {
                    val r = if (adguardOn) {
                        Shell.runIO("settings put global private_dns_mode opportunistic")
                    } else {
                        Shell.runIO(
                            "settings put global private_dns_specifier $ADGUARD_DNS && " +
                                "settings put global private_dns_mode hostname"
                        )
                    }
                    dnsMsg = if (r.ok) "Hecho" else "Error: ${r.message}"
                    loadDns()
                }
            }) { Text(if (adguardOn) "Desactivar AdGuard DNS" else "Activar AdGuard DNS") }
            if (dnsMsg.isNotBlank()) Text(dnsMsg, style = MaterialTheme.typography.bodySmall)
        }

        Section(
            "Servicios de publicidad de Xiaomi",
            "Quitarlos corta la publicidad de las apps del sistema. Se pueden restaurar."
        ) {
            val items = BLOAT.filter { it.level == Level.ADS && it.pkg in model.present }
            if (!ready) Text("Conecta Shizuku para ver qué hay instalado.")
            else if (items.isEmpty()) Text("No se ha encontrado ninguno.")
            items.forEach { b ->
                PackageRow(b, b.pkg in model.active, ready && !model.busy) {
                    scope.launch { model.toggle(b) }
                }
                HorizontalDivider()
            }
            if (model.message.isNotBlank()) Text(model.message, style = MaterialTheme.typography.bodySmall)
        }

        Section(
            "A mano (no se puede automatizar)",
            "Desactiva «Recibir recomendaciones» en los ajustes (rueda dentada) de estas apps:"
        ) {
            listOf(
                "Seguridad",
                "Administrador de archivos",
                "Descargas",
                "Temas",
                "Música",
                "Carpetas del escritorio: mantén pulsada una carpeta → quita «Apps promocionadas»",
                "Ajustes → Privacidad → Anuncios → desactiva anuncios personalizados"
            ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

// ---------- Pestaña Bloatware ----------

@Composable
fun BloatTab(ready: Boolean) {
    val scope = rememberCoroutineScope()
    val model = remember { PkgModel() }
    var confirm by remember { mutableStateOf(false) }

    LaunchedEffect(ready) { if (ready) model.load() }

    val safe = BLOAT.filter { it.level == Level.SAFE && it.pkg in model.present }
    val optional = BLOAT.filter { it.level == Level.OPTIONAL && it.pkg in model.present }
    val safeActive = safe.filter { it.pkg in model.active }

    if (!ready) {
        Text("Conecta Shizuku para ver las apps preinstaladas.", Modifier.padding(16.dp))
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Quitar no borra nada del sistema: se desactivan para tu usuario y puedes " +
                    "restaurarlas cuando quieras desde aquí.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (model.message.isNotBlank()) item { Text(model.message, fontWeight = FontWeight.SemiBold) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Seguras de quitar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (safeActive.isNotEmpty()) {
                    Button(enabled = !model.busy, onClick = { confirm = true }) {
                        Text("Quitar todas (${safeActive.size})")
                    }
                }
            }
        }
        items(safe, key = { it.pkg }) { b ->
            PackageRow(b, b.pkg in model.active, !model.busy) { scope.launch { model.toggle(b) } }
        }
        item {
            HorizontalDivider()
            Text(
                "Opcionales: quítalas solo si no las usas",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(optional, key = { it.pkg }) { b ->
            PackageRow(b, b.pkg in model.active, !model.busy) { scope.launch { model.toggle(b) } }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("¿Quitar ${safeActive.size} apps?") },
            text = { Text(safeActive.joinToString("\n") { "• ${it.name}" }) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    scope.launch { model.removeAll(safeActive) }
                }) { Text("Quitar") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } }
        )
    }
}

// ---------- Pestaña Rendimiento ----------

fun freeSpaceGb(): Double {
    val st = StatFs(Environment.getDataDirectory().path)
    return st.availableBytes / 1_000_000_000.0
}

fun totalSpaceGb(): Double {
    val st = StatFs(Environment.getDataDirectory().path)
    return st.totalBytes / 1_000_000_000.0
}

@Composable
fun PerfTab(ready: Boolean) {
    val scope = rememberCoroutineScope()
    var anim by remember { mutableStateOf("") }
    var animMsg by remember { mutableStateOf("") }
    var free by remember { mutableStateOf(freeSpaceGb()) }
    var cacheMsg by remember { mutableStateOf("") }
    var cleaning by remember { mutableStateOf(false) }
    val total = remember { totalSpaceGb() }

    suspend fun loadAnim() {
        anim = Shell.runIO("settings get global window_animation_scale").out
    }

    LaunchedEffect(ready) { if (ready) loadAnim() }

    fun setAnim(v: String) = scope.launch {
        val r = Shell.runIO(
            "settings put global window_animation_scale $v && " +
                "settings put global transition_animation_scale $v && " +
                "settings put global animator_duration_scale $v"
        )
        animMsg = if (r.ok) "Aplicado" else "Error: ${r.message}"
        loadAnim()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Section(
            "Animaciones",
            "Con animaciones más cortas el móvil se siente bastante más rápido."
        ) {
            Text(
                "Ahora: " + when (anim) {
                    "", "null" -> if (ready) "normal (1x)" else "—"
                    "0", "0.0" -> "sin animaciones"
                    else -> "${anim}x"
                },
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(enabled = ready, onClick = { setAnim("1.0") }) { Text("1x") }
                Button(enabled = ready, onClick = { setAnim("0.5") }) { Text("0,5x") }
                OutlinedButton(enabled = ready, onClick = { setAnim("0") }) { Text("Sin") }
            }
            if (animMsg.isNotBlank()) Text(animMsg, style = MaterialTheme.typography.bodySmall)
        }

        Section(
            "Almacenamiento",
            "Con más del 85–90 % ocupado el móvil se vuelve lento. Liberar la caché es seguro: " +
                "no borra fotos, chats ni cuentas."
        ) {
            val usedPct = if (total > 0) ((total - free) / total * 100).toInt() else 0
            Text(
                "Libre: %.1f GB de %.0f GB (ocupado %d %%)".format(free, total, usedPct),
                fontWeight = FontWeight.SemiBold
            )
            Button(enabled = ready && !cleaning, onClick = {
                scope.launch {
                    cleaning = true
                    val before = freeSpaceGb()
                    val r = Shell.runIO("pm trim-caches 999G")
                    free = freeSpaceGb()
                    cacheMsg = if (r.ok) "Liberados %.2f GB".format(free - before)
                    else "Error: ${r.message}"
                    cleaning = false
                }
            }) { Text(if (cleaning) "Limpiando…" else "Liberar caché de todas las apps") }
            if (cacheMsg.isNotBlank()) Text(cacheMsg, style = MaterialTheme.typography.bodySmall)
        }

        Section("Consejos", "") {
            listOf(
                "Reinicia el móvil una vez por semana.",
                "Pasa fotos y vídeos a Google Fotos o al PC y bórralos del móvil.",
                "Tras reiniciar, abre Shizuku y pulsa «Iniciar» para volver a usar esta app."
            ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
