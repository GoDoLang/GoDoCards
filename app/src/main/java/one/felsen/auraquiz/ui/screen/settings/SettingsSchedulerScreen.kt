package one.felsen.auraquiz.ui.screen.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import one.felsen.auraquiz.settings.FastSkip
import one.felsen.auraquiz.R
import one.felsen.auraquiz.settings.SettingsViewModel
import one.felsen.auraquiz.ui.screen.settings.components.SettingCategoryTitle
import one.felsen.auraquiz.ui.screen.settings.components.SettingNumberEntryRow
import one.felsen.auraquiz.ui.screen.settings.components.SettingSingleChoiceRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSchedulerScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {

    SettingsPlane(title = stringResource(R.string.scheduler), onBack = onBack) {
        SettingCategoryTitle(stringResource(R.string.setup))

        val fastSkip by settingsViewModel.fastSkip.collectAsStateWithLifecycle(null)

        SettingSingleChoiceRow(
            title = stringResource(R.string.fast_skip),
            options = FastSkip.entries,
            selected = fastSkip,
            labelFor = { it.label },
            onSelect = { settingsViewModel.setFastSkip(it) },
            description = stringResource(R.string.auto_advance_description),
        )

        val maxNew by settingsViewModel.maxNew.collectAsStateWithLifecycle(0)

        SettingNumberEntryRow(
            title = stringResource(R.string.max_new_per_day),
            value = maxNew,
            onValueChange = { settingsViewModel.setMaxNew(it) },
            description = stringResource(R.string.max_new_description),
        )
    }
}
