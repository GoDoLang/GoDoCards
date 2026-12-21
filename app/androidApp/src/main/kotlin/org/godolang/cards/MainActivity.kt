package org.godolang.cards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.coroutineScope
import one.felsen.auraquiz.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.godolang.cards.lock.ProcessManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)


        lifecycle.coroutineScope.launch {
            val settingsRepository = SettingsRepository(applicationContext)
            val isOnLockScreen = settingsRepository.isOnLockScreen().first()

            if (isOnLockScreen) {
                ProcessManager.checkPermissionAndStartService(applicationContext)
            }
        }

        setContent {
            AndroidApp()
        }
    }

//        setContent {
//            App()
//        }
//    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
