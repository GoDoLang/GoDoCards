package one.felsen.auraquiz.ui.screen.deck.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import one.felsen.auraquiz.data.card.CardData
import one.felsen.auraquiz.data.card.CardEntity
import one.felsen.auraquiz.data.card.CardType
import one.felsen.auraquiz.ui.screen.settings.components.SettingToggleRow
import org.godolang.cards.app.resources.Resources
import org.godolang.cards.app.resources.back
import org.godolang.cards.app.resources.back_answer
import org.godolang.cards.app.resources.delete_card
import org.godolang.cards.app.resources.edit_card
import org.godolang.cards.app.resources.front_prompt
import org.godolang.cards.app.resources.new_card
import org.godolang.cards.app.resources.randomize_description
import org.godolang.cards.app.resources.randomize_front_back
import org.godolang.cards.app.resources.save
import org.jetbrains.compose.resources.stringResource

@Composable
fun CardEditorScreen(
    isEditing: Boolean = false, onBack: () -> Unit,
    onSave: (title: String, hint: String, explanation: String, cardData: CardData) -> Unit,
    onDelete: () -> Unit,
    initialCard: CardEntity? = null,
) {
    val data = initialCard?.data
    val initialMultipleChoice = data as? CardData.MultipleChoice
    var selectedCardType by remember(initialCard?.id) {
        mutableStateOf(if (initialMultipleChoice != null) CardType.MULTIPLE_CHOICE else CardType.FLASHCARD)
    }

    val scrollState = rememberScrollState()



    val title = rememberTextFieldState(initialCard?.title ?: "")
    val hint = rememberTextFieldState(initialCard?.hint ?: "")
    val explanation = rememberTextFieldState(initialCard?.explanation ?: "")

    val flashcard = data as? CardData.Flashcard
    val front = rememberTextFieldState(flashcard?.front ?: "")
    val back = rememberTextFieldState(flashcard?.back ?: "")
    var random by remember { mutableStateOf(if(data is CardData.Flashcard) data.random else false) }
    val question = rememberTextFieldState(initialMultipleChoice?.question ?: "")
    val correctAnswer = rememberTextFieldState(initialMultipleChoice?.answer ?: "")
    val distractors = remember(initialCard?.id) {
        mutableStateListOf<TextFieldState>().apply {
            initialMultipleChoice?.distractorAnswers.orEmpty().forEach { add(TextFieldState(it)) }
        }
    }
    val validMultipleChoice by remember {
        derivedStateOf {
            val answer = correctAnswer.text.toString().trim()
            question.text.isNotBlank() && answer.isNotEmpty() &&
                distractors.any {
                    val distractor = it.text.toString().trim()
                    distractor.isNotEmpty() && !distractor.equals(answer, ignoreCase = true)
                }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text(if (isEditing) stringResource(Resources.string.edit_card) else stringResource(Resources.string.new_card)) }, navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Resources.string.back))
                }
            }, actions = {
                if (isEditing) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(Resources.string.delete_card),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                TextButton(
                    enabled = selectedCardType != CardType.MULTIPLE_CHOICE || validMultipleChoice,
                    onClick = {
                        val cardData = when (selectedCardType) {
                            CardType.MULTIPLE_CHOICE -> {
                                val normalizedAnswer = correctAnswer.text.toString().trim()
                                val normalizedDistractors = distractors
                                    .map { it.text.toString().trim() }
                                    .filter { it.isNotEmpty() }
                                    .filterNot { it.equals(normalizedAnswer, ignoreCase = true) }
                                    .distinctBy { it.lowercase() }
                                CardData.MultipleChoice(question.text.toString().trim(), normalizedAnswer, normalizedDistractors)
                            }
                            else -> CardData.Flashcard(
                            front = front.text.toString(),
                            back = back.text.toString(),
                            random = random
                        )
                        }
                        onSave(
                            title.text.toString(),
                            hint.text.toString(),
                            explanation.text.toString(),
                            cardData
                        )
                    }
                ) {
                    Text(stringResource(Resources.string.save))
                }
            })
        }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState), verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            CardTypeSelector(selectedType = selectedCardType, onTypeSelected = { selectedCardType = it })

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // 2. The Dynamic Form

            Column(
                modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. The Common Data (Title, Hint, Explanation)
                CommonCardFields(
                    title = title,
                    hint = hint,
                    explanation = explanation
                )

                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primaryContainer)

                // 2. The Type-Specific Data
                when (selectedCardType) {
                    CardType.FLASHCARD -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            state = front,
                            label = { Text(stringResource(Resources.string.front_prompt)) },
                            modifier = Modifier.fillMaxWidth(),
                            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
                        )
                        OutlinedTextField(
                            state = back,
                            label = { Text(stringResource(Resources.string.back_answer)) },
                            modifier = Modifier.fillMaxWidth(),
                            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)
                        )
                        SettingToggleRow(
                            title = stringResource(Resources.string.randomize_front_back),
                            description = stringResource(Resources.string.randomize_description),
                            checked = random,
                            onCheckedChange = { random = it },
                            enabled = true
                        )
                    }
                    CardType.MULTIPLE_CHOICE -> MultipleChoiceForm(
                        question = question,
                        correctAnswer = correctAnswer,
                        distractors = distractors,
                        onAddDistractor = { distractors.add(TextFieldState()) },
                        onRemoveDistractor = { distractors.removeAt(it) }
                    )
                    else -> Unit
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
