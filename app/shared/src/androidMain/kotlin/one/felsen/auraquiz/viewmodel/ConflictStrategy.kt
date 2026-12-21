package one.felsen.auraquiz.viewmodel

import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.merge
import org.godolang.cards.app.resources.merge_description
import org.godolang.cards.app.resources.prefer_imported
import org.godolang.cards.app.resources.prefer_imported_description
import org.godolang.cards.app.resources.prefer_local
import org.godolang.cards.app.resources.prefer_local_description
import org.jetbrains.compose.resources.StringResource

enum class ConflictStrategy(val titleResource: StringResource, val descriptionResource: StringResource) {
    MERGE(
        titleResource = Resources.string.merge,
        descriptionResource = Resources.string.merge_description
    ),
    PREFER_IMPORTED(
        titleResource = Resources.string.prefer_imported,
        descriptionResource = Resources.string.prefer_imported_description
    ),
    PREFER_LOCAL(
        titleResource = Resources.string.prefer_local,
        descriptionResource = Resources.string.prefer_local_description
    )
}
