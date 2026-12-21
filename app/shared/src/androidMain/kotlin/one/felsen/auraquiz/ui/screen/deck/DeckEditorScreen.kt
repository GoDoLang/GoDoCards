package one.felsen.auraquiz.ui.screen.deck

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.authors
import org.godolang.cards.app.resources.authors_example
import org.godolang.cards.app.resources.cancel
import org.godolang.cards.app.resources.create_deck
import org.godolang.cards.app.resources.creation_date
import org.godolang.cards.app.resources.deck_description_hint
import org.godolang.cards.app.resources.deck_details
import org.godolang.cards.app.resources.deck_name_example
import org.godolang.cards.app.resources.delete_card
import org.godolang.cards.app.resources.description
import org.godolang.cards.app.resources.edit_deck
import org.godolang.cards.app.resources.name
import org.godolang.cards.app.resources.not_set
import org.godolang.cards.app.resources.save_changes
import org.jetbrains.compose.resources.stringResource
import java.text.SimpleDateFormat
import java.util.*

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DeckEditorScreen(
    isEditMode: Boolean = false,
    initialName: String = "",
    initialDescription: String = "",
    initialAuthors: String = "",
    initialCreationDateMillis: Long? = null,
    onBack: () -> Unit = {},
    onDelete: () -> Unit = {},
    onSave: (name: String, description: String, authors: String, creationDateMillis: Long?) -> Unit = { _, _, _, _ -> }
) {
    val name = rememberTextFieldState(initialName)
    val description = rememberTextFieldState(initialDescription)
    val authors = rememberTextFieldState(initialAuthors)
    val canSave by remember { derivedStateOf { name.text.isNotBlank() } }

    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    val title = stringResource(if (isEditMode) Resources.string.edit_deck else Resources.string.create_deck)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(Resources.string.cancel)
                        )
                    }
                },
                actions = {
                    if (isEditMode) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(Resources.string.delete_card), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    IconButton(
                        onClick = {
                            onSave(
                                name.text.toString().trim(),
                                description.text.toString().trim(),
                                authors.text.toString().trim(),
                                initialCreationDateMillis
                            )
                        },
                        enabled = canSave
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(if (isEditMode) Resources.string.save_changes else Resources.string.create_deck)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        DeckEditorContent(
            innerPadding = innerPadding,
            scrollState = scrollState,
            name = name,
            description = description,
            authors = authors,
            creationDateMillis = initialCreationDateMillis
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun DeckEditorContent(
    innerPadding: PaddingValues,
    scrollState: ScrollState,
    name: TextFieldState,
    description: TextFieldState,
    authors: TextFieldState,
    creationDateMillis: Long?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Resources.string.deck_details),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            state = name,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Resources.string.name)) },
            placeholder = { Text(stringResource(Resources.string.deck_name_example)) },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        OutlinedTextField(
            state = description,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            label = { Text(stringResource(Resources.string.description)) },
            placeholder = { Text(stringResource(Resources.string.deck_description_hint)) },
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4, maxHeightInLines = 4)
        )

        OutlinedTextField(
            state = authors,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Resources.string.authors)) },
            placeholder = { Text(stringResource(Resources.string.authors_example)) },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        Text(
            if (creationDateMillis != null) {
                stringResource(Resources.string.creation_date, creationDateMillis.toPrettyDate())
            } else {
                stringResource(Resources.string.not_set)
            }
        )
    }
}

private fun Long.toPrettyDate(): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return formatter.format(Date(this))
}
