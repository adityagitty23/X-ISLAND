package com.xisland.app.alerts

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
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
import com.xisland.app.core.IslandStore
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
internal fun NotificationStudio(access: Boolean, openAccess: () -> Unit, sendTest: () -> Unit) {
    val context = LocalContext.current
    val prefs by PetAlertSettings.preferences.collectAsStateWithLifecycle()
    val connected by AlertDiagnostics.connected.collectAsStateWithLifecycle()
    val running by IslandStore.overlay.collectAsStateWithLifecycle()
    val test by AlertDiagnostics.test.collectAsStateWithLifecycle()
    val lastSelected by SelectedAlertReport.latest.collectAsStateWithLifecycle()
    val setup = popupSetup(access, connected, running, prefs.enabled, prefs.packages.isNotEmpty())
    var picking by remember { mutableStateOf(false) }
    var androidSettings by remember { mutableStateOf(false) }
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
    AlertSwitch("WhatsApp quick replies", prefs.whatsAppReplies,
        prefs.whatsAppReplies || (access && prefs.enabled && prefs.showContent && WHATSAPP_PACKAGE in prefs.packages)) { on ->
        PetAlertSettings.save(context, prefs.copy(whatsAppReplies = on))
    }
    Text("Select WhatsApp and allow unlocked message text first. Reply appears only when WhatsApp offers a supported action.")
    Text(when (setup) {
        PopupSetup.GRANT_ACCESS -> "Grant Notification access in Android Settings."
        PopupSetup.CONNECT -> "Android granted access, but the listener isn’t connected yet."
        PopupSetup.START_PET -> "Start the floating pet to show popups."
        PopupSetup.ENABLE_POPUPS -> "Turn on Show pet popups."
        PopupSetup.CHOOSE_APP -> "Listener connected. Choose at least one app to mirror."
        PopupSetup.READY -> "Listener connected. The pet is ready for new alerts."
    })
    if (setup == PopupSetup.CONNECT) {
        OutlinedButton(onClick = { AlertDiagnostics.reconnect(context) }, modifier = Modifier.fillMaxWidth()) {
            Text("Reconnect notification listener")
        }
    }
    OutlinedButton(onClick = sendTest, modifier = Modifier.fillMaxWidth(),
        enabled = canTestPopup(setup) && test != PopupTestStep.POSTING && test != PopupTestStep.LISTENER_RECEIVED) {
        Text("Send quiet test notification")
    }
    if (test != PopupTestStep.IDLE) Text(when (test) {
        PopupTestStep.IDLE -> ""
        PopupTestStep.POSTING -> "Test posted. Waiting for Android to deliver it to the pet."
        PopupTestStep.LISTENER_RECEIVED -> "The listener received the test. Waiting for the popup."
        PopupTestStep.POPUP_ADDED -> "The listener received the test and opened the pet popup."
        PopupTestStep.NO_EVENT -> "The listener didn’t receive the test. Check access and whether Android allowed the notification."
        PopupTestStep.NO_WINDOW -> "The test arrived, but the pet couldn’t open a popup in the available space."
        PopupTestStep.POST_BLOCKED -> "Android blocked the test notification. Check X-ISLAND’s notification permission."
    })
    val recent = lastSelected?.takeIf { prefs.enabled && it.pkg in prefs.packages }
    if (recent != null) Text("Last selected app: ${recent.appName} · " + when (recent.stage) {
        ReportStage.GROUP_WAIT -> "Waiting briefly for the individual alert."
        ReportStage.GROUP_CHILD_AVAILABLE -> "Group summary folded into an individual alert."
        ReportStage.QUEUED -> "Android delivered the alert; preparing the pet popup."
        ReportStage.OPENED -> "Pet popup opened."
        ReportStage.UNAVAILABLE -> "Alert arrived, but a popup could not open on this screen."
        ReportStage.PROFILE -> "Notification came from a different Android profile."
        ReportStage.PRIVATE -> "Source app marked this notification secret."
        ReportStage.DEFERRED -> "Ongoing, call, alarm, or progress notification; not shown as a regular popup."
        ReportStage.ANDROID_BLOCKED -> "Android’s notification filter blocked this alert."
        ReportStage.DUPLICATE -> "Duplicate update; no new popup."
    }) else if (setup == PopupSetup.READY) Text("Waiting for a new alert from a selected app.")
    if (access && connected && recent?.channelId != null) {
        OutlinedButton(onClick = {
            val now = SystemClock.uptimeMillis()
            val latest = SelectedAlertReport.latest.value
            val channel = if (latest?.pkg == recent.pkg && latest.postedAt == recent.postedAt && latest.channelId == recent.channelId) {
                latest.categoryToOpen(PetAlertSettings.preferences.value, now)
            } else null
            if (channel != null && hasNotificationAccess(context)) openPopupSettings(context, recent.pkg, channel)
            else Toast.makeText(context, "That alert’s shortcut expired. Use Android popup settings.", Toast.LENGTH_LONG).show()
        }, modifier = Modifier.fillMaxWidth()) { Text("Android category for last alert") }
    }
    OutlinedButton(onClick = { androidSettings = true }, enabled = prefs.packages.isNotEmpty(),
        modifier = Modifier.fillMaxWidth()) { Text("Android popup settings") }
    Text("To hide an Android popup, open its category and turn off Pop on screen if available. Keep the category enabled to keep the shade notification.")
    if (androidSettings) {
        AndroidPopupSettings(prefs.packages, onClose = { androidSettings = false }) { pkg ->
            androidSettings = false
            openPopupSettings(context, pkg)
        }
    }
    if (picking) {
        AppPicker(prefs.packages, onClose = { picking = false }, onSave = { selections ->
            PetAlertSettings.save(context, prefs.copy(packages = selections))
            picking = false
        })
    }
}

private fun openPopupSettings(context: Context, pkg: String, channel: String? = null) {
    if (channel != null) {
        val opened = runCatching {
            context.startActivity(Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
                .putExtra(Settings.EXTRA_CHANNEL_ID, channel))
        }.isSuccess
        if (opened) return
    }
    try {
        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg))
    } catch (_: RuntimeException) {
        Toast.makeText(context, "Open the app’s notification settings in Android.", Toast.LENGTH_LONG).show()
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

@Composable
private fun AndroidPopupSettings(selected: Set<String>, onClose: () -> Unit, open: (String) -> Unit) {
    val context = LocalContext.current.applicationContext
    var apps by remember { mutableStateOf<List<SelectableApp>>(emptyList()) }
    LaunchedEffect(context, selected) {
        apps = withContext(Dispatchers.IO) { runCatching { launchableApps(context) }.getOrDefault(emptyList()) }
    }
    val labels = apps.associate { it.pkg to it.name }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Android popup settings") },
        text = {
            LazyColumn(Modifier.heightIn(max = 250.dp)) {
                items(selected.sortedBy { labels[it] ?: it }, key = { it }) { pkg ->
                    TextButton(onClick = { open(pkg) }, modifier = Modifier.fillMaxWidth()) { Text(labels[pkg] ?: pkg) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } }
    )
}
