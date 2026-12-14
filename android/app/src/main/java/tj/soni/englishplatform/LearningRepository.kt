package tj.soni.englishplatform

import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull

data class Lesson(
    val id: String,
    val title: String,
    val description: String?,
    val isPremium: Boolean
)

class LearningRepository {

    suspend fun getLessons(): Result<List<Lesson>> {
        return runCatching {
            val response = SupabaseClient.client.functions.invoke(
                function = "get-lessons"
            )

            val payload = response.body<JsonObject>()

            if (payload["success"]?.jsonPrimitive?.booleanOrNull != true) {
                val message = payload["message"]
                    ?.jsonPrimitive?.contentOrNull
                    ?: "Хатогӣ ҳангоми гирифтани дарсҳо"

                throw Exception(message)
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
}
