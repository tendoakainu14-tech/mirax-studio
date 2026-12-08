package com.medad.writersstudio.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

const val MIRAX_CLOUD_BASE_URL = "https://mirax-studio-cloud.vercel.app"

data class OnlineAuthResult(
    val accessToken: String,
    val userId: String,
    val email: String,
    val penName: String,
    val role: String = "user",
    val points: Int = 0,
    val level: Int = 1,
    val rank: String = "قارئ مبتدئ",
    val createdAt: String = ""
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
    @SerialName("flagged_plagiarism") val flaggedPlagiarism: Boolean = false,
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

@Serializable
data class OnlineUserProfile(
    val id: String = "",
    val penName: String = "كاتب ميراكس",
    val bio: String = "",
    val avatarUrl: String? = null,
    val bannerUrl: String? = null,
    val points: Int = 0,
    val level: Int = 1,
    val rank: String = "قارئ مبتدئ",
    val nextLevelPoints: Int = 100,
    val createdAt: String = "",
    val totalViews: Int = 0,
    val totalLikes: Int = 0,
    val publishedCount: Int = 0,
    val publishedNovels: List<OnlineNovel> = emptyList()
)

@Serializable
data class PlagiarismAlert(
    val id: String = "",
    val type: String = "auto_tracker",
    val suspectNovelId: String = "",
    val suspectTitle: String = "",
    val suspectAuthor: String = "",
    val originalNovelId: String = "",
    val originalTitle: String = "",
    val originalAuthor: String = "",
    val similarity: Int = 0,
    val reason: String = "",
    val createdAt: String = ""
)

data class AdminDashboardData(
    val usersCount: Int,
    val novelsCount: Int,
    val alertsCount: Int,
    val totalViews: Int,
    val novels: List<OnlineNovel>,
    val alerts: List<PlagiarismAlert>
)

data class OnlineNovelDetails(
    val chapters: List<OnlineChapter>,
    val comments: List<OnlineComment>
)

class OnlinePublishingClient(
    private val baseUrl: String = MIRAX_CLOUD_BASE_URL
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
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

    suspend fun fetchProfile(userId: String, accessToken: String? = null): Result<OnlineUserProfile> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(userId, "UTF-8")
                val (code, body) = request("GET", "$baseUrl/api/profile?id=$encoded", bearerToken = accessToken)
                if (code !in 200..299) error(parseError(body, "تعذّر تحميل الملف الشخصي ($code)."))
                json.decodeFromString<OnlineUserProfile>(body)
            }
        }

    suspend fun updateProfile(
        accessToken: String,
        bio: String? = null,
        avatarPath: String? = null,
        clearAvatar: Boolean = false,
        bannerPath: String? = null,
        clearBanner: Boolean = false
    ): Result<OnlineUserProfile> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank()) { "يرجى تسجيل الدخول أولاً." }
            val avatarBase64 = if (!avatarPath.isNullOrBlank()) {
                encodeResizedJpegBase64(avatarPath, maxDimension = 512, quality = 84)
                    ?: error("تعذّر معالجة الصورة الشخصية المختارة.")
            } else null
            val bannerBase64 = if (!bannerPath.isNullOrBlank()) {
                encodeResizedJpegBase64(bannerPath, maxDimension = 1024, quality = 84)
                    ?: error("تعذّر معالجة صورة الخلفية المختارة.")
            } else null

            val payload = buildJsonObject {
                if (bio != null) put("bio", bio.trim())
                if (avatarBase64 != null) put("avatarBase64", avatarBase64)
                if (clearAvatar) put("clearAvatar", true)
                if (bannerBase64 != null) put("bannerBase64", bannerBase64)
                if (clearBanner) put("clearBanner", true)
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/profile", bearerToken = accessToken, body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر تحديث الملف الشخصي ($code)."))
            json.decodeFromString<OnlineUserProfile>(body)
        }
    }

    suspend fun fetchPublishedNovels(): Result<List<OnlineNovel>> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = request("GET", "$baseUrl/api/novels")
            if (code !in 200..299) error(parseError(body, "تعذّر تحميل الروايات المنشورة ($code)."))
            json.decodeFromString<List<OnlineNovel>>(body)
        }
    }

    suspend fun fetchNovelDetails(novelId: String, accessToken: String? = null): Result<OnlineNovelDetails> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(novelId, "UTF-8")
                val (code, body) = request("GET", "$baseUrl/api/novel?id=$encoded", bearerToken = accessToken)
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

            val coverBase64 = if (includeCover && !novel.coverImagePath.isNullOrBlank()) {
                encodeResizedJpegBase64(novel.coverImagePath, maxDimension = 960, quality = 82)
            } else null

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

            val (code, body) = request("POST", "$baseUrl/api/novels", bearerToken = accessToken, body = payload)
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
                val (code, body) = request("DELETE", "$baseUrl/api/novels?id=$encoded", bearerToken = accessToken)
                if (code !in 200..299) error(parseError(body, "تعذّر إلغاء نشر الرواية ($code)."))
            }
        }

    suspend fun likeNovel(novelId: String, accessToken: String? = null): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("action", "like")
                put("novelId", novelId)
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/novel", bearerToken = accessToken, body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر تسجيل الإعجاب ($code)."))
            val obj = json.parseToJsonElement(body).jsonObject
            obj["likes_count"]?.jsonPrimitive?.intOrNull ?: 1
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
            val (code, body) = request("POST", "$baseUrl/api/novel", bearerToken = accessToken, body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر إرسال التعليق ($code)."))
        }
    }

    suspend fun reportPlagiarism(novelId: String, reason: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("action", "report")
                put("novelId", novelId)
                put("reason", reason.trim())
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/novel", body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر إرسال البلاغ ($code)."))
        }
    }

    // ── Hidden Moderator API (Returns full persistent Admin session) ────────

    suspend fun adminLogin(passcode: String, email: String = "", penName: String = ""): Result<OnlineAuthResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = buildJsonObject {
                    put("action", "login")
                    put("passcode", passcode)
                    if (email.isNotBlank()) put("email", email.trim())
                    if (penName.isNotBlank()) put("penName", penName.trim())
                }.toString()
                val (code, body) = request("POST", "$baseUrl/api/admin", body = payload)
                if (code !in 200..299) error(parseError(body, "كلمة سر المشرفين غير صحيحة ($code)."))
                parseAuthResult(body, defaultRole = "admin")
            }
        }

    suspend fun fetchAdminDashboard(adminToken: String): Result<AdminDashboardData> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = request("GET", "$baseUrl/api/admin", bearerToken = adminToken)
            if (code !in 200..299) error(parseError(body, "تعذّر تحميل لوحة المشرفين ($code)."))
            val root = json.parseToJsonElement(body).jsonObject
            val stats = root["stats"]?.jsonObject
            val novels = root["novels"]?.jsonArray?.let {
                json.decodeFromString<List<OnlineNovel>>(it.toString())
            } ?: emptyList()
            val alerts = root["alerts"]?.jsonArray?.let {
                json.decodeFromString<List<PlagiarismAlert>>(it.toString())
            } ?: emptyList()
            AdminDashboardData(
                usersCount = stats?.get("usersCount")?.jsonPrimitive?.intOrNull ?: 0,
                novelsCount = stats?.get("novelsCount")?.jsonPrimitive?.intOrNull ?: novels.size,
                alertsCount = stats?.get("alertsCount")?.jsonPrimitive?.intOrNull ?: alerts.size,
                totalViews = stats?.get("totalViews")?.jsonPrimitive?.intOrNull ?: 0,
                novels = novels,
                alerts = alerts
            )
        }
    }

    suspend fun adminDeleteNovel(adminToken: String, novelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("action", "delete_novel")
                put("novelId", novelId)
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/admin", bearerToken = adminToken, body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر حذف القصة ($code)."))
        }
    }

    suspend fun adminDismissAlert(adminToken: String, alertId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("action", "dismiss_alert")
                put("alertId", alertId)
            }.toString()
            val (code, body) = request("POST", "$baseUrl/api/admin", bearerToken = adminToken, body = payload)
            if (code !in 200..299) error(parseError(body, "تعذّر تجاهل التنبيه ($code)."))
        }
    }

    /**
     * Automatically scales down & compresses large gallery/camera images (e.g. 8MB Samsung photos)
     * into crisp lightweight JPEG bytes so avatar & cover uploads ALWAYS succeed rapidly.
     */
    private fun encodeResizedJpegBase64(filePath: String, maxDimension: Int, quality: Int): String? {
        val file = File(filePath)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimension * 2 || bounds.outHeight / sampleSize > maxDimension * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return@runCatching null
            val scale = minOf(
                maxDimension.toFloat() / decoded.width.coerceAtLeast(1),
                maxDimension.toFloat() / decoded.height.coerceAtLeast(1),
                1f
            )
            val finalBmp = if (scale < 1f) {
                val w = (decoded.width * scale).toInt().coerceAtLeast(1)
                val h = (decoded.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, w, h, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else decoded

            val out = ByteArrayOutputStream()
            finalBmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
            finalBmp.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun parseAuthResult(body: String, defaultRole: String = "user"): OnlineAuthResult {
        val obj = json.parseToJsonElement(body).jsonObject
        val token = obj["accessToken"]?.jsonPrimitive?.contentOrNull
            ?: obj["adminToken"]?.jsonPrimitive?.contentOrNull
            ?: error("استجابة غير متوقعة من السيرفر.")
        return OnlineAuthResult(
            accessToken = token,
            userId = obj["userId"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            email = obj["email"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            penName = obj["penName"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            role = obj["role"]?.jsonPrimitive?.contentOrNull ?: defaultRole,
            points = obj["points"]?.jsonPrimitive?.intOrNull ?: 0,
            level = obj["level"]?.jsonPrimitive?.intOrNull ?: 1,
            rank = obj["rank"]?.jsonPrimitive?.contentOrNull ?: "قارئ مبتدئ",
            createdAt = obj["createdAt"]?.jsonPrimitive?.contentOrNull.orEmpty()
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
