package one.felsen.auraquiz.ui.screen.deck.card

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import one.felsen.auraquiz.data.card.CardType
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.card_type
import org.godolang.cards.app.resources.flashcard_type
import org.godolang.cards.app.resources.multiple_choice_type
import org.jetbrains.compose.resources.stringResource

@Composable
fun CardTypeSelector(
    selectedType: CardType,
    onTypeSelected: (CardType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = stringResource(
                if (selectedType == CardType.MULTIPLE_CHOICE) Resources.string.multiple_choice_type
                else Resources.string.flashcard_type
            ),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(Resources.string.card_type)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryEditable,
                )
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf(CardType.FLASHCARD, CardType.MULTIPLE_CHOICE).forEach { type ->
                DropdownMenuItem(
                    text = {
                        Text(stringResource(if (type == CardType.MULTIPLE_CHOICE) Resources.string.multiple_choice_type else Resources.string.flashcard_type))
                    },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}
