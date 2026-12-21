package one.felsen.auraquiz.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.settings.SettingsRepository
import one.felsen.auraquiz.ui.quiz.QuizScreen
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.app_name
import org.godolang.cards.app.resources.deck
import org.godolang.cards.app.resources.settings
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen(
    onOpenDecks: () -> Unit,
    onOpenSettings: () -> Unit,
    cardRepository: CardRepository,
    settingsRepository: SettingsRepository
) {

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(Resources.string.app_name), fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = onOpenDecks) {
                        Icon(
                            imageVector = Icons.Filled.DoorFront,
                            contentDescription = stringResource(Resources.string.deck)
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(Resources.string.settings)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            QuizScreen(
                cardRepository = cardRepository,
                settingsRepository = settingsRepository
            )
        }
    }
}