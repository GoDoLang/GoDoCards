package one.felsen.auraquiz.viewmodel

enum class ConflictStrategy(val titleResId: Int, val descriptionResId: Int) {
    MERGE(
        titleResId = org.godolang.cards.R.string.merge,
        descriptionResId = org.godolang.cards.R.string.merge_description
    ),
    PREFER_IMPORTED(
        titleResId = org.godolang.cards.R.string.prefer_imported,
        descriptionResId = org.godolang.cards.R.string.prefer_imported_description
    ),
    PREFER_LOCAL(
        titleResId = org.godolang.cards.R.string.prefer_local,
        descriptionResId = org.godolang.cards.R.string.prefer_local_description
    )
}
