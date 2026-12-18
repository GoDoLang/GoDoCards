package one.felsen.auraquiz.ui.screen.deck

import org.godolang.cards.R
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.text.DateFormat
import java.util.Date
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.ui.UiState
import one.felsen.auraquiz.ui.screen.dialog.ErrorDialog
import one.felsen.auraquiz.ui.screen.dialog.LoadingDialog
import one.felsen.auraquiz.ui.screen.settings.SettingsPlane
import one.felsen.auraquiz.ui.screen.settings.components.ListComponent
import one.felsen.auraquiz.viewmodel.DeckDetailsViewModel
import one.felsen.auraquiz.viewmodel.DeckCardSortOrder
import kotlin.uuid.Uuid

@Composable
fun DeckScreen(
    onBack: () -> Unit,
    deckId: Uuid,
    onEditDeckClick: () -> Unit,
    onSelectCard: (Uuid) -> Unit,
    onSelectCreateCard: () -> Unit,
    cardRepository: CardRepository
) {

    val deckDetailsViewModel = viewModel { DeckDetailsViewModel(cardRepository, deckId) }
    val uiState by deckDetailsViewModel.uiState.collectAsStateWithLifecycle()
    val sortOrder by deckDetailsViewModel.sortOrder.collectAsStateWithLifecycle()
    val searchQuery by deckDetailsViewModel.searchQuery.collectAsStateWithLifecycle()
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val fabVisible = true


    SettingsPlane(
        title = stringResource(R.string.deck), onBack = onBack,
        actions = {
            IconButton(onClick = { sortMenuExpanded = true }) {
                Icon(Icons.Filled.Sort, contentDescription = stringResource(R.string.sort_cards))
            }
            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                DeckCardSortOrder.entries.forEach { order ->
                    DropdownMenuItem(
                        text = { Text(stringResource(order.labelResource())) },
                        onClick = {
                            deckDetailsViewModel.setSortOrder(order)
                            sortMenuExpanded = false
                        },
                        trailingIcon = if (sortOrder == order) ({ Text("✓") }) else null
                    )
                }
            }
            IconButton(onClick = { onEditDeckClick() }) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_deck_short))
            }
        },

        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.animateFloatingActionButton(
                    visible = fabVisible,
                    alignment = Alignment.BottomEnd
                ),
                onClick = {
                    onSelectCreateCard()
                }
            ) {
                Icon(
                    painter = rememberVectorPainter(Icons.Filled.Add),
                    contentDescription = stringResource(R.string.add)
                )
            }
        }) {

        when (val state = uiState) {
            is UiState.Error -> {
                ErrorDialog(state.message, onBack)
            }

            is UiState.Loading -> {
                LoadingDialog(onDismissRequest = onBack)
            }

            is UiState.Success -> {
                val cards = state.data
                if (cards.isEmpty() && searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(stringResource(R.string.no_cards_yet))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.start_by_adding_card),
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = deckDetailsViewModel::setSearchQuery,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text(stringResource(R.string.search_cards)) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { deckDetailsViewModel.setSearchQuery("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                                }
                            }
                        } else null,
                        singleLine = true
                    )

                    if (cards.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(stringResource(R.string.no_cards_match_search))
                        }
                    } else ListComponent(
                        items = cards,
                        indexId = { it.card.id },
                        onItemClicked = { card -> onSelectCard(card.card.id) }
                    ) { _, cardWithData ->
                        val card = cardWithData.card
                        val cardData = cardWithData.cardData

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = card.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .basicMarquee(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (cardData == null) {
                                        Text(
                                            text = stringResource(R.string.new_status),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                        Text(
                                            text = stringResource(R.string.card_priority, card.priority),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        val dueText = remember(cardData.dueDate) {
                                            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                                .format(Date(cardData.dueDate))
                                        }
                                        Text(
                                            text = if (cardData.dueDate <= System.currentTimeMillis()) {
                                                stringResource(R.string.card_due_status)
                                            } else {
                                                stringResource(R.string.card_due_at, dueText)
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (cardData.dueDate <= System.currentTimeMillis()) {
                                                MaterialTheme.colorScheme.primary
                                            } else MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.StringRes
private fun DeckCardSortOrder.labelResource(): Int = when (this) {
    DeckCardSortOrder.TITLE -> R.string.sort_title
    DeckCardSortOrder.DUE_DATE -> R.string.sort_due_date
    DeckCardSortOrder.PRIORITY -> R.string.sort_priority
    DeckCardSortOrder.LAST_REVIEWED -> R.string.sort_last_reviewed
    DeckCardSortOrder.CREATED -> R.string.sort_created
}
