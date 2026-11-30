package dev.operit.expressivesearch

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

class SettingsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        val prefs = try { getSharedPreferences(Options.FILE, Context.MODE_WORLD_READABLE) } catch (_: SecurityException) { null }
        val names = listOf("Expressive 外观", "搜索建议", "推荐应用", "推荐词", "热榜", "历史记录")
        setContent {
            val dark = isSystemInDarkTheme()
            val colors = when {
                Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(this)
                Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(this)
                dark -> darkColorScheme()
                else -> expressiveLightColorScheme()
            }
            MaterialExpressiveTheme(colorScheme = colors) {
                val values = remember { mutableStateListOf<Boolean>().apply { Options.KEYS.forEach { add(prefs?.getBoolean(it,true) ?: true) } } }
                Scaffold(topBar = { TopAppBar(title = { Text("全局搜索") }) }) { inset ->
                    Column(Modifier.padding(inset).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Experience", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(if (values[0]) "Expressive" else "系统外观", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text((1..5).filter { values[it] }.joinToString(" · ") { names[it] }.ifEmpty { "暂无展示项" }, style = MaterialTheme.typography.bodyMedium)
                        FilledTonalButton(onClick = {
                            try { startActivity(Intent("android.search.action.GLOBAL_SEARCH").setClassName(Options.TARGET,"com.heytap.quicksearchbox.ui.activity.SearchHomeActivity")) }
                            catch (_: RuntimeException) { Toast.makeText(this@SettingsActivity,"未能打开全局搜索",Toast.LENGTH_SHORT).show() }
                        }) { Text("打开全局搜索") }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        if (prefs == null) Text("仅预览：模块设置暂不可写", color = MaterialTheme.colorScheme.error)
                        names.forEachIndexed { index, name ->
                            Row(Modifier.fillMaxWidth().toggleable(values[index], role = Role.Switch, onValueChange = { checked ->
                                values[index] = checked
                                prefs?.edit()?.putBoolean(Options.KEYS[index],checked)?.apply()
                            }).heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                Switch(checked = values[index], onCheckedChange = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
