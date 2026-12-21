package one.felsen.auraquiz.ui.screen.settings

import androidx.compose.runtime.Composable
import one.felsen.auraquiz.settings.SettingsViewModel
import one.felsen.auraquiz.ui.screen.settings.components.SettingDescriptionRow
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.sync_not_ready
import org.godolang.cards.app.resources.synchronization
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsSynchronization(onBack: () -> Unit, settingsViewModel: SettingsViewModel) {
    SettingsPlane(title = stringResource(Resources.string.synchronization), onBack = onBack) {
        SettingDescriptionRow(
            title = stringResource(Resources.string.synchronization),
            description = stringResource(Resources.string.sync_not_ready)
        )
    }
}
