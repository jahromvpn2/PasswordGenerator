package ir.tavilramz.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tavilramz.app.ui.theme.StrengthMedium
import ir.tavilramz.app.ui.theme.StrengthStrong
import ir.tavilramz.app.ui.theme.StrengthVeryStrong
import ir.tavilramz.app.ui.theme.StrengthWeak
import kotlinx.coroutines.launch
import java.util.Locale

/** Main screen: generator tab + archive tab, with a bottom navigation bar. */
@Composable
fun PasswordGeneratorApp() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var isFa by rememberSaveable { mutableStateOf(Locale.getDefault().language == "fa") }
    var tab by rememberSaveable { mutableStateOf(0) }
    var length by rememberSaveable { mutableStateOf(16) }
    var useUpper by rememberSaveable { mutableStateOf(true) }
    var useLower by rememberSaveable { mutableStateOf(true) }
    var useDigits by rememberSaveable { mutableStateOf(true) }
    var useSymbols by rememberSaveable { mutableStateOf(false) }
    var password by remember {
        mutableStateOf(PasswordGenerator.generate(16, true, true, true, false))
    }
    var archive by remember { mutableStateOf(Storage.loadArchive(context)) }
    var showSave by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val anySelected = useUpper || useLower || useDigits || useSymbols
    val copiedArchivedMsg = L.COPIED_ARCHIVED.s()
    val copiedMsg = L.COPIED.s()
    val savedMsg = L.SAVED_TO_ARCHIVE.s()

    fun gen() {
        if (anySelected) {
            password = PasswordGenerator.generate(length, useUpper, useLower, useDigits, useSymbols)
        }
    }

    val dir = if (isFa) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalFa provides isFa, LocalLayoutDirection provides dir) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {

                // ---------- Shared header ----------
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 4.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            L.APP_NAME.s(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            L.APP_TAGLINE.s(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { isFa = !isFa }) {
                        Text(
                            if (isFa) "EN" else "فارسی",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = L.SETTINGS.s())
                    }
                }

                // ---------- Tab content ----------
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        0 -> Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Password card
                            ElevatedCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp)) {
                                    SelectionContainer {
                                        Text(
                                            password,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 20.sp,
                                            lineHeight = 28.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Row {
                                        Button(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(password))
                                                archive = Storage.addEntry(context, password)
                                                scope.launch { snackbar.showSnackbar(copiedArchivedMsg) }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Filled.ContentCopy,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(L.COPY.s())
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        FilledTonalButton(
                                            onClick = { showSave = true },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Filled.Save,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(L.SAVE.s())
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    FilledTonalButton(
                                        onClick = { gen() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            Icons.Filled.Autorenew,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(L.REGENERATE.s())
                                    }
                                }
                            }

                            // Strength
                            val bits = PasswordGenerator.entropyBits(
                                length, useUpper, useLower, useDigits, useSymbols
                            )
                            val (sLabel, sColor) = when (PasswordGenerator.strengthOf(bits)) {
                                PasswordGenerator.Strength.WEAK -> L.STRENGTH_WEAK.s() to StrengthWeak
                                PasswordGenerator.Strength.MEDIUM -> L.STRENGTH_MEDIUM.s() to StrengthMedium
                                PasswordGenerator.Strength.STRONG -> L.STRENGTH_STRONG.s() to StrengthStrong
                                PasswordGenerator.Strength.VERY_STRONG ->
                                    L.STRENGTH_VERY_STRONG.s() to StrengthVeryStrong
                            }
                            Column {
                                Row {
                                    Text(
                                        L.STRENGTH.s(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "$sLabel · ${num(bits)} ${L.ENTROPY_BITS.s()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = sColor
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { bits.coerceIn(0, 128) / 128f },
                                    color = sColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }

                            // Length
                            Column {
                                Row {
                                    Text(
                                        L.LENGTH.s(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        num(length),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = length.toFloat(),
                                    onValueChange = {
                                        length = it.toInt().coerceIn(
                                            PasswordGenerator.MIN_LENGTH,
                                            PasswordGenerator.MAX_LENGTH
                                        )
                                        gen()
                                    },
                                    valueRange = PasswordGenerator.MIN_LENGTH.toFloat()..
                                            PasswordGenerator.MAX_LENGTH.toFloat()
                                )
                            }

                            // Character classes
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = useUpper,
                                    onClick = { useUpper = !useUpper; gen() },
                                    label = { Text(L.UPPERCASE.s()) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = useLower,
                                    onClick = { useLower = !useLower; gen() },
                                    label = { Text(L.LOWERCASE.s()) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = useDigits,
                                    onClick = { useDigits = !useDigits; gen() },
                                    label = { Text(L.DIGITS.s()) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = useSymbols,
                                    onClick = { useSymbols = !useSymbols; gen() },
                                    label = { Text(L.SYMBOLS.s()) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (!anySelected) {
                                Text(
                                    L.NO_CLASS_ERROR.s(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            // Generate
                            Button(
                                onClick = { gen() },
                                enabled = anySelected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(L.GENERATE.s(), style = MaterialTheme.typography.titleMedium)
                            }

                            Spacer(Modifier.height(24.dp))
                        }

                        1 -> Box(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                            ArchiveScreen(
                                entries = archive,
                                onRename = { id, n -> archive = Storage.renameEntry(context, id, n) },
                                onCopy = { pwd ->
                                    clipboard.setText(AnnotatedString(pwd))
                                    scope.launch { snackbar.showSnackbar(copiedMsg) }
                                },
                                onDelete = { id -> archive = Storage.removeEntry(context, id) },
                                onClearAll = { archive = Storage.clearArchive(context) }
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbar,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                // ---------- Bottom navigation ----------
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = {
                            Icon(Icons.Filled.Key, contentDescription = null)
                        },
                        label = { Text(L.TAB_GENERATE.s()) }
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (archive.isNotEmpty()) {
                                        Badge { Text(num(archive.size)) }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null)
                            }
                        },
                        label = { Text(L.TAB_ARCHIVE.s()) }
                    )
                }
            }

            // ---------- Dialogs ----------
            if (showSave) {
                SaveDialog(
                    password = password,
                    onSave = { name ->
                        archive = Storage.addEntry(context, password, name)
                        scope.launch { snackbar.showSnackbar(savedMsg) }
                        showSave = false
                    },
                    onDismiss = { showSave = false }
                )
            }
            if (showSettings) {
                SettingsDialog(
                    onDismiss = { showSettings = false },
                    onMessage = { msg -> scope.launch { snackbar.showSnackbar(msg) } }
                )
            }
        }
    }
}
