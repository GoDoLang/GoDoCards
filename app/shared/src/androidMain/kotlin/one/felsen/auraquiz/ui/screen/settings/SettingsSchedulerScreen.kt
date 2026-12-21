package one.felsen.auraquiz.ui.screen.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import one.felsen.auraquiz.settings.FastSkip
import one.felsen.auraquiz.settings.SettingsViewModel
import one.felsen.auraquiz.ui.screen.settings.components.SettingCategoryTitle
import one.felsen.auraquiz.ui.screen.settings.components.SettingNumberEntryRow
import one.felsen.auraquiz.ui.screen.settings.components.SettingSingleChoiceRow
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.auto_advance_description
import org.godolang.cards.app.resources.fast_skip
import org.godolang.cards.app.resources.max_new_description
import org.godolang.cards.app.resources.max_new_per_day
import org.godolang.cards.app.resources.scheduler
import org.godolang.cards.app.resources.setup
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSchedulerScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {

    SettingsPlane(title = stringResource(Resources.string.scheduler), onBack = onBack) {
        SettingCategoryTitle(stringResource(Resources.string.setup))

        val fastSkip by settingsViewModel.fastSkip.collectAsStateWithLifecycle(null)

        SettingSingleChoiceRow(
            title = stringResource(Resources.string.fast_skip),
            options = FastSkip.entries,
            selected = fastSkip,
            labelFor = { it.label },
            onSelect = { settingsViewModel.setFastSkip(it) },
            description = stringResource(Resources.string.auto_advance_description),
        )

        val maxNew by settingsViewModel.maxNew.collectAsStateWithLifecycle(0)

        SettingNumberEntryRow(
            title = stringResource(Resources.string.max_new_per_day),
            value = maxNew,
            onValueChange = { settingsViewModel.setMaxNew(it) },
            description = stringResource(Resources.string.max_new_description),
        )
    }
}
