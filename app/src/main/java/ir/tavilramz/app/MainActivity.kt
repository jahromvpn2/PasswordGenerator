package ir.tavilramz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import ir.tavilramz.app.ui.theme.PasswordGeneratorTheme

/** Process-level lock state: survives rotation, re-locks after process death. */
object AppLock {
    var unlocked by mutableStateOf(false)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PasswordGeneratorTheme {
                val context = LocalContext.current
                val hasPin = remember { Storage.hasPin(context) }
                if (!AppLock.unlocked && hasPin) {
                    PinLockScreen(onUnlocked = { AppLock.unlocked = true })
                } else {
                    PasswordGeneratorApp()
                }
            }
        }
    }
}
