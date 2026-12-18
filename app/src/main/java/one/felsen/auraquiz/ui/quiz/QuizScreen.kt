package one.felsen.auraquiz.ui.quiz

import one.felsen.auraquiz.ui.NoCardsAvailableException
import androidx.compose.ui.res.stringResource
import org.godolang.cards.R
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import one.felsen.auraquiz.data.card.CardData
import one.felsen.auraquiz.data.card.CardRepository
import one.felsen.auraquiz.settings.SettingsRepository
import one.felsen.auraquiz.ui.UiState
import one.felsen.auraquiz.viewmodel.QuizViewModel
import one.felsen.fsrskt.fsrs6.FsrsRating

@Composable
fun QuizScreen(
    cardRepository: CardRepository,
    settingsRepository: SettingsRepository,
    appearance: QuizAppearance = QuizAppearance.Default,
    onDismiss: (() -> Unit) = {},
    onLockScreen: Boolean = false
) {

    val deckDetailsViewModel = viewModel { QuizViewModel(cardRepository, settingsRepository) }
    val uiState by deckDetailsViewModel.uiState.collectAsStateWithLifecycle()

    val backgroundColor = appearance.backgroundColor ?: MaterialTheme.colorScheme.background

    CompositionLocalProvider(LocalQuizAppearance provides appearance) {
        val quizContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(WindowInsets.safeDrawing.asPaddingValues())
                    .padding(
                        horizontal = appearance.horizontalPadding,
                        vertical = appearance.verticalPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                when (val state = uiState) {
                    is UiState.Error -> {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = if (state.cause is NoCardsAvailableException) {
                                    stringResource(R.string.no_cards_available_for_study)
                                } else state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    is UiState.Loading -> {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = stringResource(R.string.please_wait),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    is UiState.Success -> {
                        val cardWithData = state.data
                        var answerChosen by remember(cardWithData.card.id) {
                            mutableStateOf(cardWithData.card.data !is CardData.MultipleChoice)
                        }
                        QuizQuestionCard(cardWithData.card.hint, cardWithData.card.explanation, cardWithData.cardData == null)

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (val cardData = cardWithData.card.data) {
                                is CardData.Flashcard -> QuizAnswerOption(
                                    front = cardData.front,
                                    back = cardData.back,
                                )
                                is CardData.MultipleChoice -> MultipleChoiceQuestion(
                                    cardId = cardWithData.card.id,
                                    data = cardData,
                                    onCorrectAnswerRevealed = { answerChosen = true }
                                )
                                else -> QuizAnswerOption(
                                    front = stringResource(R.string.unsupported_card_type),
                                    back = stringResource(R.string.check_back_later),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val haptic = LocalHapticFeedback.current

                            RatingButton(
                                text = stringResource(R.string.again),
                                icon = Icons.Default.Refresh,
                                brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF334155))),
                                contentColor = Color.White,
                                modifier = Modifier.weight(1f),
                                enabled = answerChosen,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    deckDetailsViewModel.rateCard(FsrsRating.AGAIN)
                                }
                            )
                            RatingButton(
                                text = stringResource(R.string.hard),
                                icon = Icons.Default.Warning,
                                brush = Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))),
                                contentColor = Color.White,
                                modifier = Modifier.weight(1f),
                                enabled = answerChosen,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    deckDetailsViewModel.rateCard(FsrsRating.HARD)
                                }
                            )
                            RatingButton(
                                text = stringResource(R.string.good),
                                icon = Icons.Default.ThumbUp,
                                brush = Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                                contentColor = Color.White,
                                modifier = Modifier.weight(1f),
                                enabled = answerChosen,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    deckDetailsViewModel.rateCard(FsrsRating.GOOD)
                                }
                            )
                            RatingButton(
                                text = stringResource(R.string.easy),
                                icon = Icons.Default.Star,
                                brush = Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
                                contentColor = Color.White,
                                modifier = Modifier.weight(1f),
                                enabled = answerChosen,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    deckDetailsViewModel.rateCard(FsrsRating.EASY)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (onLockScreen) {
            SwipeToDismissContainer(
                onDismiss = onDismiss,
                enabled = true,
                backgroundTapToDismiss = true,
                scrimColor = Color(0x66000000),
                content = quizContent
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = backgroundColor
            ) {
                SwipeToDismissContainer(
                    onDismiss = onDismiss,
                    enabled = false,
                    content = quizContent
                )
            }
        }
    }
}

@Composable
fun RatingButton(
    text: String,
    brush: Brush,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (enabled) brush else Brush.horizontalGradient(
                    listOf(Color(0xFF64748B), Color(0xFF475569))
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(PaddingValues(horizontal = 8.dp, vertical = 4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().basicMarquee()
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
