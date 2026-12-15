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

                2 -> GlobalLeaderboardScreen(
                    modifier = Modifier.padding(padding)
                )

                3 -> ProfileScreen(
                    modifier = Modifier.padding(padding),
                    refreshTrigger = dashboardRefreshKey,
                    onLogout = {
                        scope.launch {
                            runCatching {
                                SupabaseClient.client.auth.signOut()
                            }
                            onLogout()
                        }
                    }
                )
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
                             val currentLevel = points / 100 + 1
val currentLevelXp = points % 100
val progress = currentLevelXp / 100f
val remainingXp = 100 - currentLevelXp

Text(
    "$points XP",
    color = Color.White,
    fontSize = 34.sp,
    fontWeight = FontWeight.Bold
)

Spacer(Modifier.height(12.dp))

Text(
    "LEVEL $currentLevel",
    color = Color.White,
    fontSize = 21.sp,
    fontWeight = FontWeight.Bold
)

Spacer(Modifier.height(10.dp))

LinearProgressIndicator(
    progress = { progress },
    modifier = Modifier.fillMaxWidth(),
    color = Color.White,
    trackColor = Color.White.copy(alpha = 0.25f)
)

Spacer(Modifier.height(8.dp))

Text(
    "$currentLevelXp / 100 XP",
    color = Color.White
)

Text(
    "То Level ${currentLevel + 1}: $remainingXp XP мондааст",
    color = Color.White.copy(alpha = 0.85f)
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

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    refreshTrigger: Int = 0,
    onLogout: () -> Unit
) {
    val repository = remember { LearningRepository() }
    val scope = rememberCoroutineScope()

    var points by remember { mutableIntStateOf(0) }
    var completedCount by remember { mutableIntStateOf(0) }
    var displayName by remember { mutableStateOf<String?>(null) }
    var username by remember { mutableStateOf("") }
    var usernameDraft by remember { mutableStateOf("") }
    var usernameSaving by remember { mutableStateOf(false) }
    var usernameMessage by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey, refreshTrigger) {
        loading = true
        error = null

        repository.getDashboard()
            .onSuccess { dashboard ->
                points = dashboard.pointsBalance
                completedCount = dashboard.completedCount
                displayName = dashboard.displayName
                username = dashboard.username.orEmpty()
                usernameDraft = dashboard.username.orEmpty()
            }
            .onFailure {
                error = it.message ?: "Хатогӣ ҳангоми гирифтани профил"
            }

        loading = false
    }

    val currentLevel = points / 100 + 1

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            Text(
                "Профили ман",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Purple),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        displayName ?: "Омӯзандаи English Platform",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    if (loading) {
                        CircularProgressIndicator(color = Color.White)
                    } else if (error != null) {
                        Text(error!!, color = Color.White)
                        TextButton(onClick = { refreshKey++ }) {
                            Text("АЗ НАВ КУШОДАН", color = Color.White)
                        }
                    } else {
                        Text(
                            "$points XP",
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text("LEVEL $currentLevel", color = Color.White)
                        Text(
                            "Машқҳои анҷомёфта: $completedCount",
                            color = Color.White
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Username-и ман",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )

                    Text(
                        "Ин ном дар рейтинги умумӣ нишон дода мешавад.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = usernameDraft,
                        onValueChange = {
                            usernameDraft = it.lowercase()
                            usernameMessage = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Username") },
                        placeholder = { Text("масалан: soni_2026") }
                    )

                    Button(
                        onClick = {
                            scope.launch {
                                usernameSaving = true
                                usernameMessage = null
                                usernameError = false

                                repository.updateUsername(usernameDraft.trim())
                                    .onSuccess { updated ->
                                        username = updated
                                        usernameDraft = updated
                                        usernameMessage = "Username бомуваффақият иваз шуд."
                                    }
                                    .onFailure {
                                        usernameError = true
                                        usernameMessage =
                                            it.message ?: "Username иваз нашуд."
                                    }

                                usernameSaving = false
                            }
                        },
                        enabled = !usernameSaving &&
                            usernameDraft.trim() != username &&
                            usernameDraft.trim().matches(
                                Regex("^[a-z0-9_]{3,20}$")
                            ),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        )
                    ) {
                        if (usernameSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("ЗАХИРА КАРДАНИ USERNAME")
                        }
                    }

                    if (usernameMessage != null) {
                        Text(
                            usernameMessage!!,
                            color = if (usernameError) Color.Red
                                else Color(0xFF2E7D32),
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        "3–20 аломат: ҳарфҳои англисӣ, рақам ва _",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Text(
                "Дастовардҳои ман",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )
        }

        if (!loading && error == null) {
            item {
                AchievementCard(
                    icon = "🎯",
                    title = "First Step",
                    description = "Аввалин машқро анҷом деҳ",
                    progress = completedCount.coerceAtMost(1),
                    target = 1
                )
            }

            item {
                AchievementCard(
                    icon = "⭐",
                    title = "100 XP Club",
                    description = "100 хол ҷамъ кун",
                    progress = points.coerceAtMost(100),
                    target = 100
                )
            }

            item {
                AchievementCard(
                    icon = "📚",
                    title = "10 Exercises",
                    description = "10 машқро анҷом деҳ",
                    progress = completedCount.coerceAtMost(10),
                    target = 10
                )
            }

            item {
                AchievementCard(
                    icon = "👑",
                    title = "Level 5",
                    description = "Ба Level 5 бирас",
                    progress = points.coerceAtMost(400),
                    target = 400
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("БАРОМАДАН")
            }
        }
    }
}

@Composable
fun AchievementCard(
    icon: String,
    title: String,
    description: String,
    progress: Int,
    target: Int
) {
    val unlocked = progress >= target
    val fraction = (progress.toFloat() / target).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) Color(0xFFE8F5E9) else Color.White
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 30.sp)

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )

                    Text(
                        description,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    if (unlocked) "КУШОДА" else "ҚУЛФ",
                    color = if (unlocked) Color(0xFF2E7D32) else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth(),
                color = if (unlocked) Color(0xFF2E7D32) else Purple,
                trackColor = Color.LightGray.copy(alpha = 0.35f)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "$progress / $target",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
