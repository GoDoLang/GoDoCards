package one.felsen.auraquiz.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.uuid.Uuid
import one.felsen.auraquiz.data.card.CardData
import one.felsen.auraquiz.ui.theme.QuizCorrect
import one.felsen.auraquiz.ui.theme.QuizCorrectContainer
import one.felsen.auraquiz.ui.theme.QuizIncorrect
import one.felsen.auraquiz.ui.theme.QuizIncorrectContainer

@Composable
fun MultipleChoiceQuestion(
    cardId: Uuid,
    data: CardData.MultipleChoice,
    onCorrectAnswerRevealed: () -> Unit
) {
    val choices = remember(cardId, data) {
        (listOf(data.answer) + data.distractorAnswers)
            .filter { it.isNotBlank() }
            .distinctBy { it.trim().lowercase() }
            .shuffled()
    }
    val revealedAnswers = remember(cardId) { mutableStateListOf<String>() }
    val appearance = LocalQuizAppearance.current
    val contentColor = if (appearance.useGlassStyle) appearance.contentColor else MaterialTheme.colorScheme.onSurface
    val defaultBorderColor = if (appearance.useGlassStyle) appearance.answerBorderColor
    else MaterialTheme.colorScheme.outlineVariant

    QuizStudyCard(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.weight(1.1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = data.question,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier.weight(3f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                choices.forEach { choice ->
                    val selected = choice in revealedAnswers
                    val isCorrect = choice.equals(data.answer, ignoreCase = true)
                    val backgroundColor = when {
                        selected && isCorrect -> QuizCorrectContainer.copy(alpha = 0.9f)
                        selected -> QuizIncorrectContainer.copy(alpha = 0.9f)
                        else -> Color.Transparent
                    }
                    val choiceContentColor = when {
                        selected && isCorrect -> QuizCorrect
                        selected -> QuizIncorrect
                        else -> contentColor
                    }
                    val borderColor = when {
                        selected && isCorrect -> QuizCorrect
                        selected -> QuizIncorrect
                        else -> defaultBorderColor
                    }

                    Surface(
                        onClick = {
                            if (revealedAnswers.add(choice) && isCorrect) {
                                onCorrectAnswerRevealed()
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = backgroundColor,
                        contentColor = choiceContentColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                choice,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
