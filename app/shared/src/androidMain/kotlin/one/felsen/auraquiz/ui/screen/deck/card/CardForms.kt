package one.felsen.auraquiz.ui.screen.deck.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.back_answer
import org.godolang.cards.app.resources.correct_answer
import org.godolang.cards.app.resources.correct_sequence
import org.godolang.cards.app.resources.correct_word
import org.godolang.cards.app.resources.extra_distractors
import org.godolang.cards.app.resources.front_prompt
import org.godolang.cards.app.resources.is_statement_true
import org.godolang.cards.app.resources.note_content
import org.godolang.cards.app.resources.question
import org.godolang.cards.app.resources.sentence_template
import org.godolang.cards.app.resources.statement
import org.godolang.cards.app.resources.wrong_answers
import org.godolang.cards.app.resources.wrong_word_options
import org.jetbrains.compose.resources.stringResource

// 1. FLASHCARD
@Composable
fun FlashcardForm() {
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = front, onValueChange = { front = it },
            label = { Text(stringResource(Resources.string.front_prompt)) }, modifier = Modifier.fillMaxWidth(), minLines = 3
        )
        OutlinedTextField(
            value = back, onValueChange = { back = it },
            label = { Text(stringResource(Resources.string.back_answer)) }, modifier = Modifier.fillMaxWidth(), minLines = 3
        )
    }
}

// 2. SENTENCE BUILDER
@Composable
fun SentenceBuilderForm() {
    val sequence = remember { mutableStateListOf("The", "quick", "brown", "fox") }
    val distractors = remember { mutableStateListOf<String>() }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        DynamicListEditor(
            listTitle = stringResource(Resources.string.correct_sequence),
            items = sequence,
            onItemChange = { index, value -> sequence[index] = value },
            onAddItem = { sequence.add("") },
            onRemoveItem = { sequence.removeAt(it) }
        )
        HorizontalDivider()
        DynamicListEditor(
            listTitle = stringResource(Resources.string.extra_distractors),
            items = distractors,
            onItemChange = { index, value -> distractors[index] = value },
            onAddItem = { distractors.add("") },
            onRemoveItem = { distractors.removeAt(it) }
        )
    }
}

// 3. NOTE
@Composable
fun NoteForm() {
    var body by remember { mutableStateOf("") }
    OutlinedTextField(
        value = body, onValueChange = { body = it },
        label = { Text(stringResource(Resources.string.note_content)) }, modifier = Modifier.fillMaxWidth(), minLines = 5
    )
}

// 4. MULTIPLE CHOICE
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MultipleChoiceForm(
    question: TextFieldState,
    correctAnswer: TextFieldState,
    distractors: List<TextFieldState>,
    onAddDistractor: () -> Unit,
    onRemoveDistractor: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            state = question,
            label = { Text(stringResource(Resources.string.question)) },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
        )
        OutlinedTextField(
            state = correctAnswer,
            label = { Text(stringResource(Resources.string.correct_answer)) },
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine
        )
        HorizontalDivider()
        DynamicTextFieldListEditor(
            listTitle = stringResource(Resources.string.wrong_answers),
            items = distractors,
            onAddItem = onAddDistractor,
            onRemoveItem = onRemoveDistractor
        )
    }
}

// 5. BINARY CHOICE
@Composable
fun BinaryChoiceForm() {
    var statement by remember { mutableStateOf("") }
    var isTrue by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = statement, onValueChange = { statement = it },
            label = { Text(stringResource(Resources.string.statement)) }, modifier = Modifier.fillMaxWidth(), minLines = 2
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(Resources.string.is_statement_true), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = isTrue, onCheckedChange = { isTrue = it })
        }
    }
}

// 6. FILL-IN-THE-BLANK
@Composable
fun FillInTheBlankForm() {
    var template by remember { mutableStateOf("The capital of France is ___.") }
    var correctAnswer by remember { mutableStateOf("") }
    val distractors = remember { mutableStateListOf<String>() }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = template, onValueChange = { template = it },
            label = { Text(stringResource(Resources.string.sentence_template)) },
            modifier = Modifier.fillMaxWidth(), minLines = 2
        )
        OutlinedTextField(
            value = correctAnswer, onValueChange = { correctAnswer = it },
            label = { Text(stringResource(Resources.string.correct_word)) }, modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider()
        DynamicListEditor(
            listTitle = stringResource(Resources.string.wrong_word_options),
            items = distractors,
            onItemChange = { index, value -> distractors[index] = value },
            onAddItem = { distractors.add("") },
            onRemoveItem = { distractors.removeAt(it) }
        )
    }
}

// 7. MATCHING PAIRS
@Composable
fun MatchingPairsForm() {
    val pairs = remember { mutableStateListOf(Pair("", "")) }

    DynamicPairEditor(
        pairs = pairs,
        onPairChange = { index, left, right -> pairs[index] = Pair(left, right) },
        onAddPair = { pairs.add(Pair("", "")) },
        onRemovePair = { pairs.removeAt(it) }
    )
}
