package one.felsen.auraquiz.ui.screen.settings.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun <T> MultiSelectableList(
    items: List<T>,
    selectedItems: Set<T>,
    indexId: (item: T) -> Any,
    onItemClicked: (item: T) -> Unit,
    content: @Composable (index: Int, item: T) -> Unit
) {
    ListComponent(
        items = items,
        indexId = indexId,
        onItemClicked = onItemClicked,
    ) { index, item ->
        val isSelected = selectedItems.contains(item)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.weight(1f)) {
                content(index, item)
            }

            Checkbox(
                checked = isSelected,
                onCheckedChange = null
            )
        }
    }
}

@Composable
fun <T> ListComponent(
    items: List<T>,
    indexId: (item: T) -> Any,
    onItemClicked: (item: T) -> Unit,
    onItemSwiped: ((item: T) -> Unit)? = null,
    content: @Composable (index: Int, item: T) -> Unit
) {
    val swipeThreshold = with(LocalDensity.current) { 72.dp.toPx() }
    val swipeSlideDistance = with(LocalDensity.current) { 48.dp.toPx() }
    val coroutineScope = rememberCoroutineScope()
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> indexId(item) }
        ) { index, item ->
            val slideOffset = remember(indexId(item)) { Animatable(0f) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = slideOffset.value }
                    .then(
                        if (onItemSwiped != null) Modifier.pointerInput(item, swipeThreshold) {
                            var dragDistance = 0f
                            var swipeHandled = false
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    dragDistance = 0f
                                    swipeHandled = false
                                },
                                onDragEnd = { },
                                onDragCancel = { dragDistance = 0f },
                                onHorizontalDrag = { change, dragAmount ->
                                    dragDistance += dragAmount
                                    if (!swipeHandled && kotlin.math.abs(dragDistance) >= swipeThreshold) {
                                        swipeHandled = true
                                        onItemSwiped(item)
                                        val direction = if (dragDistance < 0f) -1f else 1f
                                        coroutineScope.launch {
                                            slideOffset.animateTo(
                                                direction * swipeSlideDistance,
                                                animationSpec = tween(durationMillis = 130)
                                            )
                                            slideOffset.animateTo(
                                                0f,
                                                animationSpec = tween(durationMillis = 190)
                                            )
                                        }
                                    }
                                    change.consume()
                                }
                            )
                        } else Modifier
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                onClick = {
                    onItemClicked(item)
                }) {
                content(index, item)
            }
        }
    }
}
