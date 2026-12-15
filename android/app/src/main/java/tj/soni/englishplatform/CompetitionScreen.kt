package tj.soni.englishplatform

import androidx.compose.foundation.background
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
import kotlinx.coroutines.launch

private val CompetitionPurple = Color(0xFF6750A4)
private val CompetitionBackground = Color(0xFFF7F6FC)
private val CompetitionDark = Color(0xFF202033)

@Composable
fun CompetitionScreen(
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CompetitionBackground)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CompetitionBackground,
            contentColor = CompetitionPurple
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Озмуни моҳона") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Рейтинги умумӣ") }
            )
        }

        when (selectedTab) {
            0 -> MonthlyCompetitionContent(
                modifier = Modifier.weight(1f)
            )
            1 -> GlobalLeaderboardScreen(
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MonthlyCompetitionContent(
    modifier: Modifier = Modifier
) {
    val repository = remember { LearningRepository() }
    val scope = rememberCoroutineScope()

    var competitions by remember {
        mutableStateOf<List<Competition>>(emptyList())
    }

    var selectedCompetition by remember {
        mutableStateOf<Competition?>(null)
    }

    var leaderboard by remember {
        mutableStateOf<List<CompetitionLeaderboardEntry>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var joining by remember { mutableStateOf(false) }
    var joined by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun loadCompetitions() {
        scope.launch {
            loading = true
            error = null

            repository.getCompetitions()
                .onSuccess { result ->
                    competitions = result
                    if (selectedCompetition == null) {
                        selectedCompetition = result.firstOrNull()
                    }
                }
                .onFailure {
                    error = it.message ?: "Озмунҳо бор нашуданд"
                }

            loading = false
        }
    }

    fun loadLeaderboard(competitionId: String) {
        scope.launch {
            repository.getCompetitionLeaderboard(competitionId)
                .onSuccess {
                    leaderboard = it
                }
                .onFailure {
                    error = it.message ?: "Рейтинг бор нашуд"
                }
        }
    }

    LaunchedEffect(Unit) {
        loadCompetitions()
    }

    LaunchedEffect(selectedCompetition?.id) {
        selectedCompetition?.id?.let {
            leaderboard = emptyList()
            joined = false
            message = null
            loadLeaderboard(it)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Text(
                text = "Озмуни моҳона",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = CompetitionDark
            )
            Text(
                text = "Дониши худро санҷ ва барои ҷойи аввал мубориза бар.",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }

        if (loading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CompetitionPurple)
                }
            }
        }

        error?.let { errorText ->
            item {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = { loadCompetitions() }) {
                    Text("Аз нав кӯшиш кардан")
                }
            }
        }

        if (!loading && competitions.isEmpty() && error == null) {
            item {
                Text(
                    text = "Ҳоло озмуни фаъол нест.",
                    color = CompetitionDark
                )
            }
        }

        items(competitions, key = { it.id }) { competition ->
            val isSelected = selectedCompetition?.id == competition.id

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        Color(0xFFEAE3FA)
                    } else {
                        Color.White
                    }
                ),
                onClick = {
                    selectedCompetition = competition
                }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = competition.title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = CompetitionDark
                    )

                    competition.description?.let {
                        Text(
                            text = it,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }

                    Text(
                        text = "Иштирок: ройгон",
                        color = CompetitionPurple,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Text(
                        text = "Ҷоиза: ${competition.prizePool} хол",
                        color = CompetitionDark
                    )

                    Text(
                        text = if (isSelected) "Интихоб шудааст" else "Дидани рейтинг",
                        color = CompetitionPurple,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        selectedCompetition?.let { competition ->
            item {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Text(
                    text = "Ҳамроҳшавӣ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CompetitionDark
                )

                Button(
                    onClick = {
                        scope.launch {
                            joining = true
                            message = null
                            error = null

                            repository.joinCompetition(competition.id)
                                .onSuccess {
                                    joined = true
                                    message = "Шумо ба озмун ҳамроҳ шудед!"
                                    loadLeaderboard(competition.id)
                                }
                                .onFailure {
                                    error = it.message ?: "Ҳамроҳшавӣ иҷро нашуд"
                                }

                            joining = false
                        }
                    },
                    enabled = !joining && !joined,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CompetitionPurple
                    )
                ) {
                    if (joining) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (joined) "Шумо ҳамроҳ шудед" else "Ҳамроҳ шудан")
                    }
                }

                message?.let {
                    Text(
                        text = it,
                        color = Color(0xFF24834A),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Text(
                    text = "Рейтинги иштирокчиён",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CompetitionDark,
                    modifier = Modifier.padding(top = 18.dp)
                )
            }

            if (leaderboard.isEmpty()) {
                item {
                    Text(
                        text = "Ҳоло натиҷаи рейтинг мавҷуд нест.",
                        color = Color.Gray
                    )
                }
            }

            items(leaderboard) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${entry.rankPosition}",
                            color = CompetitionPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Text(
                            text = entry.displayName,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 14.dp),
                            color = CompetitionDark,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "${entry.score} хол",
                            color = CompetitionPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
