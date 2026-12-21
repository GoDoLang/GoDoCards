package one.felsen.auraquiz.ui.screen.deck.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.add_item
import org.godolang.cards.app.resources.add_pair
import org.godolang.cards.app.resources.card_title_required
import org.godolang.cards.app.resources.explanation_optional
import org.godolang.cards.app.resources.hint_optional
import org.godolang.cards.app.resources.left_side
import org.godolang.cards.app.resources.matching_pairs
import org.godolang.cards.app.resources.remove_item
import org.godolang.cards.app.resources.remove_pair
import org.godolang.cards.app.resources.right_side
import org.jetbrains.compose.resources.stringResource

// --- COMMON FIELDS ---
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CommonCardFields(
    title: TextFieldState,
    hint: TextFieldState,
    explanation: TextFieldState
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            state = title,
            label = { Text(stringResource(Resources.string.card_title_required)) },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine
        )
        OutlinedTextField(
            state = hint,
            label = { Text(stringResource(Resources.string.hint_optional)) },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine
        )
        OutlinedTextField(
            state = explanation,
            label = { Text(stringResource(Resources.string.explanation_optional)) },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
        )
    }
}

// --- DYNAMIC LIST EDITOR ---
@Composable
fun DynamicListEditor(
    listTitle: String,
    items: List<String>,
    onItemChange: (index: Int, newValue: String) -> Unit,
    onAddItem: () -> Unit,
    onRemoveItem: (index: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(listTitle, style = MaterialTheme.typography.titleMedium)
        
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = item,
                    onValueChange = { onItemChange(index, it) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(onClick = { onRemoveItem(index) }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Resources.string.remove_item), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        
        TextButton(onClick = onAddItem) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(Resources.string.add_item))
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DynamicTextFieldListEditor(
    listTitle: String,
    items: List<TextFieldState>,
    onAddItem: () -> Unit,
    onRemoveItem: (index: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(listTitle, style = MaterialTheme.typography.titleMedium)

        items.forEachIndexed { index, itemState ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    state = itemState,
                    modifier = Modifier.weight(1f),
                    lineLimits = TextFieldLineLimits.SingleLine
                )
                IconButton(onClick = { onRemoveItem(index) }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Resources.string.remove_item), tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        TextButton(onClick = onAddItem) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(Resources.string.add_item))
        }
    }
}

// --- DYNAMIC PAIR EDITOR (For Matching Pairs) ---
@Composable
fun DynamicPairEditor(
    pairs: List<Pair<String, String>>,
    onPairChange: (index: Int, left: String, right: String) -> Unit,
    onAddPair: () -> Unit,
    onRemovePair: (index: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(Resources.string.matching_pairs), style = MaterialTheme.typography.titleMedium)
        
        pairs.forEachIndexed { index, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pair.first,
                    onValueChange = { onPairChange(index, it, pair.second) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(Resources.string.left_side)) }
                )
                OutlinedTextField(
                    value = pair.second,
                    onValueChange = { onPairChange(index, pair.first, it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(Resources.string.right_side)) }
                )
                IconButton(onClick = { onRemovePair(index) }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Resources.string.remove_pair), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        TextButton(onClick = onAddPair) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(Resources.string.add_pair))
        }
    }
}
