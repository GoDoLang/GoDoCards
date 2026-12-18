package one.felsen.auraquiz.viewmodel

import one.felsen.auraquiz.data.card.CardWithData

enum class DeckCardSortOrder(val comparator: Comparator<CardWithData>) {
    TITLE(compareBy<CardWithData, String>(String.CASE_INSENSITIVE_ORDER) { it.card.title }),
    DUE_DATE(compareBy<CardWithData> { it.cardData?.dueDate ?: Long.MIN_VALUE }),
    PRIORITY(
        compareByDescending<CardWithData> { it.card.priority }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.card.title }
    ),
    LAST_REVIEWED(compareByDescending<CardWithData> { it.cardData?.lastReview ?: Long.MIN_VALUE }),
    CREATED(compareByDescending<CardWithData> { it.card.creationTimestamp })
}
