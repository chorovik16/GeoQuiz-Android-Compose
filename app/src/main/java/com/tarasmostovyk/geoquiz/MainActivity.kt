package com.tarasmostovyk.geoquiz

import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarasmostovyk.geoquiz.ui.theme.GeoQuizTheme

data class Question(
    val textResId: Int,
    val answerTrue: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeoQuizTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GeoQuizScreen()
                }
            }
        }
    }
}

@Composable
fun GeoQuizScreen() {
    val context = LocalContext.current

    val fullQuestionBank = remember {
        listOf(
            Question(R.string.q_kyiv, true),
            Question(R.string.q_https, true),
            Question(R.string.q_oceans, false),
            Question(R.string.q_hsts, true),
            Question(R.string.q_sha256, false),
            Question(R.string.q_dnipro, false),
            Question(R.string.q_csp, true),
            Question(R.string.q_carpathians, true),
            Question(R.string.q_android_sandbox, true),
            Question(R.string.q_black_sea, false),
            Question(R.string.q_salt, true),
            Question(R.string.q_amazon, true),
            Question(R.string.q_xframe, true),
            Question(R.string.q_sahara, true),
            Question(R.string.q_git_sha1, true),
            Question(R.string.q_antarctica, true)
        )
    }

    var quizQuestions by remember { mutableStateOf(fullQuestionBank.shuffled().take(8)) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answeredQuestions by remember { mutableStateOf(mapOf<Int, Boolean>()) }
    var feedbackState by remember { mutableStateOf<Boolean?>(null) }

    val currentQuestion = quizQuestions[currentIndex]
    val isCurrentAnswered = answeredQuestions.containsKey(currentIndex)
    val allAnswered = answeredQuestions.size == quizQuestions.size

    fun showTopToast(resId: Int) {
        val toast = Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT)
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 150)
        toast.show()
    }

    fun checkAnswer(userPressedTrue: Boolean) {
        if (isCurrentAnswered) return
        val isCorrect = (userPressedTrue == currentQuestion.answerTrue)
        if (isCorrect) {
            score++
            showTopToast(R.string.correct_toast)
        } else {
            showTopToast(R.string.incorrect_toast)
        }
        feedbackState = isCorrect
        answeredQuestions = answeredQuestions + (currentIndex to isCorrect)
    }

    fun moveToNextUnanswered() {
        feedbackState = null
        if (allAnswered) return
        var next = (currentIndex + 1) % quizQuestions.size
        while (answeredQuestions.containsKey(next)) {
            next = (next + 1) % quizQuestions.size
        }
        currentIndex = next
    }

    fun restartQuiz() {
        quizQuestions = fullQuestionBank.shuffled().take(8)
        currentIndex = 0
        score = 0
        answeredQuestions = emptyMap()
        feedbackState = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.quiz_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.question_progress, currentIndex + 1, quizQuestions.size),
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = stringResource(R.string.score_label, score, quizQuestions.size),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    allAnswered -> {
                        val percent = (score * 100) / quizQuestions.size
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.quiz_finished_title),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(
                                    R.string.quiz_finished_score,
                                    score,
                                    quizQuestions.size,
                                    percent
                                ),
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    feedbackState == true -> {
                        Text(
                            text = stringResource(R.string.correct_toast),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            textAlign = TextAlign.Center
                        )
                    }
                    feedbackState == false -> {
                        Text(
                            text = stringResource(R.string.incorrect_toast),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {
                        Text(
                            text = stringResource(currentQuestion.textResId),
                            fontSize = 19.sp,
                            lineHeight = 26.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!allAnswered) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { checkAnswer(true) },
                        enabled = !isCurrentAnswered,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text(text = stringResource(R.string.true_button), fontSize = 16.sp)
                    }
                    Button(
                        onClick = { checkAnswer(false) },
                        enabled = !isCurrentAnswered,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text(text = stringResource(R.string.false_button), fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { moveToNextUnanswered() },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = stringResource(R.string.next_button), fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_right),
                        contentDescription = stringResource(R.string.next_button)
                    )
                }
            } else {
                Button(
                    onClick = { restartQuiz() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(text = stringResource(R.string.restart_button), fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.author_footer),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

