package tj.soni.englishplatform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private val RankingPurple = Color(0xFF6750A4)
private val RankingBackground = Color(0xFFF7F6FC)
private val RankingDark = Color(0xFF202033)

@Composable
fun GlobalLeaderboardScreen(
    modifier: Modifier = Modifier
) {
    val repository = remember { LearningRepository() }
    val scope = rememberCoroutineScope()

    val entries = remember {
        mutableStateListOf<GlobalLeaderboardEntry>()
    }

    var myRank by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var hasMore by remember { mutableStateOf(true) }

    fun loadFirstPage() {
        scope.launch {
            loading = true
            error = null
            entries.clear()
            hasMore = true

            repository.getGlobalLeaderboard(limit = 100, offset = 0)
                .onSuccess { result ->
                    entries.addAll(result.entries)
                    myRank = result.myRank
                    hasMore = result.entries.size == 100
                }
                .onFailure {
                    error = it.message ?: "Рейтинг бор нашуд"
                }

            loading = false
        }
    }

    fun loadNextPage() {
        if (loadingMore || !hasMore) return

        scope.launch {
            loadingMore = true

            repository.getGlobalLeaderboard(
                limit = 100,
                offset = entries.size
            ).onSuccess { result ->
                entries.addAll(result.entries)
                myRank = result.myRank
                hasMore = result.entries.size == 100
            }.onFailure {
                error = it.message ?: "Саҳифаи навбатӣ бор нашуд"
            }

            loadingMore = false
        }
    }

    LaunchedEffect(Unit) {
        loadFirstPage()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RankingBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 22.dp)
    ) {
        item {
            Text(
                text = "Рейтинги умумӣ",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = RankingDark
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Беҳтарин омӯзандагони English Platform",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }

        item {
            if (myRank != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = RankingPurple
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Ҷойи ту дар рейтинг",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                            Text(
                                "#$myRank",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "🏆",
                            fontSize = 34.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                "ТОП 3",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RankingDark
            )
        }

        if (loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RankingPurple)
                }
            }
        } else if (error != null && entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            error ?: "Хато",
                            color = Color.Red
                        )
                        TextButton(onClick = { loadFirstPage() }) {
                            Text("АЗ НАВ КУШОДАН")
                        }
                    }
                }
            }
        } else if (entries.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (entries.size > 1) {
                        PodiumCard(
                            entry = entries[1],
                            medal = "🥈",
                            modifier = Modifier.weight(1f),
                            height = 118
                        )
                    }

                    PodiumCard(
                        entry = entries[0],
                        medal = "🥇",
                        modifier = Modifier.weight(1f),
                        height = 145
                    )

                    if (entries.size > 2) {
                        PodiumCard(
                            entry = entries[2],
                            medal = "🥉",
                            modifier = Modifier.weight(1f),
                            height = 108
                        )
                    }
                }
            }

            item {
                Text(
                    "ҲАМАИ ОМӮЗАНДАГОН",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = RankingDark
                )
            }

            items(
                items = entries.drop(3),
                key = { it.rankPosition }
            ) { entry ->
                LeaderboardRow(entry)
            }

            if (error != null) {
                item {
                    Text(
                        error ?: "",
                        color = Color.Red,
                        fontSize = 13.sp
                    )
                }
            }

            if (hasMore) {
                item {
                    Button(
                        onClick = { loadNextPage() },
                        enabled = !loadingMore,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RankingPurple
                        )
                    ) {
                        if (loadingMore) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("БЕШТАР НИШОН ДОДАН")
                        }
                    }
                }
            } else {
                item {
                    Text(
                        "Ҳамаи омӯзандагон нишон дода шуданд.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }
        } else if (!loading) {
            item {
                Text(
                    "Ҳоло дар рейтинг иштирокчӣ нест.",
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun PodiumCard(
    entry: GlobalLeaderboardEntry,
    medal: String,
    modifier: Modifier = Modifier,
    height: Int
) {
    Card(
        modifier = modifier.height(height.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(medal, fontSize = 25.sp)
            Text(
                "#${entry.rankPosition}",
                color = RankingPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                entry.username,
                color = RankingDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                "${entry.pointsBalance} XP",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun LeaderboardRow(
    entry: GlobalLeaderboardEntry
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(RankingBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "#${entry.rankPosition}",
                    color = RankingPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                entry.username,
                modifier = Modifier.weight(1f),
                color = RankingDark,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Text(
                "${entry.pointsBalance} XP",
                color = RankingPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
