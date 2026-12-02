package com.example.gamebooster

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AppItem(val name: String, val pkg: String, val isGame: Boolean, val icon: android.graphics.Bitmap)

fun loadApps(ctx: Context): List<AppItem> {
    val pm = ctx.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != ctx.packageName }
        .map {
            val info = it.activityInfo.applicationInfo
            val isGame = info.category == ApplicationInfo.CATEGORY_GAME
            AppItem(it.loadLabel(pm).toString(), info.packageName, isGame, it.loadIcon(pm).toBitmap(96, 96))
        }
        .sortedBy { it.name.lowercase() }
}

fun freeRamMb(ctx: Context): Long {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    return mi.availMem / 1024 / 1024
}

fun totalRamMb(ctx: Context): Long {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    return mi.totalMem / 1024 / 1024
}

fun boost(ctx: Context, keepPkg: String? = null) {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val pm = ctx.packageManager
    pm.getInstalledApplications(0)
        .filter { it.packageName != ctx.packageName && it.packageName != keepPkg }
        .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
        .forEach { am.killBackgroundProcesses(it.packageName) }
}

fun launch(ctx: Context, pkg: String) {
    ctx.packageManager.getLaunchIntentForPackage(pkg)?.let { ctx.startActivity(it) }
}

class MainActivity : ComponentAactivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { Surface { Root() } } }
    }
}

@Composable
fun Home() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf(emptyList<AppItem>()) }
    var showAll by remember { mutableStateOf(false) }
    var freeMb by remember { mutableStateOf(freeRamMb(ctx)) }
    var status by remember { mutableStateOf("") }
    val totalMb = remember { totalRamMb(ctx) }

    LaunchedEffect(Unit) { apps = loadApps(ctx) }

    val list = if (showAll) apps else apps.filter { it.isGame }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Text("Game Booster", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("RAM kosong: $freeMb MB / $totalMb MB")
                LinearProgressIndicator(
                    progress = { 1f - freeMb.toFloat() / totalMb },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
                Button(onClick = {
                    scope.launch {
                        val before = freeRamMb(ctx)
                        boost(ctx)
                        delay(800)
                        freeMb = freeRamMb(ctx)
                        status = "Dibebaskan ±${(freeMb - before).coerceAtLeast(0)} MB"
                    }
                }) { Text("Boost sekarang") }
                if (status.isNotEmpty()) Text(status, style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Tampilkan semua aplikasi", Modifier.weight(1f))
            Switch(showAll, { showAll = it })
        }

        LazyColumn {
            items(list) { app ->
                Row(
                    Modifier.fillMaxWidth()
                        .clickable {
                            boost(ctx, keepPkg = app.pkg)
                            launch(ctx, app.pkg)
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(app.icon.asImageBitmap(), app.name, Modifier.size(48.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(app.name)
                }
            }
        }
    }
}
