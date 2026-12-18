package one.felsen.auraquiz.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuizStudyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val appearance = LocalQuizAppearance.current
    val containerColor = if (appearance.useGlassStyle) {
        appearance.answerColor
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
    }
    val contentColor = if (appearance.useGlassStyle) {
        appearance.contentColor
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (appearance.useGlassStyle) {
        appearance.answerBorderColor
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = contentColor,
        disabledContainerColor = containerColor,
        disabledContentColor = contentColor
    )
    val border = BorderStroke(1.5.dp, borderColor)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)

    if (onClick == null) {
        Card(
            modifier = modifier,
            colors = colors,
            border = border,
            elevation = elevation,
            content = { content() }
        )
    } else {
        Card(
            onClick = onClick,
            modifier = modifier,
            colors = colors,
            border = border,
            elevation = elevation,
            content = { content() }
        )
    }
}
