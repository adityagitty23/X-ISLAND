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

private fun visibleApps(context: Context): List<SelectableApp> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val launchable = pm.queryIntentActivities(launcher, PackageManager.ResolveInfoFlags.of(0))
        .mapNotNull { result ->
            val pkg = result.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            SelectableApp(result.loadLabel(pm).toString(), pkg)
        }
    val otherVisible = pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        .asSequence().filter { it.packageName != context.packageName }.map { app ->
            SelectableApp(pm.getApplicationLabel(app).toString(), app.packageName)
        }.toList()
    return (launchable + otherVisible).distinctBy { it.pkg }.sortedBy { it.name.lowercase() }
}

private fun pickerApps(visible: List<SelectableApp>, prefs: AlertPreferences, recent: AppAlertStatus?): List<SelectableApp> {
    val last = recent?.let { listOf(SelectableApp(it.appName, it.pkg)) }.orEmpty()
    val saved = (prefs.packages + prefs.excludedPackages).map { SelectableApp(it, it) }
    return (visible + last + saved).distinctBy { it.pkg }.sortedBy { it.name.lowercase() }
}

@Composable
internal fun NotificationStudio(access: Boolean, openAccess: () -> Unit, sendTest: () -> Unit) {
    val context = LocalContext.current
    val prefs by PetAlertSettings.preferences.collectAsStateWithLifecycle()
    val connected by AlertDiagnostics.connected.collectAsStateWithLifecycle()
    val running by IslandStore.overlay.collectAsStateWithLifecycle()
    val test by AlertDiagnostics.test.collectAsStateWithLifecycle()
    val lastSelected by SelectedAlertReport.latest.collectAsStateWithLifecycle()
    val setup = popupSetup(access, connected, running, prefs.enabled, prefs.hasApps)
    var picking by remember { mutableStateOf(false) }
    var androidSettings by remember { mutableStateOf(false) }
    Text("Pet notifications", style = MaterialTheme.typography.titleLarge)
    Text("After you grant Notification access and start the pet, compatible alerts can show a short popup. Android keeps the originals in the shade.")
    OutlinedButton(onClick = openAccess, modifier = Modifier.fillMaxWidth()) {
        Text(if (access) "Manage notification access" else "Grant notification access")
    }
    OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
        Text(when (prefs.scope) {
            AppAlertScope.ALL -> if (prefs.excludedPackages.isEmpty()) "Choose apps (All apps)"
                else "Choose apps (All except ${prefs.excludedPackages.size})"
            AppAlertScope.SELECTED -> "Choose apps (${prefs.packages.size} selected)"
        })
    }
    AlertSwitch("Show pet popups", prefs.enabled, access || prefs.enabled) { on ->
        PetAlertSettings.save(context, prefs.copy(enabled = on))
    }
    AlertSwitch("Incoming call animation", prefs.animateIncomingCalls, prefs.enabled && android.os.Build.VERSION.SDK_INT >= 34) { on ->
        PetAlertSettings.save(context, prefs.copy(animateIncomingCalls = on))
    }
    Text(if (android.os.Build.VERSION.SDK_INT >= 34) "Uses incoming call notifications from compatible apps. Answer and decline in Android."
         else "Incoming call animation needs Android 14 or later.")
    AlertSwitch("Show message text while unlocked", prefs.showContent, prefs.enabled) { on ->
        PetAlertSettings.save(context, prefs.copy(showContent = on))
    }
    Text(if (prefs.showContent) "Message text is shown briefly on your screen, never saved or sent."
         else "Popups show only the app name by default.")
    AlertSwitch("WhatsApp quick replies", prefs.whatsAppReplies,
        prefs.whatsAppReplies || (access && prefs.enabled && prefs.showContent && prefs.includes(WHATSAPP_PACKAGE))) { on ->
        PetAlertSettings.save(context, prefs.copy(whatsAppReplies = on))
    }
    Text("Allow WhatsApp alerts and unlocked message text first. Reply appears only when WhatsApp offers a supported action.")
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
    val recent = lastSelected?.takeIf { prefs.enabled && prefs.includes(it.pkg) }
    val lastLabel = if (prefs.scope == AppAlertScope.ALL) "Last app alert" else "Last selected app"
    if (recent != null) Text("$lastLabel: ${recent.appName} · " + when (recent.stage) {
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
        ReportStage.CALL_PRIORITY -> "An incoming call took priority over this pet popup."
    }) else if (setup == PopupSetup.READY) Text("Waiting for a new eligible alert.")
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
    OutlinedButton(onClick = { androidSettings = true }, enabled = prefs.hasApps,
        modifier = Modifier.fillMaxWidth()) { Text("Android popup settings") }
    Text("To hide an Android popup, open its category and turn off Pop on screen if available. Keep the category enabled to keep the shade notification.")
    if (androidSettings) {
        AndroidPopupSettings(prefs, recent, onClose = { androidSettings = false }) { pkg ->
            androidSettings = false
            openPopupSettings(context, pkg)
        }
    }
    if (picking) {
        AppPicker(prefs, recent, onClose = { picking = false }, onSave = { selection ->
            val live = PetAlertSettings.preferences.value
            PetAlertSettings.save(context, live.copy(scope = selection.scope, packages = selection.packages,
                excludedPackages = selection.excludedPackages))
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
private fun AppPicker(current: AlertPreferences, recent: AppAlertStatus?, onClose: () -> Unit,
    onSave: (AlertPreferences) -> Unit) {
    val context = LocalContext.current.applicationContext
    var apps by remember { mutableStateOf<List<SelectableApp>?>(null) }
    var query by remember { mutableStateOf("") }
    var selection by remember { mutableStateOf(current) }
    // Pin the last alert when the dialog opens so its exclusion cannot vanish mid-edit.
    val last = remember { recent }
    LaunchedEffect(context) {
        apps = withContext(Dispatchers.IO) { runCatching { visibleApps(context) }.getOrDefault(emptyList()) }
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Choose notification apps") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (selection.scope == AppAlertScope.ALL) "All apps mode. Newly installed apps are on."
                     else "Selected apps only. Newly installed apps stay off.")
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { selection = selection.selectAll() }) { Text("Select all") }
                    TextButton(onClick = { selection = selection.deselectAll() }) { Text("Deselect all") }
                }
                OutlinedTextField(query, { query = it.take(80) }, singleLine = true, label = { Text("Find an app") })
                val loaded = apps
                if (loaded == null) CircularProgressIndicator()
                else {
                    val filtered = pickerApps(loaded, selection, last).filter {
                        it.name.contains(query, ignoreCase = true) || it.pkg.contains(query, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) Text("No visible apps match that search.")
                    else LazyColumn(Modifier.heightIn(max = 270.dp)) {
                        items(filtered, key = { it.pkg }) { app ->
                            AlertSwitch(app.name, selection.includes(app.pkg), true) { on ->
                                selection = selection.withApp(app.pkg, on)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selection) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } }
    )
}

@Composable
private fun AndroidPopupSettings(prefs: AlertPreferences, recent: AppAlertStatus?, onClose: () -> Unit,
    open: (String) -> Unit) {
    val context = LocalContext.current.applicationContext
    var apps by remember { mutableStateOf<List<SelectableApp>?>(null) }
    LaunchedEffect(context) {
        apps = withContext(Dispatchers.IO) { runCatching { visibleApps(context) }.getOrDefault(emptyList()) }
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Android popup settings") },
        text = {
            val list = apps
            if (list == null) CircularProgressIndicator()
            else {
                val included = pickerApps(list, prefs, recent).filter { prefs.includes(it.pkg) }
                if (included.isEmpty()) Text("No visible apps are enabled for pet popups.")
                else LazyColumn(Modifier.heightIn(max = 250.dp)) {
                    items(included, key = { it.pkg }) { app ->
                        TextButton(onClick = { open(app.pkg) }, modifier = Modifier.fillMaxWidth()) { Text(app.name) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } }
    )
}
