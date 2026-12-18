package one.felsen.auraquiz.ui.screen.settings

import androidx.compose.ui.res.stringResource
import one.felsen.auraquiz.R

import androidx.compose.runtime.Composable
import one.felsen.auraquiz.settings.SettingsViewModel
import one.felsen.auraquiz.ui.screen.settings.components.SettingDescriptionRow

@Composable
fun SettingsSynchronization(onBack: () -> Unit, settingsViewModel: SettingsViewModel) {
    SettingsPlane(title = stringResource(R.string.synchronization), onBack = onBack) {
        SettingDescriptionRow(
            title = stringResource(R.string.synchronization),
            description = stringResource(R.string.sync_not_ready)
        )
    }
}
