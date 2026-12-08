package com.example.tecnolauncher

import android.app.WallpaperManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.*
import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable, val launch: Intent)

class MainActivity : ComponentActivity() {
    private lateinit var widgetHost: AppWidgetHost
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); widgetHost = AppWidgetHost(this, 4242); setContent { LauncherApp(widgetHost) } }
    override fun onStart() { super.onStart(); widgetHost.startListening() }
    override fun onStop() { widgetHost.stopListening(); super.onStop() }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun LauncherApp(widgetHost: AppWidgetHost) {
    val context = LocalContext.current
    val pm = context.packageManager
    var dark by remember { mutableStateOf(context.getPreferences(0).getBoolean("dark", false)) }
    var showApps by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val apps = remember { loadApps(pm, context.packageName) }
    val filtered = apps.filter { it.label.contains(query, true) }
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Surface(Modifier.fillMaxSize().pointerInput(Unit) { detectHorizontalDragGestures { _, drag -> if (drag < -80) showApps = true else if (drag > 80) showApps = false } }) {
            if (showSettings) SettingsScreen(dark, { dark = it; context.getPreferences(0).edit().putBoolean("dark", it).apply() }, { showSettings = false })
            else if (showApps) AppsScreen(filtered, query, { query = it }, { showApps = false })
            else HomeScreen(apps, { showApps = true }, { showSettings = true }, { pickWidget(widgetHost, context) })
        }
    }
}

@Composable fun HomeScreen(apps: List<AppEntry>, openDrawer: () -> Unit, settings: () -> Unit, addWidget: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp)); Text("TECNO", style = MaterialTheme.typography.displaySmall); Text("KJ5n Launcher", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(42.dp)); SearchBar(query = "", onQuery = openDrawer)
        Spacer(Modifier.weight(1f)); Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            apps.take(4).forEach { AppIcon(it) }
        }
        Spacer(Modifier.height(28.dp)); Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
            IconButton(onClick = openDrawer) { Icon(Icons.Default.Apps, "Все приложения") }
            IconButton(onClick = { context.startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)) }) { Icon(Icons.Default.Wallpaper, "Обои") }
            IconButton(onClick = addWidget) { Icon(Icons.Default.Widgets, "Виджеты") }
            IconButton(onClick = settings) { Icon(Icons.Default.Settings, "Настройки") }
        }
    }
}

@Composable fun AppsScreen(apps: List<AppEntry>, query: String, setQuery: (String) -> Unit, back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(back) { Icon(Icons.Default.ArrowBack, "Назад") }; Text("Приложения", style = MaterialTheme.typography.headlineSmall) }
        SearchBar(query, setQuery); Spacer(Modifier.height(12.dp)); LazyVerticalGrid(columns = GridCells.Adaptive(76.dp), verticalArrangement = Arrangement.spacedBy(18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(apps) { AppIcon(it) } }
    }
}

@Composable fun SearchBar(query: String, onQuery: (String) -> Unit) { OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), placeholder = { Text("Поиск приложений") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true) }
@Composable fun AppIcon(app: AppEntry) { val context = LocalContext.current; Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) { IconButton(onClick = { context.startActivity(app.launch) }) { AndroidViewIcon(app.icon) }; Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall); Spacer(Modifier.height(2.dp)) } }
@Composable fun AndroidViewIcon(icon: android.graphics.drawable.Drawable) { val context = LocalContext.current; androidx.compose.ui.viewinterop.AndroidView({ android.widget.ImageView(it).apply { setImageDrawable(icon); scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE } }, Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) }

@Composable fun SettingsScreen(dark: Boolean, setDark: (Boolean) -> Unit, back: () -> Unit) { Column(Modifier.fillMaxSize().padding(24.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(back) { Icon(Icons.Default.ArrowBack, "Назад") }; Text("Настройки", style = MaterialTheme.typography.headlineSmall) }; Spacer(Modifier.height(20.dp)); ListItem(headlineContent = { Text("Тёмная тема") }, supportingContent = { Text("Сохраняется на устройстве") }, trailingContent = { Switch(dark, setDark) }); ListItem(headlineContent = { Text("Размер сетки") }, supportingContent = { Text("Адаптивные иконки и экран приложений") }) } }

fun loadApps(pm: android.content.pm.PackageManager, own: String): List<AppEntry> = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0).filter { it.activityInfo.packageName != own }.map { AppEntry(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm), pm.getLaunchIntentForPackage(it.activityInfo.packageName) ?: Intent()) }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }

fun pickWidget(host: AppWidgetHost, context: Context) {
    val id = host.allocateAppWidgetId()
    context.startActivity(Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
}
