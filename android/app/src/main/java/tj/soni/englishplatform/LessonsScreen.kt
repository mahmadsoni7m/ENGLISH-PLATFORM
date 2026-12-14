package tj.soni.englishplatform

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LessonsScreen(
    modifier: Modifier = Modifier,
    onLessonClick: (Lesson) -> Unit
) {
    val repository = remember { LearningRepository() }

    var lessons by remember { mutableStateOf<List<Lesson>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey) {
        loading = true
        error = null

        repository.getLessons()
            .onSuccess { lessons = it }
            .onFailure {
                error = it.message ?: "Хатогӣ ҳангоми гирифтани дарсҳо"
            }

        loading = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Text(
            "Дарсҳои англисӣ",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Зина ба зина забони англисиро омӯз.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        when {
            loading -> {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        error ?: "Хато",
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(onClick = { refreshKey++ }) {
                        Text("АЗ НАВ КУШОДАН")
                    }
                }
            }

            lessons.isEmpty() -> {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ҳоло дарсҳо вуҷуд надоранд.")
                }
            }

            else -> {
                Text(
                    "Ҳамаи дарсҳо: ${lessons.size}",
                    color = Color.Gray,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(lessons, key = { it.id }) { lesson ->
                        Card(
                            onClick = { onLessonClick(lesson) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(
                                    lesson.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                lesson.description?.let {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        it,
                                        color = Color.Gray,
                                        fontSize = 14.sp
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    if (lesson.isPremium) "PREMIUM" else "РОЙГОН",
                                    color = if (lesson.isPremium) {
                                        Color(0xFFB7791F)
                                    } else {
                                        Color(0xFF27864A)
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "БАРОИ ОМӮЗИШ ПАХШ КУНЕД →",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
