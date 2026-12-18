package one.felsen.auraquiz.data.card

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlin.uuid.Uuid

class CardRepository(
    private val cardDao: CardDao
) {

    fun getCardsWithData(deckId: Uuid): Flow<List<CardWithData>> = cardDao.getCardsWithData(deckId)
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeDecksWithStats(maxNew: Flow<Int>): Flow<List<DeckWithStats>> = maxNew.flatMapLatest { limit ->
        val now = System.currentTimeMillis()
        val startOfDay = studyDayStartTimestamp(now)
        cardDao.observeDecksWithStats(now, startOfDay, limit)
    }
    suspend fun insertCard(card: CardEntity) = cardDao.insertCard(card)

    fun getCardById(id: Uuid): Flow<CardEntity?> = cardDao.getCardById(id)
    suspend fun updateCard(card: CardEntity) = cardDao.updateCard(card)
    suspend fun deleteCard(card: CardEntity) = cardDao.deleteCard(card)
    suspend fun updateCardWithTimestamp(card: CardEntity) {
        updateCard(card.copy(updatedTimestamp = System.currentTimeMillis()))
    }

    suspend fun getCardsWithDataForDeck(deckId: Uuid) = cardDao.getCardsWithDataForDeck(deckId)

    suspend fun insertCardsAllIgnore(cards: List<CardEntity>): List<Long> = cardDao.insertCardsAllIgnore(cards)
    suspend fun upsertAllCards(cards: List<CardEntity>): List<Long> = cardDao.upsertAllCards(cards)
    suspend fun upsertAllCardsIfNewer(cards: List<CardEntity>) = cardDao.upsertAllCardsIfNewer(cards)

    suspend fun insertCardDataAllIgnore(cardData: List<CardDataEntity>): List<Long> =
        cardDao.insertCardDataAllIgnore(cardData)

    suspend fun upsertAllCardData(cardData: List<CardDataEntity>): List<Long> = cardDao.upsertAllCardData(cardData)
    suspend fun upsertAllCardDataIfNewer(cardData: List<CardDataEntity>) = cardDao.upsertAllCardDataIfNewer(cardData)

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getNextCardToStudy(settingsMax: Int): Flow<CardWithData?> {
        val now = System.currentTimeMillis()
        val studyDayStart = studyDayStartTimestamp(now)

        val newCardFlow = cardDao.getAllDecks().flatMapLatest { decks ->
            if (decks.isEmpty()) return@flatMapLatest flowOf(null)
            combine(decks.map { deck ->
                cardDao.getNextNewCard(deck.id, studyDayStart, settingsMax)
            }) { candidates -> candidates.filterNotNull().minByOrNull { it.card.priority } }
        }
        return combine(cardDao.getNextDueCard(now), newCardFlow) { dueCard, newCard -> dueCard ?: newCard }
    }

    suspend fun upsertCardData(cardDataEntity: CardDataEntity) = cardDao.upsertCardData(cardDataEntity)

    suspend fun insertReviewLogIgnore(reviewLog: ReviewLogEntity) = cardDao.insertReviewLogIgnore(reviewLog)
}
