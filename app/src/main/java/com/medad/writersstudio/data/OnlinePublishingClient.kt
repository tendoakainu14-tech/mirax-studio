package com.medad.writersstudio.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class OnlineServerConfig(
    val url: String,
    val anonKey: String
) {
    val cleanUrl: String get() = url.trim().trimEnd('/')
    val cleanKey: String get() = anonKey.trim()
    val isConfigured: Boolean get() = cleanUrl.startsWith("http") && cleanKey.length > 20
}

data class OnlineAuthResult(
    val accessToken: String,
    val userId: String,
    val email: String,
    val penName: String,
    val requiresEmailConfirm: Boolean = false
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

class OnlinePublishingClient {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    suspend fun testConnection(config: OnlineServerConfig): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "أدخل رابط Supabase ومفتاح Anon Key أولاً." }
            val (code, body) = request(
                method = "GET",
                url = "${config.cleanUrl}/rest/v1/published_novels?select=id&limit=1",
                apiKey = config.cleanKey
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "تعذّر الاتصال بالسيرفر (رمز $code). تأكد من تشغيل ملف SQL في Supabase."))
            }
            val list = json.decodeFromString<List<JsonObject>>(body)
            list.size
        }
    }

    suspend fun signUp(
        config: OnlineServerConfig,
        email: String,
        password: String,
        penName: String
    ): Result<OnlineAuthResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "يرجى ربط سيرفر Supabase أولاً." }
            val cleanPen = penName.trim().ifBlank { email.substringBefore("@") }
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
                put("data", buildJsonObject { put("pen_name", cleanPen) })
            }.toString()

            val (code, body) = request(
                method = "POST",
                url = "${config.cleanUrl}/auth/v1/signup",
                apiKey = config.cleanKey,
                body = payload
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "تعذّر إنشاء الحساب (رمز $code)."))
            }
            val root = json.parseToJsonElement(body).jsonObject
            val token = root["access_token"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val userObj = root["user"]?.jsonObject ?: root
            val uid = userObj["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val returnedEmail = userObj["email"]?.jsonPrimitive?.contentOrNull ?: email.trim()

            OnlineAuthResult(
                accessToken = token,
                userId = uid,
                email = returnedEmail,
                penName = cleanPen,
                requiresEmailConfirm = token.isBlank()
            )
        }
    }

    suspend fun signIn(
        config: OnlineServerConfig,
        email: String,
        password: String
    ): Result<OnlineAuthResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "يرجى ربط سيرفر Supabase أولاً." }
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
            }.toString()

            val (code, body) = request(
                method = "POST",
                url = "${config.cleanUrl}/auth/v1/token?grant_type=password",
                apiKey = config.cleanKey,
                body = payload
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "بيانات الدخول غير صحيحة (رمز $code)."))
            }
            val root = json.parseToJsonElement(body).jsonObject
            val token = root["access_token"]?.jsonPrimitive?.contentOrNull
                ?: error("لم يُرجع السيرفر رمز دخول صالح.")
            val userObj = root["user"]?.jsonObject
            val uid = userObj?.get("id")?.jsonPrimitive?.contentOrNull.orEmpty()
            val returnedEmail = userObj?.get("email")?.jsonPrimitive?.contentOrNull ?: email.trim()
            val metaPen = userObj?.get("user_metadata")?.jsonObject?.get("pen_name")?.jsonPrimitive?.contentOrNull
                ?: returnedEmail.substringBefore("@")

            OnlineAuthResult(
                accessToken = token,
                userId = uid,
                email = returnedEmail,
                penName = metaPen
            )
        }
    }

    suspend fun fetchPublishedNovels(config: OnlineServerConfig): Result<List<OnlineNovel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(config.isConfigured) { "السيرفر غير مربوط بعد." }
                val (code, body) = request(
                    method = "GET",
                    url = "${config.cleanUrl}/rest/v1/published_novels?select=*&order=updated_at.desc&limit=100",
                    apiKey = config.cleanKey
                )
                if (code !in 200..299) {
                    error(parseErrorMessage(body, "تعذّر جلب الروايات المنشورة ($code)."))
                }
                json.decodeFromString<List<OnlineNovel>>(body)
            }
        }

    suspend fun fetchNovelChapters(config: OnlineServerConfig, novelId: String): Result<List<OnlineChapter>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encodedId = URLEncoder.encode(novelId, "UTF-8")
                val (code, body) = request(
                    method = "GET",
                    url = "${config.cleanUrl}/rest/v1/published_chapters?novel_id=eq.$encodedId&select=*&order=order_index.asc",
                    apiKey = config.cleanKey
                )
                if (code !in 200..299) {
                    error(parseErrorMessage(body, "تعذّر تحميل الفصول ($code)."))
                }
                json.decodeFromString<List<OnlineChapter>>(body)
            }
        }

    suspend fun fetchNovelComments(config: OnlineServerConfig, novelId: String): Result<List<OnlineComment>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encodedId = URLEncoder.encode(novelId, "UTF-8")
                val (code, body) = request(
                    method = "GET",
                    url = "${config.cleanUrl}/rest/v1/published_comments?novel_id=eq.$encodedId&select=*&order=created_at.desc&limit=60",
                    apiKey = config.cleanKey
                )
                if (code !in 200..299) {
                    error(parseErrorMessage(body, "تعذّر تحميل التعليقات ($code)."))
                }
                json.decodeFromString<List<OnlineComment>>(body)
            }
        }

    suspend fun postComment(
        config: OnlineServerConfig,
        accessToken: String,
        novelId: String,
        userId: String,
        authorName: String,
        commentBody: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank() && userId.isNotBlank()) { "سجّل الدخول أولاً لإضافة تعليق." }
            val payload = buildJsonObject {
                put("novel_id", novelId)
                put("user_id", userId)
                put("author_name", authorName.ifBlank { "قارئ" })
                put("body", commentBody.trim())
            }.toString()

            val (code, body) = request(
                method = "POST",
                url = "${config.cleanUrl}/rest/v1/published_comments",
                apiKey = config.cleanKey,
                bearerToken = accessToken,
                body = payload
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "تعذّر إرسال التعليق ($code)."))
            }
        }
    }

    suspend fun incrementViews(config: OnlineServerConfig, novelId: String) = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject { put("target_novel_id", novelId) }.toString()
            request(
                method = "POST",
                url = "${config.cleanUrl}/rest/v1/rpc/increment_novel_views",
                apiKey = config.cleanKey,
                body = payload
            )
        }
    }

    suspend fun incrementLikes(config: OnlineServerConfig, novelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject { put("target_novel_id", novelId) }.toString()
            val (code, body) = request(
                method = "POST",
                url = "${config.cleanUrl}/rest/v1/rpc/increment_novel_likes",
                apiKey = config.cleanKey,
                body = payload
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "تعذّر تسجيل الإعجاب ($code)."))
            }
        }
    }

    suspend fun publishNovel(
        config: OnlineServerConfig,
        accessToken: String,
        userId: String,
        penName: String,
        novel: Novel,
        selectedChapterIds: Set<String>,
        includeCover: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isConfigured) { "يرجى ربط سيرفر Supabase أولاً." }
            require(accessToken.isNotBlank() && userId.isNotBlank()) { "يرجى تسجيل الدخول بحسابك أولاً للنشر." }

            val chaptersToPublish = novel.chapters
                .sortedBy { it.orderIndex }
                .filter { it.id in selectedChapterIds }
            require(chaptersToPublish.isNotEmpty()) { "اختر فصلاً واحداً على الأقل للنشر." }

            val onlineNovelId = novel.publishedOnlineId?.takeIf { it.isNotBlank() } ?: novel.id

            // Optional cover upload to Supabase Storage public 'covers' bucket
            var uploadedCoverUrl: String? = null
            if (includeCover && !novel.coverImagePath.isNullOrBlank()) {
                val coverFile = File(novel.coverImagePath)
                if (coverFile.exists() && coverFile.length() in 1..(6 * 1024 * 1024)) {
                    val objectPath = "$userId/${onlineNovelId}.jpg"
                    val (upCode, _) = uploadBinary(
                        url = "${config.cleanUrl}/storage/v1/object/covers/$objectPath",
                        apiKey = config.cleanKey,
                        bearerToken = accessToken,
                        bytes = coverFile.readBytes(),
                        contentType = "image/jpeg"
                    )
                    if (upCode in 200..299) {
                        uploadedCoverUrl = "${config.cleanUrl}/storage/v1/object/public/covers/$objectPath"
                    }
                }
            }

            val totalWords = chaptersToPublish.sumOf { it.wordCount }
            val novelPayload = buildJsonObject {
                put("id", onlineNovelId)
                put("author_id", userId)
                put("author_name", novel.author.ifBlank { penName.ifBlank { "كاتب ميراكس" } })
                put("title", novel.title)
                put("subtitle", novel.subtitle)
                put("genre", novel.genre)
                put("synopsis", novel.synopsis)
                put("status", novel.status)
                if (uploadedCoverUrl != null) put("cover_url", uploadedCoverUrl)
                put("cover_preset_id", novel.coverPresetId)
                put("cover_is_3d", novel.coverIs3D)
                put("chapters_count", chaptersToPublish.size)
                put("total_words", totalWords)
            }.toString()

            val (nCode, nBody) = request(
                method = "POST",
                url = "${config.cleanUrl}/rest/v1/published_novels?on_conflict=id",
                apiKey = config.cleanKey,
                bearerToken = accessToken,
                body = novelPayload,
                extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
            )
            if (nCode !in 200..299) {
                error(parseErrorMessage(nBody, "تعذّر نشر بيانات الرواية ($nCode)."))
            }

            // Replace old published chapters for this novel cleanly
            val encodedId = URLEncoder.encode(onlineNovelId, "UTF-8")
            request(
                method = "DELETE",
                url = "${config.cleanUrl}/rest/v1/published_chapters?novel_id=eq.$encodedId",
                apiKey = config.cleanKey,
                bearerToken = accessToken
            )

            val chapterObjects = chaptersToPublish.mapIndexed { idx, ch ->
                OnlineChapter(
                    id = "${onlineNovelId}_${ch.id}",
                    novelId = onlineNovelId,
                    authorId = userId,
                    title = ch.title,
                    summary = ch.summary,
                    content = ch.content,
                    orderIndex = idx,
                    wordCount = ch.wordCount
                )
            }
            val chaptersPayload = json.encodeToString(chapterObjects)
            val (cCode, cBody) = request(
                method = "POST",
                url = "${config.cleanUrl}/rest/v1/published_chapters?on_conflict=id",
                apiKey = config.cleanKey,
                bearerToken = accessToken,
                body = chaptersPayload,
                extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
            )
            if (cCode !in 200..299) {
                error(parseErrorMessage(cBody, "تم نشر الغلاف لكن تعذّر رفع الفصول ($cCode)."))
            }

            onlineNovelId
        }
    }

    suspend fun unpublishNovel(
        config: OnlineServerConfig,
        accessToken: String,
        onlineNovelId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(accessToken.isNotBlank()) { "سجّل الدخول أولاً." }
            val encodedId = URLEncoder.encode(onlineNovelId, "UTF-8")
            val (code, body) = request(
                method = "DELETE",
                url = "${config.cleanUrl}/rest/v1/published_novels?id=eq.$encodedId",
                apiKey = config.cleanKey,
                bearerToken = accessToken
            )
            if (code !in 200..299) {
                error(parseErrorMessage(body, "تعذّر إلغاء نشر الرواية ($code)."))
            }
        }
    }

    private fun request(
        method: String,
        url: String,
        apiKey: String,
        bearerToken: String? = null,
        body: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("apikey", apiKey)
            setRequestProperty("Authorization", "Bearer ${bearerToken?.takeIf { it.isNotBlank() } ?: apiKey}")
            setRequestProperty("Accept", "application/json")
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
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

    private fun uploadBinary(
        url: String,
        apiKey: String,
        bearerToken: String,
        bytes: ByteArray,
        contentType: String
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 25000
            doOutput = true
            setRequestProperty("apikey", apiKey)
            setRequestProperty("Authorization", "Bearer $bearerToken")
            setRequestProperty("Content-Type", contentType)
            setRequestProperty("x-upsert", "true")
        }
        try {
            conn.outputStream.use { it.write(bytes) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return code to text
        } finally {
            conn.disconnect()
        }
    }

    private fun parseErrorMessage(raw: String, fallback: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            val msg = (obj["msg"] as? JsonPrimitive)?.contentOrNull
                ?: (obj["message"] as? JsonPrimitive)?.contentOrNull
                ?: (obj["error_description"] as? JsonPrimitive)?.contentOrNull
                ?: (obj["error"] as? JsonPrimitive)?.contentOrNull
            if (!msg.isNullOrBlank()) msg else fallback
        }.getOrElse { fallback }
    }
}
