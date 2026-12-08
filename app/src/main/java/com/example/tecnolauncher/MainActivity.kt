package com.example.tecnolauncher

import android.app.WallpaperManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

 data class AppEntry(val label:String,val icon:android.graphics.drawable.Drawable,val launch:Intent)
class MainActivity:ComponentActivity(){private lateinit var host:AppWidgetHost
 override fun onCreate(b:Bundle?){super.onCreate(b);host=AppWidgetHost(this,4242);setContent{LauncherApp(host)}}
 override fun onStart(){super.onStart();host.startListening()}
 override fun onStop(){host.stopListening();super.onStop()}}
@Composable fun LauncherApp(host:AppWidgetHost){val c=LocalContext.current;val prefs=remember{c.getSharedPreferences("launcher",Context.MODE_PRIVATE)};var dark by remember{mutableStateOf(prefs.getBoolean("dark",false))};var drawer by remember{mutableStateOf(false)};var settings by remember{mutableStateOf(false)};var q by remember{mutableStateOf("")};val apps=remember{loadApps(c.packageManager,c.packageName)};val shown=apps.filter{it.label.contains(q,true)};MaterialTheme(colorScheme=if(dark)darkColorScheme()else lightColorScheme()){Surface(Modifier.fillMaxSize().pointerInput(Unit){detectHorizontalDragGestures{_,d->if(d< -80)drawer=true;if(d>80)drawer=false}}){when{settings->Settings(dark,{dark=it;prefs.edit().putBoolean("dark",it).apply()},{settings=false});drawer->Apps(shown,q,{q=it},{drawer=false});else->Home(apps,{drawer=true},{settings=true},{pickWidget(host,c)})}}}}
@Composable fun Home(apps:List<AppEntry>,open:()->Unit,settings:()->Unit,widget:()->Unit){Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Spacer(Modifier.height(48.dp));Text("TECNO",style=MaterialTheme.typography.displaySmall);Text("KJ5n Launcher",color=MaterialTheme.colorScheme.primary);Spacer(Modifier.weight(1f));Row(horizontalArrangement=Arrangement.spacedBy(24.dp)){apps.take(4).forEach{AppIcon(it)}};Spacer(Modifier.height(24.dp));Row{IconButton(open){Icon(Icons.Default.Apps,"Приложения")};IconButton(widget){Icon(Icons.Default.Widgets,"Виджеты")};IconButton(settings){Icon(Icons.Default.Settings,"Настройки")}}}}
@Composable fun Apps(apps:List<AppEntry>,q:String,set:(String)->Unit,back:()->Unit){Column(Modifier.fillMaxSize().padding(16.dp)){Row(verticalAlignment=Alignment.CenterVertically){IconButton(back){Icon(Icons.Default.ArrowBack,"Назад")};Text("Приложения",style=MaterialTheme.typography.headlineSmall)};OutlinedTextField(q,set,Modifier.fillMaxWidth(),placeholder={Text("Поиск")},singleLine=true);LazyVerticalGrid(GridCells.Adaptive(76.dp)){items(apps){AppIcon(it)}}}}
@Composable fun AppIcon(a:AppEntry){val c=LocalContext.current;Column(Modifier.width(72.dp),horizontalAlignment=Alignment.CenterHorizontally){IconButton({c.startActivity(a.launch)}){androidx.compose.ui.viewinterop.AndroidView({android.widget.ImageView(it).apply{setImageDrawable(a.icon)}},Modifier.size(48.dp))};Text(a.label,maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.labelSmall)}}
@Composable fun Settings(dark:Boolean,set:(Boolean)->Unit,back:()->Unit){Column(Modifier.fillMaxSize().padding(24.dp)){Row(verticalAlignment=Alignment.CenterVertically){IconButton(back){Icon(Icons.Default.ArrowBack,"Назад")};Text("Настройки",style=MaterialTheme.typography.headlineSmall)};ListItem(headlineContent={Text("Тёмная тема")},trailingContent={Switch(dark,set)})}}
fun loadApps(pm:android.content.pm.PackageManager,own:String)=pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0).filter{it.activityInfo.packageName!=own}.map{AppEntry(it.loadLabel(pm).toString(),it.loadIcon(pm),pm.getLaunchIntentForPackage(it.activityInfo.packageName)?:Intent())}.distinctBy{it.label}.sortedBy{it.label.lowercase()}
fun pickWidget(h:AppWidgetHost,c:Context){val id=h.allocateAppWidgetId();c.startActivity(Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id))}
