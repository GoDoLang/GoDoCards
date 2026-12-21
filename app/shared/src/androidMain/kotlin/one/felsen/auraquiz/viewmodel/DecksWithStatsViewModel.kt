package one.felsen.auraquiz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.data.card.DeckWithStats
import one.felsen.auraquiz.data.deck.DeckEntity
import one.felsen.auraquiz.data.deck.DeckRepository
import one.felsen.auraquiz.settings.SettingsRepository
import one.felsen.auraquiz.ui.UiState

class DecksWithStatsViewModel(
    repository: CardRepository,
    private val deckRepository: DeckRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<UiState<List<DeckWithStats>>> = repository.observeDecksWithStats(settingsRepository.getMaxNew())
        .map<List<DeckWithStats>, UiState<List<DeckWithStats>>> { UiState.Success(it) }
        .onStart { emit(UiState.Loading) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    fun toggleDeckActive(deck: DeckEntity) {
        viewModelScope.launch {
            deckRepository.updateDeckWithTimestamp(deck.copy(active = !deck.active))
        }
    }
}
