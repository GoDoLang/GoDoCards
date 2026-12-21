package one.felsen.auraquiz.ui.screen.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.data.deck.DeckRepository
import one.felsen.auraquiz.settings.SettingsRepository
import one.felsen.auraquiz.ui.UiState
import one.felsen.auraquiz.ui.screen.dialog.DialogComponent
import one.felsen.auraquiz.ui.screen.dialog.ErrorDialog
import one.felsen.auraquiz.ui.screen.dialog.LoadingDialog
import one.felsen.auraquiz.ui.screen.settings.components.ListComponent
import one.felsen.auraquiz.viewmodel.DecksWithStatsViewModel
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.create
import org.godolang.cards.app.resources.deck_counts_info
import org.godolang.cards.app.resources.deck_counts_info_title
import org.godolang.cards.app.resources.deck_disabled
import org.godolang.cards.app.resources.deck_disabled_message
import org.godolang.cards.app.resources.deck_due_count_info
import org.godolang.cards.app.resources.deck_enabled_message
import org.godolang.cards.app.resources.deck_new_count_info
import org.godolang.cards.app.resources.deck_remaining_count_info
import org.godolang.cards.app.resources.deck_swipe_hint
import org.godolang.cards.app.resources.decks
import org.godolang.cards.app.resources.export_decks
import org.godolang.cards.app.resources.import_decks
import org.godolang.cards.app.resources.no_decks_yet
import org.godolang.cards.app.resources.select_file
import org.godolang.cards.app.resources.start_by_adding_deck
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

@Composable
fun SettingsDecks(
    onBack: () -> Unit,
    onSelectDeck: (Uuid) -> Unit,
    onSelectImport: (Uri) -> Unit,
    onSelectCreate: () -> Unit,
    onSelectExport: () -> Unit,
    cardRepository: CardRepository,
    deckRepository: DeckRepository,
    settingsRepository: SettingsRepository
) {

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onSelectImport(uri)
        }
    }

    val decksViewModel = viewModel { DecksWithStatsViewModel(cardRepository, deckRepository, settingsRepository) }
    val uiState by decksViewModel.uiState.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val fabVisible by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

    val items = listOf(
        Icons.Filled.Add to stringResource(Resources.string.create),
        Icons.Filled.Upload to stringResource(Resources.string.import_decks),
        Icons.Filled.Download to stringResource(Resources.string.export_decks)
    )

    var showUploadDialog by remember { mutableStateOf(false) }
    var showCountsInfo by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val deckDisabledMessage = stringResource(Resources.string.deck_disabled_message)
    val deckEnabledMessage = stringResource(Resources.string.deck_enabled_message)

    SettingsPlane(
        title = stringResource(Resources.string.decks), onBack = onBack, snackbarHostState = snackbarHostState, actions = {
            IconButton(onClick = { showCountsInfo = true }) {
                Icon(Icons.Filled.Info, contentDescription = stringResource(Resources.string.deck_counts_info))
            }
        }, floatingActionButton = {
            FloatingActionButtonMenu(
                expanded = fabMenuExpanded, button = {
                    ToggleFloatingActionButton(
                        modifier = Modifier.animateFloatingActionButton(
                            visible = fabVisible || fabMenuExpanded, alignment = Alignment.BottomEnd
                        ), checked = fabMenuExpanded, onCheckedChange = { fabMenuExpanded = !fabMenuExpanded }) {
                        val imageVector by remember {
                            derivedStateOf {
                                if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add
                            }
                        }
                        Icon(
                            painter = rememberVectorPainter(imageVector),
                            contentDescription = null,
                            modifier = Modifier.animateIcon({ checkedProgress })
                        )
                    }
                }) {
                items.forEachIndexed { _, item ->
                    FloatingActionButtonMenuItem(
                        onClick = {
                            fabMenuExpanded = false

                            when (item.first) {
                                Icons.Filled.Add -> onSelectCreate()
                                Icons.Filled.Upload -> showUploadDialog = true
                                Icons.Filled.Download -> onSelectExport()
                            }
                        },
                        icon = { Icon(item.first, contentDescription = null) },
                        text = { Text(text = item.second) },
                    )
                }
            }
        }) {

        when (val state = uiState) {
            is UiState.Error -> {
                ErrorDialog(
                    message = state.message,
                    onDismissRequest = { onBack() }
                )
            }

            is UiState.Loading -> {
                LoadingDialog()
            }

            is UiState.Success -> {
                val decks = state.data
                if (decks.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center
                            ) {
                                Text(stringResource(Resources.string.no_decks_yet))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(Resources.string.start_by_adding_deck)
                                )
                            }
                        }
                    }
                } else {
                    ListComponent(
                        items = decks,
                        indexId = { item -> item.deck.id },
                        onItemClicked = { item -> onSelectDeck(item.deck.id) },
                        onItemSwiped = { item ->
                            decksViewModel.toggleDeckActive(item.deck)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    if (item.deck.active) deckDisabledMessage else deckEnabledMessage
                                )
                            }
                        },
                    ) { _, item ->
                        val deck = item.deck
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = if (deck.active) 1f else 0.82f }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${item.dueCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${item.newCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = "${item.remainingNewCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            // Deck Title and Description
                            Column(
                                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = deck.name,
                                        modifier = Modifier.weight(1f).basicMarquee(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!deck.active) {
                                        Icon(
                                            imageVector = Icons.Filled.Block,
                                            contentDescription = stringResource(Resources.string.deck_disabled),
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = deck.description,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .basicMarquee(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                }
            }
        }



        if (showUploadDialog) {
            DialogComponent(
                onDismissRequest = { showUploadDialog = false },
            ) {
                Icon(
                    imageVector = Icons.Default.Upload,
                    contentDescription = stringResource(Resources.string.import_decks),
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = stringResource(Resources.string.import_decks),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { filePickerLauncher.launch(listOf("application/json").toTypedArray()) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Resources.string.select_file))
                    }
                }
            }
        }

        if (showCountsInfo) {
            DialogComponent(onDismissRequest = { showCountsInfo = false }) {
                Text(stringResource(Resources.string.deck_counts_info_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(Resources.string.deck_due_count_info), color = MaterialTheme.colorScheme.primary)
                Text(stringResource(Resources.string.deck_new_count_info), color = MaterialTheme.colorScheme.tertiary)
                Text(stringResource(Resources.string.deck_remaining_count_info), color = MaterialTheme.colorScheme.secondary)
                Text(stringResource(Resources.string.deck_swipe_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
