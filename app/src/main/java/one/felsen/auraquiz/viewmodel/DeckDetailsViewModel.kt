package one.felsen.auraquiz.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import one.felsen.auraquiz.data.card.CardWithData
import one.felsen.auraquiz.data.card.CardData
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.ui.UiState
import kotlin.uuid.Uuid

class DeckDetailsViewModel(repository: CardRepository, deckId: Uuid) : ViewModel() {
    private val _sortOrder = MutableStateFlow(DeckCardSortOrder.TITLE)
    val sortOrder: StateFlow<DeckCardSortOrder> = _sortOrder.asStateFlow()
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<UiState<List<CardWithData>>> = combine(
        repository.getCardsWithData(deckId), sortOrder, searchQuery
    ) { cards, order, query ->
            val filteredCards = query.trim().takeIf { it.isNotEmpty() }?.let { search ->
                cards.filter { it.matchesSearch(search) }
            } ?: cards
            filteredCards.sortedWith(order.comparator)
        }
        .map<List<CardWithData>, UiState<List<CardWithData>>> { UiState.Success(it) }
        .onStart {
            emit(UiState.Loading)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState.Loading
        )

    fun setSortOrder(order: DeckCardSortOrder) {
        _sortOrder.value = order
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun CardWithData.matchesSearch(query: String): Boolean {
        val searchableText = buildString {
            append(card.title).append(' ')
            append(card.hint).append(' ')
            append(card.explanation).append(' ')
            append(card.data.searchableText())
        }
        return searchableText.contains(query, ignoreCase = true)
    }

    private fun CardData.searchableText(): String = when (this) {
        is CardData.Flashcard -> "$front $back"
        is CardData.SentenceBuilder -> (sequence + distractor).joinToString(" ")
        is CardData.Note -> content
        is CardData.MultipleChoice -> "$question $answer ${distractorAnswers.joinToString(" ")}"
        is CardData.BinaryChoice -> "$statement $isTrue"
        is CardData.FillInTheBlank -> (tokens.map { it.text } + distractorTokens).joinToString(" ")
        is CardData.MatchingPairs -> (pairs.keys + pairs.values).joinToString(" ")
    }
}
