package com.medad.writersstudio.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

const val MIRAX_CLOUD_BASE_URL = "https://mirax-studio-cloud.vercel.app"

data class OnlineAuthResult(
    val accessToken: String,
    val userId: String,
    val email: String,
    val penName: String
)

@Serializable
data class OnlineNovel(
    val id: String = "",
    @SerialName("author_id") val authorId: String = "",
    @SerialName("author_name") val authorName: String = "كاتب ميراكس",
    val title: String = "",
    val subtitle: String = "",
    val genre: String = "خيال علمي",
    val synopsis: String = "",
    val status: String = "قيد الكتابة",
    @SerialName("cover_url") val coverUrl: String? = null,
    @SerialName("cover_preset_id") val coverPresetId: String = CoverPreset.MIDNIGHT_GOLD.id,
    @SerialName("cover_is_3d") val coverIs3D: Boolean = false,
    @SerialName("chapters_count") val chaptersCount: Int = 0,
    @SerialName("total_words") val totalWords: Int = 0,
    @SerialName("views_count") val viewsCount: Int = 0,
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
data class OnlineChapter(
    val id: String = "",
    @SerialName("novel_id") val novelId: String = "",
    @SerialName("author_id") val authorId: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    @SerialName("order_index") val orderIndex: Int = 0,
    @SerialName("word_count") val wordCount: Int = 0
)

@Serializable
data class OnlineComment(
    val id: String = "",
    @SerialName("novel_id") val novelId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("author_name") val authorName: String = "قارئ",
    val body: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

data class OnlineNovelDetails(
    val chapters: List<OnlineChapter>,
    val comments: List<OnlineComment>
)

/**
 * Live Production Client for Mirax Studio Cloud (https://mirax-studio-cloud.vercel.app).
 * Zero manual setup — works immediately for every author and reader out of the box.
 */
class OnlinePublishingClient(
    private val baseUrl: String = MIRAX_CLOUD_BASE_URL
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    suspend fun checkHealth(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = request("GET", "$baseUrl/api/health")
            if (code !in 200..299) error(parseError(body, "تعذّر الوصول لسيرفر ميراكس السحابي ($code)."))
            val obj = json.parseToJsonElement(body).jsonObject
            obj["novelsCount"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        }
    }

    suspend fun signUp(email: String, password: String, penName: String): Result<OnlineAuthResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = buildJsonObject {
                    put("action", "signup")
                    put("email", email.trim())
                    put("password", password)
                    put("penName", penName.trim())
                }.toString()
                val (code, body) = request("POST", "$baseUrl/api/auth", body = payload)
                if (code !in 200..299) error(parseError(body, "تعذّر إنشاء الحساب ($code)."))
                parseAuthResult(body)
            }
        }

    suspend fun signIn(email: String, password: String): Result<OnlineAuthResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = buildJsonObject {
                    put("action", "signin")
                    put("email", email.trim())
                    put("password", password)
                }.toString()
                val (code, body) = request("POST", "$baseUrl/api/auth", body = payload)
                if (code !in 200..299) error(parseError(body, "بيانات الدخول غير صحيحة ($code)."))
                parseAuthResult(body)
            }
        }

    suspend fun fetchPublishedNovels(): Result<List<OnlineNovel>> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = request("GET", "$baseUrl/api/novels")
            if (code !in 200..299) error(parseError(body, "تعذّر تحميل الروايات المنشورة ($code)."))
            json.decodeFromString<List<OnlineNovel>>(body)
        }
    }

    suspend fun fetchNovelDetails(novelId: String): Result<OnlineNovelDetails> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(novelId, "UTF-8")
            val (code, body) = request("GET", "$baseUrl/api/novel?id=$encoded")
            if (code !in 200..299) error(parseError(body, "تعذّر تحميل فصول الرواية ($code)."))
            val root = json.parseToJsonElement(body).jsonObject
            val chapters = root["chapters"]?.jsonArray?.let {
                json.decodeFromString<List<OnlineChapter>>(it.toString())
            } ?: emptyList()
            val comments = root["comments"]?.jsonArray?.let {
                json.decodeFromString<List<OnlineComment>>(it.toString())
            } ?: emptyList()
            OnlineNovelDetails(chapters = chapters, comments = comments)
        }
    }

    suspend fun publishNovel(
        accessToken: String,
        penName: String,
        novel: Novel,
        selectedChapterIds: Set<String>,
        includeCover: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank()) { "يرجى تسجيل الدخول أولاً للنشر." }
            val chaptersToPublish = novel.chapters
                .sortedBy { it.orderIndex }
                .filter { it.id in selectedChapterIds }
            require(chaptersToPublish.isNotEmpty()) { "اختر فصلاً واحداً على الأقل للنشر." }

            val onlineNovelId = novel.publishedOnlineId?.takeIf { it.isNotBlank() } ?: novel.id

            var coverBase64: String? = null
            if (includeCover && !novel.coverImagePath.isNullOrBlank()) {
                val file = File(novel.coverImagePath)
                if (file.exists() && file.length() in 1..(2 * 1024 * 1024)) {
                    coverBase64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                }
            }

            val chaptersJson: JsonArray = buildJsonArray {
                chaptersToPublish.forEachIndexed { idx, ch ->
                    add(buildJsonObject {
                        put("id", ch.id)
                        put("title", ch.title)
                        put("summary", ch.summary)
                        put("content", ch.content)
                        put("order_index", idx)
                        put("word_count", ch.wordCount)
                    })
                }
            }

            val payload = buildJsonObject {
                put("id", onlineNovelId)
                put("author_name", novel.author.ifBlank { penName.ifBlank { "كاتب ميراكس" } })
                put("title", novel.title)
                put("subtitle", novel.subtitle)
                put("genre", novel.genre)
                put("synopsis", novel.synopsis)
                put("status", novel.status)
                put("cover_preset_id", novel.coverPresetId)
                put("cover_is_3d", novel.coverIs3D)
                if (coverBase64 != null) put("coverBase64", coverBase64)
                put("chapters", chaptersJson)
            }.toString()

            val (code, body) = request(
                method = "POST",
                url = "$baseUrl/api/novels",
                bearerToken = accessToken,
                body = payload
            )
            if (code !in 200..299) error(parseError(body, "تعذّر نشر الرواية ($code)."))
            val obj = json.parseToJsonElement(body).jsonObject
            obj["id"]?.jsonPrimitive?.contentOrNull ?: onlineNovelId
        }
    }

    suspend fun unpublishNovel(accessToken: String, onlineNovelId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(accessToken.isNotBlank()) { "يرجى تسجيل الدخول أولاً." }
                val encoded = URLEncoder.encode(onlineNovelId, "UTF-8")
                val (code, body) = request(
                    method = "DELETE",
                    url = "$baseUrl/api/novels?id=$encoded",
                    bearerToken = accessToken
                )
                if (code !in 200..299) error(parseError(body, "تعذّر إلغاء نشر الرواية ($code)."))
            }
        }

    suspend fun likeNovel(novelId: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("action", "like")
                put("novelId", novelId)
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/novel", body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر تسجيل الإعجاب ($code)."))
            val obj = json.parseToJsonElement(body).jsonObject
            obj["likes_count"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 1
        }
    }

    suspend fun postComment(
        accessToken: String,
        novelId: String,
        authorName: String,
        commentBody: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank()) { "سجّل الدخول أولاً لإضافة تعليق." }
            val payload = buildJsonObject {
                put("action", "comment")
                put("novelId", novelId)
                put("authorName", authorName.ifBlank { "قارئ" })
                put("body", commentBody.trim())
            }.toString()
            val (code, body) = request(
                method = "POST",
                url = "$baseUrl/api/novel",
                bearerToken = accessToken,
                body = payload
            )
            if (code !in 200..299) error(parseError(body, "تعذّر إرسال التعليق ($code)."))
        }
    }

    private fun parseAuthResult(body: String): OnlineAuthResult {
        val obj = json.parseToJsonElement(body).jsonObject
        val token = obj["accessToken"]?.jsonPrimitive?.contentOrNull
            ?: error("استجابة غير متوقعة من السيرفر.")
        return OnlineAuthResult(
            accessToken = token,
            userId = obj["userId"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            email = obj["email"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            penName = obj["penName"]?.jsonPrimitive?.contentOrNull.orEmpty()
        )
    }

    private fun request(
        method: String,
        url: String,
        bearerToken: String? = null,
        body: String? = null
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 25000
            setRequestProperty("Accept", "application/json")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (body != null) {
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return code to text
        } finally {
            conn.disconnect()
        }
    }

    private fun parseError(raw: String, fallback: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            val msg = (obj["error"] as? JsonPrimitive)?.contentOrNull
                ?: (obj["message"] as? JsonPrimitive)?.contentOrNull
            if (!msg.isNullOrBlank()) msg else fallback
        }.getOrElse { fallback }
    }
}
