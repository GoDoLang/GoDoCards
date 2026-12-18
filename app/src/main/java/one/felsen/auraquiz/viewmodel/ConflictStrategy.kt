package one.felsen.auraquiz.viewmodel

enum class ConflictStrategy(val titleResId: Int, val descriptionResId: Int) {
    MERGE(
        titleResId = one.felsen.auraquiz.R.string.merge,
        descriptionResId = one.felsen.auraquiz.R.string.merge_description
    ),
    PREFER_IMPORTED(
        titleResId = one.felsen.auraquiz.R.string.prefer_imported,
        descriptionResId = one.felsen.auraquiz.R.string.prefer_imported_description
    ),
    PREFER_LOCAL(
        titleResId = one.felsen.auraquiz.R.string.prefer_local,
        descriptionResId = one.felsen.auraquiz.R.string.prefer_local_description
    )
}
