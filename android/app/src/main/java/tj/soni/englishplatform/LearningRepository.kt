package tj.soni.englishplatform

import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

data class Lesson(
    val id: String,
    val title: String,
    val description: String?,
    val isPremium: Boolean
)

data class LessonExercise(
    val id: String,
    val question: String,
    val options: List<String>,
    val pointsReward: Int
)

data class LessonDetail(
    val id: String,
    val title: String,
    val description: String?,
    val explanation: String,
    val examples: List<String>,
    val isPremium: Boolean,
    val exercises: List<LessonExercise>
)

data class DashboardData(
    val displayName: String?,
    val username: String?,
    val pointsBalance: Int,
    val subscriptionStatus: String?,
    val completedCount: Int
)

data class GlobalLeaderboardEntry(
    val username: String,
    val pointsBalance: Int,
    val rankPosition: Long
)

data class GlobalLeaderboardData(
    val entries: List<GlobalLeaderboardEntry>,
    val myRank: Long?,
    val limit: Int,
    val offset: Int
)

data class Competition(
    val id: String,
    val title: String,
    val description: String?,
    val startDate: String,
    val endDate: String,
    val entryFee: Int,
    val prizePool: Int
)

data class CompetitionLeaderboardEntry(
    val rankPosition: Long,
    val displayName: String,
    val score: Int
)

data class AnswerResult(
    val success: Boolean,
    val message: String,
    val pointsEarned: Int
)

class LearningRepository {

    suspend fun getDashboard(): Result<DashboardData> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-dashboard"
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани натиҷа"
                )
            }

            val profile = payload["profile"] as? JsonObject
                ?: throw Exception("Маълумоти профил ёфт нашуд")

            DashboardData(
                displayName = profile["display_name"]
                    ?.jsonPrimitive?.contentOrNull,
                username = profile["username"]
                    ?.jsonPrimitive?.contentOrNull,
                pointsBalance = profile["points_balance"]
                    ?.jsonPrimitive?.intOrNull ?: 0,
                subscriptionStatus = profile["subscription_status"]
                    ?.jsonPrimitive?.contentOrNull,
                completedCount = profile["completed_count"]
                    ?.jsonPrimitive?.intOrNull ?: 0
            )
        }
    }

    suspend fun getGlobalLeaderboard(
        limit: Int = 100,
        offset: Int = 0
    ): Result<GlobalLeaderboardData> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-global-leaderboard",
                body = buildJsonObject {
                    put("limit", limit)
                    put("offset", offset)
                }
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани рейтинг"
                )
            }

            val entries = payload["leaderboard"]?.jsonArray
                ?.map { item ->
                    val entry = item as JsonObject

                    GlobalLeaderboardEntry(
                        username = entry["username"]
                            ?.jsonPrimitive?.contentOrNull ?: "Unknown",
                        pointsBalance = entry["points_balance"]
                            ?.jsonPrimitive?.intOrNull ?: 0,
                        rankPosition = entry["rank_position"]
                            ?.jsonPrimitive?.longOrNull ?: 0L
                    )
                } ?: emptyList()

            GlobalLeaderboardData(
                entries = entries,
                myRank = payload["my_rank"]
                    ?.jsonPrimitive?.longOrNull,
                limit = payload["limit"]
                    ?.jsonPrimitive?.intOrNull ?: limit,
                offset = payload["offset"]
                    ?.jsonPrimitive?.intOrNull ?: offset
            )
        }
    }

    suspend fun updateUsername(username: String): Result<String> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "update-username",
                body = buildJsonObject {
                    put("username", username)
                }
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Username иваз карда нашуд"
                )
            }

            payload["username"]?.jsonPrimitive?.contentOrNull
                ?: throw Exception("Username дар ҷавоб ёфт нашуд")
        }
    }

    suspend fun getLessons(): Result<List<Lesson>> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-lessons"
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани дарсҳо"
                )
            }

            val lessonsJson = payload["lessons"]?.jsonArray
                ?: throw Exception("Рӯйхати дарсҳо ёфт нашуд")

            lessonsJson.map { item ->
                val lesson = item as JsonObject

                Lesson(
                    id = lesson["id"]!!.jsonPrimitive.content,
                    title = lesson["title"]!!.jsonPrimitive.content,
                    description = lesson["description"]
                        ?.jsonPrimitive?.contentOrNull,
                    isPremium = lesson["is_premium"]
                        ?.jsonPrimitive?.booleanOrNull ?: false
                )
            }
        }
    }

    suspend fun getLessonDetail(
        lessonId: String
    ): Result<LessonDetail> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-lesson-detail",
                body = buildJsonObject {
                    put("lesson_id", lessonId)
                }
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани дарс"
                )
            }

            val lesson = payload["lesson"] as? JsonObject
                ?: throw Exception("Маълумоти дарс ёфт нашуд")

            val content = lesson["content"] as? JsonObject

            val explanation = content
                ?.get("explanation")
                ?.jsonPrimitive
                ?.contentOrNull ?: ""

            val examples = content
                ?.get("examples")
                ?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?: emptyList()

            val exercises = lesson["exercises"]
                ?.jsonArray
                ?.map { item ->
                    val exercise = item as JsonObject

                    LessonExercise(
                        id = exercise["id"]!!.jsonPrimitive.content,
                        question = exercise["question"]!!.jsonPrimitive.content,
                        options = exercise["options"]
                            ?.jsonArray
                            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                            ?: emptyList(),
                        pointsReward = exercise["points_reward"]
                            ?.jsonPrimitive?.intOrNull ?: 10
                    )
                } ?: emptyList()

            LessonDetail(
                id = lesson["id"]!!.jsonPrimitive.content,
                title = lesson["title"]!!.jsonPrimitive.content,
                description = lesson["description"]
                    ?.jsonPrimitive?.contentOrNull,
                explanation = explanation,
                examples = examples,
                isPremium = lesson["is_premium"]
                    ?.jsonPrimitive?.booleanOrNull ?: false,
                exercises = exercises
            )
        }
    }

    suspend fun submitAnswer(
        exerciseId: String,
        answer: String
    ): Result<AnswerResult> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "submit-answer",
                body = buildJsonObject {
                    put("exercise_id", exerciseId)
                    put("answer", answer)
                }
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми фиристодани ҷавоб"
                )
            }

            val result = payload["result"] as? JsonObject
                ?: throw Exception("Натиҷаи санҷиш дастрас нест")

            AnswerResult(
                success = result["success"]
                    ?.jsonPrimitive?.booleanOrNull ?: false,
                message = result["message"]
                    ?.jsonPrimitive?.contentOrNull
                    ?: "Натиҷа дастрас нест",
                pointsEarned = result["points_earned"]
                    ?.jsonPrimitive?.intOrNull ?: 0
            )
        }
    }

    suspend fun getCompetitions(): Result<List<Competition>> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-competitions"
            )
            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани озмунҳо"
                )
            }

            payload["competitions"]?.jsonArray?.map { item ->
                val c = item as JsonObject
                Competition(
                    id = c["id"]!!.jsonPrimitive.content,
                    title = c["title"]!!.jsonPrimitive.content,
                    description = c["description"]?.jsonPrimitive?.contentOrNull,
                    startDate = c["start_date"]!!.jsonPrimitive.content,
                    endDate = c["end_date"]!!.jsonPrimitive.content,
                    entryFee = c["entry_fee"]?.jsonPrimitive?.intOrNull ?: 0,
                    prizePool = c["prize_pool"]?.jsonPrimitive?.intOrNull ?: 0
                )
            } ?: emptyList()
        }
    }

    suspend fun joinCompetition(competitionId: String): Result<String> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "join-competition",
                body = buildJsonObject {
                    put("competition_id", competitionId)
                }
            )
            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Ҳамроҳ шудан ба озмун муваффақ нашуд"
                )
            }

            payload["result"]?.toString() ?: "Муваффақият"
        }
    }

    suspend fun getCompetitionLeaderboard(
        competitionId: String
    ): Result<List<CompetitionLeaderboardEntry>> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-leaderboard",
                body = buildJsonObject {
                    put("competition_id", competitionId)
                }
            )
            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                throw Exception(
                    payload["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Хатогӣ ҳангоми гирифтани рейтинги озмун"
                )
            }

            payload["leaderboard"]?.jsonArray?.map { item ->
                val entry = item as JsonObject
                CompetitionLeaderboardEntry(
                    rankPosition = entry["rank_position"]?.jsonPrimitive?.longOrNull ?: 0L,
                    displayName = entry["display_name"]?.jsonPrimitive?.contentOrNull
                        ?: "Истифодабаранда",
                    score = entry["score"]?.jsonPrimitive?.intOrNull ?: 0
                )
            } ?: emptyList()
        }
    }

}
