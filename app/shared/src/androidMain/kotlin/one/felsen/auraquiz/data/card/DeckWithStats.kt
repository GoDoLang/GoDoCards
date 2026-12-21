package one.felsen.auraquiz.data.card

import androidx.room3.Embedded
import one.felsen.auraquiz.data.deck.DeckEntity

data class DeckWithStats(
    @Embedded val deck: DeckEntity,
    val newCount: Int,
    val dueCount: Int,
    val remainingNewCount: Int
)
