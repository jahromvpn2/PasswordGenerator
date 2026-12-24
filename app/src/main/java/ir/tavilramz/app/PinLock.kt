package ir.tavilramz.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val PIN_LENGTH = 6

/** The six dots that show PIN entry progress; red when the PIN is wrong. */
@Composable
private fun PinDots(filled: Int, error: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(PIN_LENGTH) { i ->
            val active = i < filled
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            error -> MaterialTheme.colorScheme.error
                            active -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
            )
        }
    }
}

/** One round keypad key: a digit or the backspace icon. */
@Composable
private fun PinKey(
    label: String,
    isBackspace: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isBackspace) {
            Icon(
                Icons.AutoMirrored.Filled.Backspace,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
        } else {
            Text(
                label,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/** 3x4 numeric keypad: 1-9, blank, 0, backspace. */
@Composable
private fun PinPad(onDigit: (Char) -> Unit, onBackspace: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf(
            listOf('1', '2', '3'),
            listOf('4', '5', '6'),
            listOf('7', '8', '9')
        ).forEach { rowKeys ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                rowKeys.forEach { d ->
                    PinKey(label = d.toString()) { onDigit(d) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Spacer(Modifier.size(72.dp))
            PinKey(label = "0") { onDigit('0') }
            PinKey(label = "", isBackspace = true) { onBackspace() }
        }
    }
}

/** Full-screen lock: six dots, custom keypad, auto-check on the sixth digit. */
@Composable
fun PinLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    // Auto-verify as soon as the sixth digit is entered.
    LaunchedEffect(pin) {
        if (pin.length == PIN_LENGTH) {
            if (Storage.checkPin(context, pin)) {
                onUnlocked()
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                error = true
                kotlinx.coroutines.delay(500)
                pin = ""
                error = false
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(52.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                L.ENTER_PIN.s(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(26.dp))
            PinDots(filled = pin.length, error = error)
            Spacer(Modifier.height(12.dp))
            if (error) {
                Text(
                    L.WRONG_PIN.s(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.height(34.dp))
            PinPad(
                onDigit = {
                    if (pin.length < PIN_LENGTH) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pin += it
                    }
                },
                onBackspace = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }
            )
        }
    }
}

/** Two-phase dialog to set a new PIN: enter, confirm, save. */
@Composable
fun PinSetupDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var phase by remember { mutableStateOf(1) } // 1 = new, 2 = confirm
    var first by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var mismatch by remember { mutableStateOf(false) }

    LaunchedEffect(pin) {
        if (pin.length == PIN_LENGTH) {
            if (phase == 1) {
                first = pin
                pin = ""
                phase = 2
            } else {
                if (pin == first) {
                    Storage.savePin(context, pin)
                    onSaved()
                } else {
                    mismatch = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    kotlinx.coroutines.delay(600)
                    mismatch = false
                    pin = ""
                    phase = 1
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (phase == 1) L.NEW_PIN.s() else L.CONFIRM_PIN.s()) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PinDots(filled = pin.length, error = mismatch)
                Spacer(Modifier.height(10.dp))
                if (mismatch) {
                    Text(
                        L.PIN_MISMATCH.s(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(L.CANCEL.s()) }
        }
    )
}
