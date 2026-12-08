package com.xisland.app.alerts

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class SelectableApp(val name: String, val pkg: String)

private fun launchableApps(context: Context): List<SelectableApp> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(launcher, PackageManager.ResolveInfoFlags.of(0))
        .mapNotNull { result ->
            val pkg = result.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            SelectableApp(result.loadLabel(pm).toString(), pkg)
        }.distinctBy { it.pkg }.sortedBy { it.name.lowercase() }
}

@Composable
internal fun NotificationStudio(access: Boolean, openAccess: () -> Unit) {
    val context = LocalContext.current
    val prefs by PetAlertSettings.preferences.collectAsStateWithLifecycle()
    var picking by remember { mutableStateOf(false) }
    Text("Pet notifications", style = MaterialTheme.typography.titleLarge)
    Text("Show a short popup for new notifications from apps you choose. Originals stay in the notification shade.")
    OutlinedButton(onClick = openAccess, modifier = Modifier.fillMaxWidth()) {
        Text(if (access) "Manage notification access" else "Grant notification access")
    }
    OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
        Text("Choose apps (${prefs.packages.size} selected)")
    }
    AlertSwitch("Show pet popups", prefs.enabled, access || prefs.enabled) { on ->
        PetAlertSettings.save(context, prefs.copy(enabled = on))
    }
    AlertSwitch("Show message text while unlocked", prefs.showContent, prefs.enabled) { on ->
        PetAlertSettings.save(context, prefs.copy(showContent = on))
    }
    Text(if (prefs.showContent) "Message text is shown briefly on your screen, never saved or sent."
         else "Popups show only the app name by default.")
    Text("This does not turn off Android’s own popups.")
    if (picking) {
        AppPicker(prefs.packages, onClose = { picking = false }, onSave = { selections ->
            PetAlertSettings.save(context, prefs.copy(packages = selections))
            picking = false
        })
    }
}

@Composable
private fun AlertSwitch(label: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change, enabled = enabled)
    }
}

@Composable
private fun AppPicker(current: Set<String>, onClose: () -> Unit, onSave: (Set<String>) -> Unit) {
    val context = LocalContext.current.applicationContext
    var apps by remember { mutableStateOf<List<SelectableApp>?>(null) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(current) }
    LaunchedEffect(context) {
        apps = withContext(Dispatchers.IO) { runCatching { launchableApps(context) }.getOrDefault(emptyList()) }
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Choose notification apps") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(query, { query = it.take(80) }, singleLine = true, label = { Text("Find an app") })
                val list = apps
                when {
                    list == null -> CircularProgressIndicator()
                    list.isEmpty() -> Text("No launcher apps are available to select.")
                    else -> {
                        val filtered = list.filter {
                            it.name.contains(query, ignoreCase = true) || it.pkg.contains(query, ignoreCase = true)
                        }
                        if (filtered.isEmpty()) Text("No apps match that search.")
                        else LazyColumn(Modifier.heightIn(max = 290.dp)) {
                            items(filtered, key = { it.pkg }) { app ->
                                val on = app.pkg in selected
                                AlertSwitch(app.name, on, true) {
                                    selected = if (it) selected + app.pkg else selected - app.pkg
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    )
}
