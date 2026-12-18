package one.felsen.auraquiz.ui.quiz

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuizQuestionCard(
    hint: String,
    explanation: String,
    isNew: Boolean
) {
    QuizStudyCard(modifier = Modifier.fillMaxWidth().height(72.dp)) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            QuizMetadataChips(hint, explanation, isNew)
        }
    }
}

