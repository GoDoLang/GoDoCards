package one.felsen.auraquiz.ui.screen.settings

import android.app.LocaleManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import one.felsen.auraquiz.settings.AppTheme
import one.felsen.auraquiz.settings.SettingsViewModel
import one.felsen.auraquiz.ui.screen.Screen
import one.felsen.auraquiz.ui.screen.SettingsDecks
import one.felsen.auraquiz.ui.screen.SettingsSchedulerScreen
import one.felsen.auraquiz.ui.screen.SettingsSynchronization
import one.felsen.auraquiz.ui.screen.settings.components.AboutBottomSheet
import one.felsen.auraquiz.ui.screen.settings.components.SettingCategoryRow
import one.felsen.auraquiz.ui.screen.settings.components.SettingCategoryTitle
import one.felsen.auraquiz.ui.screen.settings.components.SettingSingleChoiceRow
import one.felsen.auraquiz.ui.screen.settings.components.SettingToggleRow
import org.godolang.cards.R

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit,
    onCategorySelect: (Screen) -> Unit
) {

    var showAboutSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedLanguage by remember { mutableStateOf("system") }

    fun refreshSelectedLanguage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
            selectedLanguage = locales.get(0)?.language ?: "system"
        }
    }

    DisposableEffect(lifecycleOwner) {
        refreshSelectedLanguage()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshSelectedLanguage()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    SettingsPlane(title = stringResource(R.string.settings), onBack = onBack) {
        SettingCategoryTitle(stringResource(R.string.content))
        SettingCategoryRow(
            title = stringResource(R.string.decks),
            description = stringResource(R.string.setup_decks),
            onClick = { onCategorySelect(SettingsDecks) }
        )
        SettingCategoryRow(
            title = stringResource(R.string.synchronization),
            description = stringResource(R.string.unavailable),
            onClick = { onCategorySelect(SettingsSynchronization) }
        )

        SettingCategoryRow(
            title = stringResource(R.string.scheduler),
            description = stringResource(R.string.setup_scheduler),
            onClick = { onCategorySelect(SettingsSchedulerScreen) }
        )


        HorizontalDivider()

        SettingCategoryTitle(stringResource(R.string.general))

        val appTheme by settingsViewModel.appTheme.collectAsStateWithLifecycle(null)

        SettingSingleChoiceRow(
            title = stringResource(R.string.appearance),
            options = AppTheme.entries,
            selected = appTheme,
            labelFor = { it.label },
            onSelect = { settingsViewModel.setAppTheme(it) }
        )

        SettingCategoryRow(
            title = stringResource(R.string.language),
            description = when (selectedLanguage) {
                "de" -> "Deutsch"
                "ko" -> "한국어"
                "en" -> "English"
                else -> stringResource(R.string.language_system)
            },
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                        addCategory(Intent.CATEGORY_DEFAULT)
                        data = "package:${context.packageName}".toUri()
                    })
                }
            }
        )

        val dynamicColor by settingsViewModel.dynamicColor.collectAsStateWithLifecycle(false)

        SettingToggleRow(
            title = stringResource(R.string.dynamic_colors),
            description = stringResource(R.string.enable_dynamic_colors),
            checked = dynamicColor,
            onCheckedChange = { settingsViewModel.setDynamicColor(it) },
            enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        )

        val isOnLockscreen by settingsViewModel.isOnLockScreen.collectAsStateWithLifecycle(false)
        SettingToggleRow(
            title = stringResource(R.string.show_on_lockscreen),
            description = stringResource(R.string.show_quiz_on_lockscreen),
            checked = isOnLockscreen && Settings.canDrawOverlays(context),
            onCheckedChange = {
                if (!Settings.canDrawOverlays(context)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        "package:${context.packageName}".toUri(),
                    )
                    context.startActivity(intent)
                    return@SettingToggleRow
                }

                settingsViewModel.setOnLockScreen(!isOnLockscreen)
            }
        )

        SettingCategoryRow(
            title = stringResource(R.string.about),
            onClick = { showAboutSheet = true }
        )

        if (showAboutSheet) {
            AboutBottomSheet(onDismiss = { showAboutSheet = false })
        }
    }
}
