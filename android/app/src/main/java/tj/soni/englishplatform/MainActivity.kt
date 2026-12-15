package tj.soni.englishplatform

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private val Purple = Color(0xFF6750A4)
private val Background = Color(0xFFF7F6FC)
private val Dark = Color(0xFF202033)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Purple,
                    background = Background
                )
            ) {
                EnglishPlatformApp()
            }
        }
    }
}

@Composable
fun EnglishPlatformApp() {
    var signedIn by remember {
        mutableStateOf(false)
    }
    var checking by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {
        checking = true
        signedIn = runCatching {
            val status = SupabaseClient.client.auth.sessionStatus.first {
                it !is SessionStatus.Initializing
            }
            status is SessionStatus.Authenticated
        }.getOrDefault(false)
        checking = false
    }

    when {
        checking -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        signedIn -> DashboardScreen(
            onLogout = { signedIn = false }
        )

        else -> AuthScreen(
            onSuccess = { signedIn = true }
        )
    }
}

@Composable
fun DashboardScreen(onLogout: () -> Unit) {
    var dashboardRefreshKey by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableStateOf(0) }
    var selectedLessonId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (selectedLessonId == null) {
                NavigationBar(containerColor = Color.White) {
                    val tabs = listOf("Асосӣ", "Дарсҳо", "Озмун", "Профил")
                    val icons = listOf("⌂", "▤", "🏆", "●")

                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(icons[index], fontSize = 20.sp) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (selectedLessonId != null) {
            LessonDetailScreen(
                lessonId = selectedLessonId!!,
                onBack = { selectedLessonId = null },
                onXpUpdated = { dashboardRefreshKey++ },
                modifier = Modifier.padding(padding)
            )
        } else {
            when (selectedTab) {
                0 -> DashboardHome(
                    modifier = Modifier.padding(padding),
                    refreshTrigger = dashboardRefreshKey
                )

                1 -> LessonsScreen(
                    modifier = Modifier.padding(padding),
                    onLessonClick = { lesson ->
                        selectedLessonId = lesson.id
                    }
                )

                2 -> SimpleScreen(
                    "Озмуни моҳона",
                    "Рейтинг ва натиҷаҳои иштирокчиён."
                )

                3 -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Профили ман",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                runCatching {
                                    SupabaseClient.client.auth.signOut()
                                }
                                onLogout()
                            }
                        }
                    ) {
                        Text("БАРОМАДАН")
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHome(
    modifier: Modifier = Modifier,
    refreshTrigger: Int = 0
) {
    val repository = remember { LearningRepository() }

    var points by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey, refreshTrigger) {
        loading = true
        error = null

        repository.getDashboard()
            .onSuccess { dashboard ->
                points = dashboard.pointsBalance
            }
            .onFailure {
                error = it.message ?: "Хатогӣ ҳангоми гирифтани XP"
            }

        loading = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Purple),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        "Натиҷаи омӯзиши ту",
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(Modifier.height(12.dp))

                    when {
                        loading -> {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        error != null -> {
                            Text(
                                "Маълумот бор нашуд",
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = { refreshKey++ }
                            ) {
                                Text(
                                    "АЗ НАВ КУШОДАН",
                                    color = Color.White
                                )
                            }
                        }

                        else -> {
                            Text(
                                "$points XP",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(14.dp))
                            LinearProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Ҳамаи холҳои ҷамъшудаи ту",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Омӯзиш",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )
        }

        item {
            FeatureCard("📚", "Дарсҳо", "Калимаҳо, грамматика ва машқҳо")
            Spacer(Modifier.height(10.dp))
            FeatureCard("🏆", "Озмуни моҳона", "Бо дигар омӯзандагон рақобат кун")
            Spacer(Modifier.height(10.dp))
            FeatureCard("⭐", "Холҳо", "Холҳои омӯзишӣ ва натиҷаҳои ту")
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Обунаи ту", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("30 рӯзи аввал ройгон", color = Purple, fontWeight = FontWeight.SemiBold)
                    Text("Пас аз давраи озмоишӣ: 5 сомонӣ / моҳ", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun FeatureCard(icon: String, title: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 23.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = Dark)
                Text(description, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SimpleScreen(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Dark)
        Spacer(Modifier.height(12.dp))
        Text(description, color = Color.Gray)
    }
}
