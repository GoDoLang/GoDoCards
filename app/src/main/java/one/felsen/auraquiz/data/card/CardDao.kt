package one.felsen.auraquiz.data.card

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import one.felsen.auraquiz.data.deck.DeckEntity
import kotlin.uuid.Uuid

@Dao
interface CardDao {


    @Query("SELECT * FROM cards WHERE id = :id")
    fun getCardById(id: Uuid): Flow<CardEntity?>

    @Transaction
    @Query(
        """
            SELECT * FROM cards
            WHERE deckId = :deckId
            ORDER BY updatedTimestamp DESC
        """
    )
    fun getCardsWithData(deckId: Uuid): Flow<List<CardWithData>>

    @Query("""
        SELECT d.*,
            (SELECT COUNT(*) FROM cards c
             LEFT JOIN card_data cd ON cd.id = c.id
             WHERE c.deckId = d.id AND c.active = 1 AND cd.id IS NULL) AS newCount,
            (SELECT COUNT(*) FROM cards c
             INNER JOIN card_data cd ON cd.id = c.id
             WHERE c.deckId = d.id AND c.active = 1 AND cd.dueDate <= :currentTimestamp) AS dueCount,
            MIN(
                (SELECT COUNT(*) FROM cards c
                 LEFT JOIN card_data cd ON cd.id = c.id
                 WHERE c.deckId = d.id AND c.active = 1 AND cd.id IS NULL),
                MAX(0, :maxNew - (SELECT COUNT(*) FROM cards c
                                  INNER JOIN card_data cd ON cd.id = c.id
                                  WHERE c.deckId = d.id
                                    AND cd.creationTimestamp >= :startOfDayTimestamp))
            ) AS remainingNewCount
        FROM decks d
        ORDER BY d.updatedTimestamp DESC
    """)
    fun observeDecksWithStats(currentTimestamp: Long, startOfDayTimestamp: Long, maxNew: Int): Flow<List<DeckWithStats>>

    @Insert
    suspend fun insertCard(card: CardEntity)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Delete
    suspend fun deleteCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewLog(log: ReviewLogEntity)

    @Transaction
    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    suspend fun getCardsWithDataForDeck(deckId: Uuid): List<CardWithData>



    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCardsAllIgnore(cards: List<CardEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCardDataAllIgnore(cardDat: List<CardDataEntity>): List<Long>

    @Query("""
        UPDATE cards 
        SET deckId = :deckId, priority = :priority, title = :title, hint = :hint, explanation = :explanation, data = :data, active = :active, creationTimestamp = :creationTimestamp, updatedTimestamp = :updatedTimestamp
        WHERE id = :id AND updatedTimestamp < :updatedTimestamp
    """)
    suspend fun updateCardIfNewer(id: Uuid, deckId: Uuid, priority: Int, title: String, hint: String, explanation: String, data: CardData, active: Boolean, creationTimestamp: Long, updatedTimestamp: Long)

    @Query("""
        UPDATE card_data 
        SET dueDate = :dueDate, lastReview = :lastReview, difficulty = :difficulty, stability = :stability, creationTimestamp = :creationTimestamp, updatedTimestamp = :updatedTimestamp
        WHERE id = :id AND updatedTimestamp < :updatedTimestamp
    """)
    suspend fun updateCardDataIfNewer(id: Uuid, dueDate: Long, lastReview: Long, difficulty: Double, stability: Double, creationTimestamp: Long, updatedTimestamp: Long)

    @Upsert
    suspend fun upsertAllCards(cards: List<CardEntity>): List<Long>

    @Upsert
    suspend fun upsertAllCardData(cardData: List<CardDataEntity>): List<Long>

    @Transaction
    suspend fun upsertAllCardsIfNewer(cards: List<CardEntity>) {
        val insertResults = insertCardsAllIgnore(cards)

        for (i in cards.indices) {
            if (insertResults[i] == -1L) {
                val card = cards[i]
                updateCardIfNewer(
                    id = card.id,
                    deckId = card.deckId,
                    priority = card.priority,
                    title = card.title,
                    hint = card.hint,
                    explanation = card.explanation,
                    data = card.data,
                    active = card.active,
                    creationTimestamp = card.creationTimestamp,
                    updatedTimestamp = card.updatedTimestamp
                )
            }
        }
    }

    @Transaction
    suspend fun upsertAllCardDataIfNewer(cardData: List<CardDataEntity>) {
        val insertResults = insertCardDataAllIgnore(cardData)

        for (i in cardData.indices) {
            if (insertResults[i] == -1L) {
                val cardDataEntity = cardData[i]
                updateCardDataIfNewer(
                    id = cardDataEntity.id,
                    dueDate = cardDataEntity.dueDate,
                    lastReview = cardDataEntity.lastReview,
                    difficulty = cardDataEntity.difficulty,
                    stability = cardDataEntity.stability,
                    creationTimestamp = cardDataEntity.creationTimestamp,
                    updatedTimestamp = cardDataEntity.updatedTimestamp
                )
            }
        }
    }


    @Transaction
    @Query("""
        SELECT c.* FROM cards c
        INNER JOIN decks d ON c.deckId = d.id
        INNER JOIN card_data cd ON c.id = cd.id
        WHERE d.active = 1 AND c.active = 1 AND cd.dueDate < :currentTimestamp
        ORDER BY cd.dueDate ASC
        LIMIT 1
    """)
    fun getNextDueCard(currentTimestamp: Long): Flow<CardWithData?>

    @Query("""
        SELECT COUNT(*) FROM card_data 
        WHERE creationTimestamp >= :startOfDayTimestamp
    """)
    suspend fun getNewCardsStudiedCountSince(startOfDayTimestamp: Long): Int

    @Query("""
        SELECT COUNT(*) FROM card_data cd
        INNER JOIN cards c ON cd.id = c.id
        WHERE cd.creationTimestamp >= :startOfDayTimestamp
        AND c.deckId = :id
    """)
    fun getNewCardsStudiedCountSinceOnDeck(startOfDayTimestamp: Long, id: Uuid): Flow<Int>

    // Use c.id to order by UUID (psuedo-random)
    @Transaction
    @Query("""
        SELECT c.* FROM cards c
        INNER JOIN decks d ON c.deckId = d.id
        LEFT JOIN card_data cd ON c.id = cd.id
        WHERE d.active = 1 AND c.active = 1 AND cd.id IS NULL AND d.id = :deckId
          AND (SELECT COUNT(*) FROM card_data studied
               INNER JOIN cards studiedCard ON studiedCard.id = studied.id
               WHERE studiedCard.deckId = :deckId
                 AND studied.creationTimestamp >= :startOfDayTimestamp) < :maxNew
        ORDER BY c.priority DESC, c.id
        LIMIT 1
    """)
    fun getNextNewCard(deckId: Uuid, startOfDayTimestamp: Long, maxNew: Int): Flow<CardWithData?>

    @Upsert
    suspend fun upsertCardData(cardDataEntity: CardDataEntity)

    @Query("SELECT * FROM decks")
    fun getAllDecks(): Flow<List<DeckEntity>>

    @Insert
    suspend fun insertReviewLogIgnore(reviewLog: ReviewLogEntity)
}
