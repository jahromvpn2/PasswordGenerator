package ir.tavilramz.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** Settings dialog: app-lock management (set / change / remove PIN) + version. */
@Composable
fun SettingsDialog(
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var hasPin by remember { mutableStateOf(Storage.hasPin(context)) }
    var showSetup by remember { mutableStateOf(false) }
    var confirmRemove by remember { mutableStateOf(false) }

    // Messages must be computed in the composable body, not inside onClick.
    val pinSavedMsg = L.PIN_SAVED.s()
    val pinRemovedMsg = L.PIN_REMOVED.s()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(Modifier.padding(20.dp)) {

                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(L.SETTINGS.s(), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = null)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Divider()
                Spacer(Modifier.height(14.dp))

                // App lock section
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(L.APP_LOCK.s(), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (hasPin) L.APP_LOCK_ON.s() else L.APP_LOCK_OFF.s(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (hasPin) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    L.APP_LOCK_DESC.s(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))

                if (!hasPin) {
                    Button(
                        onClick = { showSetup = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(L.SET_PIN.s())
                    }
                } else {
                    Row {
                        FilledTonalButton(
                            onClick = { showSetup = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(L.CHANGE_PIN.s())
                        }
                        Spacer(Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = { confirmRemove = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(L.REMOVE_PIN.s())
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    L.FORGOT_PIN_NOTE.s(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(14.dp))
                Divider()
                Spacer(Modifier.height(14.dp))

                // Version row
                Row {
                    Text(
                        L.VERSION.s(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        ver("3.1"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showSetup) {
        PinSetupDialog(
            onDismiss = { showSetup = false },
            onSaved = {
                showSetup = false
                hasPin = true
                onMessage(pinSavedMsg)
            }
        )
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(L.REMOVE_PIN.s()) },
            text = { Text(L.FORGOT_PIN_NOTE.s()) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    Storage.clearPin(context)
                    hasPin = false
                    onMessage(pinRemovedMsg)
                }) {
                    Text(L.CONFIRM_DELETE.s(), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text(L.CANCEL.s())
                }
            }
        )
    }
}
