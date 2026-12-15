package tj.soni.englishplatform

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LessonDetailScreen(
    lessonId: String,
    onBack: () -> Unit,
    onXpUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repository = remember { LearningRepository() }

    var lesson by remember { mutableStateOf<LessonDetail?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var resultSuccess by remember { mutableStateOf<Boolean?>(null) }
    var earnedXp by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    BackHandler(onBack = onBack)

    LaunchedEffect(lessonId, refreshKey) {
        loading = true
        error = null

        repository.getLessonDetail(lessonId)
            .onSuccess { lesson = it }
            .onFailure {
                error = it.message ?: "Хатогӣ ҳангоми гирифтани дарс"
            }

        loading = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Бозгашт")
        }

        when {
            loading -> {
                Box(
                    Modifier.fillMaxWidth().padding(60.dp)
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Text(
                    error ?: "Хато",
                    color = MaterialTheme.colorScheme.error
                )
                Button(
                    onClick = {
                        lesson = null
                        loading = true
                        error = null
                        refreshKey++
                    }
                ) {
                    Text("АЗ НАВ КУШОДАН")
                }
            }

            lesson != null -> {
                val data = lesson!!

                Text(
                    data.title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                if (data.isPremium) {
                    Text("PREMIUM", color = Color(0xFFB7791F))
                } else {
                    Text("ДАРСИ РОЙГОН", color = Color(0xFF27864A))
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    "ШАРҲИ ДАРС",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        data.explanation.ifBlank {
                            data.description ?: "Шарҳи дарс дастрас нест."
                        },
                        modifier = Modifier.padding(16.dp),
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    "МИСОЛҲО",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                data.examples.forEach { example ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            example,
                            modifier = Modifier.padding(14.dp),
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                HorizontalDivider()

                Spacer(Modifier.height(18.dp))

                Text(
                    "МАШҚҲО",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                if (data.exercises.isEmpty()) {
                    Text("Барои ин дарс ҳоло машқ вуҷуд надорад.")
                } else if (completed) {
                    Text(
                        "Офарин! Ҳамаи машқҳои ин дарс иҷро шуданд.",
                        color = Color(0xFF27864A),
                        fontWeight = FontWeight.Bold
                    )
                    Text("XP-и гирифташуда: +$earnedXp")
                } else {
                    val exercise = data.exercises[questionIndex]

                    Text(
                        "Саволи ${questionIndex + 1} аз ${data.exercises.size}",
                        color = Color.Gray
                    )

                    LinearProgressIndicator(
                        progress = {
                            (questionIndex + 1).toFloat() /
                                data.exercises.size.toFloat()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )

                    Text(
                        exercise.question,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(14.dp))

                    exercise.options.forEach { option ->
                        val selected = selectedAnswer == option

                        OutlinedButton(
                            onClick = {
                                if (!checking && resultSuccess != true) {
                                    selectedAnswer = option
                                    resultMessage = null
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            enabled = !checking && resultSuccess != true,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            )
                        ) {
                            Text(
                                option,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    resultMessage?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            it,
                            color = if (resultSuccess == true) {
                                Color(0xFF27864A)
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    if (resultSuccess == true) {
                        Button(
                            onClick = {
                                if (questionIndex + 1 < data.exercises.size) {
                                    questionIndex++
                                    selectedAnswer = null
                                    resultMessage = null
                                    resultSuccess = null
                                } else {
                                    completed = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (questionIndex + 1 < data.exercises.size) {
                                    "САВОЛИ БАЪДӢ"
                                } else {
                                    "АНҶОМИ ДАРС"
                                }
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                val answer = selectedAnswer

                                if (answer != null && !checking) {
                                    checking = true

                                    // Ҷавоб танҳо ба сервер фиристода мешавад.
                                    // Мукофот танҳо аз натиҷаи сервер гирифта мешавад.
                                }
                            },
                            enabled = selectedAnswer != null && !checking,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (checking) "САНҶИШ..." else "САНҶИДАН"
                            )
                        }
                    }

                    LaunchedEffect(checking) {
                        if (checking) {
                            val answer = selectedAnswer
                            if (answer != null) {
                                repository.submitAnswer(
                                    exercise.id,
                                    answer
                                ).onSuccess { result ->
                                    resultSuccess = result.success
                                    resultMessage = result.message

                                    if (result.success) {
                                        earnedXp += result.pointsEarned
                                        onXpUpdated()
                                    }
                                }.onFailure {
                                    resultSuccess = false
                                    resultMessage = it.message
                                        ?: "Хатогӣ ҳангоми санҷиш"
                                }
                            }
                            checking = false
                        }
                    }
                }
            }
        }
    }
}
