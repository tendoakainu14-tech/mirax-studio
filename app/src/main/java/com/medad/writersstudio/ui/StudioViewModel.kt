package com.medad.writersstudio.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.medad.writersstudio.data.BackupSummary
import com.medad.writersstudio.data.Chapter
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.CharacterChemistry
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.AdminDashboardData
import com.medad.writersstudio.data.OnlineAuthResult
import com.medad.writersstudio.data.OnlineChapter
import com.medad.writersstudio.data.OnlineComment
import com.medad.writersstudio.data.OnlineNovel
import com.medad.writersstudio.data.OnlineNovelDetails
import com.medad.writersstudio.data.OnlinePublishingClient
import com.medad.writersstudio.data.OnlineUserProfile
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.data.StudioRepository
import com.medad.writersstudio.data.StudioSettings
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.WorldMapPin
import com.medad.writersstudio.data.countWords
import com.medad.writersstudio.data.todayDateKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudioRepository(application.applicationContext)
    private val onlineClient = OnlinePublishingClient()

    private val _db = MutableStateFlow(StudioDatabase())
    val db: StateFlow<StudioDatabase> = _db.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _onlineNovels = MutableStateFlow<List<OnlineNovel>>(emptyList())
    val onlineNovels: StateFlow<List<OnlineNovel>> = _onlineNovels.asStateFlow()

    private val _onlineProfile = MutableStateFlow<OnlineUserProfile?>(null)
    val onlineProfile: StateFlow<OnlineUserProfile?> = _onlineProfile.asStateFlow()

    private val _onlineLoading = MutableStateFlow(false)
    val onlineLoading: StateFlow<Boolean> = _onlineLoading.asStateFlow()

    private val _onlineError = MutableStateFlow<String?>(null)
    val onlineError: StateFlow<String?> = _onlineError.asStateFlow()

    init {
        viewModelScope.launch {
            _db.value = repository.loadDatabase()
            _isLoading.value = false
        }
    }

    private fun updateAndPersist(transform: (StudioDatabase) -> StudioDatabase) {
        val updated = transform(_db.value)
        _db.value = updated
        viewModelScope.launch {
            repository.saveDatabase(updated)
        }
    }

    suspend fun importMediaImage(uri: Uri, prefix: String = "media"): String? =
        repository.importImage(uri, prefix)

    fun updateSettings(transform: (StudioSettings) -> StudioSettings) {
        updateAndPersist { current ->
            current.copy(settings = transform(current.settings))
        }
    }

    fun saveNovel(
        existingId: String? = null,
        title: String,
        subtitle: String,
        author: String,
        genre: String,
        synopsis: String,
        status: String,
        targetWordCount: Int,
        coverImagePath: String?,
        coverPresetId: String,
        coverIs3D: Boolean
    ): String {
        val now = System.currentTimeMillis()
        var targetId = existingId ?: ""
        updateAndPersist { current ->
            val updatedList = if (existingId != null) {
                current.novels.map { novel ->
                    if (novel.id == existingId) {
                        novel.copy(
                            title = title.trim(),
                            subtitle = subtitle.trim(),
                            author = author.trim(),
                            genre = genre,
                            synopsis = synopsis.trim(),
                            status = status,
                            targetWordCount = targetWordCount.coerceAtLeast(1000),
                            coverImagePath = coverImagePath,
                            coverPresetId = coverPresetId,
                            coverIs3D = coverIs3D,
                            updatedAt = now
                        )
                    } else novel
                }
            } else {
                val created = Novel(
                    title = title.trim(),
                    subtitle = subtitle.trim(),
                    author = author.trim(),
                    genre = genre,
                    synopsis = synopsis.trim(),
                    status = status,
                    targetWordCount = targetWordCount.coerceAtLeast(1000),
                    coverImagePath = coverImagePath,
                    coverPresetId = coverPresetId,
                    coverIs3D = coverIs3D,
                    chapters = listOf(
                        Chapter(
                            title = "الفصل الأول",
                            orderIndex = 0,
                            updatedAt = now
                        )
                    ),
                    createdAt = now,
                    updatedAt = now
                )
                targetId = created.id
                listOf(created) + current.novels
            }
            current.copy(novels = updatedList)
        }
        return targetId
    }

    fun deleteNovel(novelId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.filterNot { it.id == novelId })
        }
    }

    fun setWorldMapImage(novelId: String, imagePath: String?) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(worldMapImagePath = imagePath, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun saveWorldMapPin(
        novelId: String,
        existingId: String? = null,
        title: String,
        note: String,
        category: String,
        xFraction: Float,
        yFraction: Float
    ) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val updatedPins = if (existingId != null) {
                        novel.worldMapPins.map { p ->
                            if (p.id == existingId) p.copy(
                                title = title.trim(),
                                note = note.trim(),
                                category = category,
                                xFraction = xFraction.coerceIn(0.03f, 0.97f),
                                yFraction = yFraction.coerceIn(0.03f, 0.97f)
                            ) else p
                        }
                    } else {
                        novel.worldMapPins + WorldMapPin(
                            title = title.trim(),
                            note = note.trim(),
                            category = category,
                            xFraction = xFraction.coerceIn(0.03f, 0.97f),
                            yFraction = yFraction.coerceIn(0.03f, 0.97f)
                        )
                    }
                    novel.copy(worldMapPins = updatedPins, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun deleteWorldMapPin(novelId: String, pinId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        worldMapPins = novel.worldMapPins.filterNot { it.id == pinId },
                        updatedAt = System.currentTimeMillis()
                    )
                } else novel
            })
        }
    }

    fun addChapter(novelId: String, title: String, summary: String = ""): String {
        val now = System.currentTimeMillis()
        var newChapterId = ""
        updateAndPersist { current ->
            val updated = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val nextOrder = (novel.chapters.maxOfOrNull { it.orderIndex } ?: -1) + 1
                    val chapter = Chapter(
                        title = title.trim().ifEmpty { "الفصل ${nextOrder + 1}" },
                        summary = summary.trim(),
                        orderIndex = nextOrder,
                        updatedAt = now
                    )
                    newChapterId = chapter.id
                    novel.copy(chapters = novel.chapters + chapter, updatedAt = now)
                } else novel
            }
            current.copy(novels = updated)
        }
        return newChapterId
    }

    fun updateChapter(
        novelId: String,
        chapterId: String,
        title: String,
        summary: String,
        content: String,
        status: String
    ) {
        val now = System.currentTimeMillis()
        val today = todayDateKey()
        updateAndPersist { current ->
            var deltaWords = 0
            val updatedNovels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        chapters = novel.chapters.map { ch ->
                            if (ch.id == chapterId) {
                                val oldCount = countWords(ch.content)
                                val newCount = countWords(content)
                                if (newCount > oldCount) {
                                    deltaWords = newCount - oldCount
                                }
                                ch.copy(
                                    title = title.trim().ifEmpty { ch.title },
                                    summary = summary.trim(),
                                    content = content,
                                    status = status,
                                    updatedAt = now
                                )
                            } else ch
                        },
                        updatedAt = now
                    )
                } else novel
            }
            val updatedLog = if (deltaWords > 0) {
                current.dailyWordLog.toMutableMap().apply {
                    put(today, (get(today) ?: 0) + deltaWords)
                }
            } else {
                current.dailyWordLog
            }
            current.copy(novels = updatedNovels, dailyWordLog = updatedLog)
        }
    }

    fun moveChapter(novelId: String, chapterId: String, moveUp: Boolean) {
        updateAndPersist { current ->
            val updated = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val sorted = novel.chapters.sortedBy { it.orderIndex }.toMutableList()
                    val idx = sorted.indexOfFirst { it.id == chapterId }
                    val targetIdx = if (moveUp) idx - 1 else idx + 1
                    if (idx >= 0 && targetIdx in sorted.indices) {
                        val item = sorted.removeAt(idx)
                        sorted.add(targetIdx, item)
                        val reindexed = sorted.mapIndexed { i, ch -> ch.copy(orderIndex = i) }
                        novel.copy(chapters = reindexed, updatedAt = System.currentTimeMillis())
                    } else novel
                } else novel
            }
            current.copy(novels = updated)
        }
    }

    fun deleteChapter(novelId: String, chapterId: String) {
        updateAndPersist { current ->
            val updated = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val remaining = novel.chapters
                        .filterNot { it.id == chapterId }
                        .sortedBy { it.orderIndex }
                        .mapIndexed { i, ch -> ch.copy(orderIndex = i) }
                    novel.copy(chapters = remaining, updatedAt = System.currentTimeMillis())
                } else novel
            }
            current.copy(novels = updated)
        }
    }

    fun saveCharacter(
        novelId: String,
        existingId: String? = null,
        name: String,
        role: String,
        ageOrAppearance: String,
        motivation: String,
        relationships: String,
        notes: String,
        avatarPath: String?,
        magicSystem: String,
        powerAffinity: String,
        powerRank: String,
        powerLevel: Int,
        signatureAbilities: String,
        powerWeakness: String
    ) {
        updateAndPersist { current ->
            val updated = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val updatedChars = if (existingId != null) {
                        novel.characters.map { c ->
                            if (c.id == existingId) c.copy(
                                name = name.trim(),
                                role = role,
                                ageOrAppearance = ageOrAppearance.trim(),
                                motivation = motivation.trim(),
                                relationships = relationships.trim(),
                                notes = notes.trim(),
                                avatarPath = avatarPath,
                                magicSystem = magicSystem.trim(),
                                powerAffinity = powerAffinity.trim(),
                                powerRank = powerRank.trim(),
                                powerLevel = powerLevel.coerceIn(0, 100),
                                signatureAbilities = signatureAbilities.trim(),
                                powerWeakness = powerWeakness.trim()
                            ) else c
                        }
                    } else {
                        novel.characters + CharacterCard(
                            name = name.trim(),
                            role = role,
                            ageOrAppearance = ageOrAppearance.trim(),
                            motivation = motivation.trim(),
                            relationships = relationships.trim(),
                            notes = notes.trim(),
                            avatarPath = avatarPath,
                            magicSystem = magicSystem.trim(),
                            powerAffinity = powerAffinity.trim(),
                            powerRank = powerRank.trim(),
                            powerLevel = powerLevel.coerceIn(0, 100),
                            signatureAbilities = signatureAbilities.trim(),
                            powerWeakness = powerWeakness.trim()
                        )
                    }
                    novel.copy(characters = updatedChars, updatedAt = System.currentTimeMillis())
                } else novel
            }
            current.copy(novels = updated)
        }
    }

    fun deleteCharacter(novelId: String, characterId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        characters = novel.characters.filterNot { it.id == characterId },
                        characterChemistries = novel.characterChemistries.filterNot {
                            it.characterAId == characterId || it.characterBId == characterId
                        },
                        updatedAt = System.currentTimeMillis()
                    )
                } else novel
            })
        }
    }

    fun saveCharacterChemistry(
        novelId: String,
        existingId: String? = null,
        characterAId: String,
        characterBId: String,
        bondType: String,
        harmonyScore: Int,
        dynamicNote: String
    ) {
        if (characterAId == characterBId) return
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val existingMatch = existingId?.let { id ->
                        novel.characterChemistries.firstOrNull { it.id == id }
                    } ?: novel.characterChemistries.firstOrNull {
                        (it.characterAId == characterAId && it.characterBId == characterBId) ||
                            (it.characterAId == characterBId && it.characterBId == characterAId)
                    }

                    val updatedBonds = if (existingMatch != null) {
                        novel.characterChemistries.map { b ->
                            if (b.id == existingMatch.id) b.copy(
                                characterAId = characterAId,
                                characterBId = characterBId,
                                bondType = bondType,
                                harmonyScore = harmonyScore.coerceIn(10, 100),
                                dynamicNote = dynamicNote.trim()
                            ) else b
                        }
                    } else {
                        novel.characterChemistries + CharacterChemistry(
                            characterAId = characterAId,
                            characterBId = characterBId,
                            bondType = bondType,
                            harmonyScore = harmonyScore.coerceIn(10, 100),
                            dynamicNote = dynamicNote.trim()
                        )
                    }
                    novel.copy(characterChemistries = updatedBonds, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun deleteCharacterChemistry(novelId: String, chemistryId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        characterChemistries = novel.characterChemistries.filterNot { it.id == chemistryId },
                        updatedAt = System.currentTimeMillis()
                    )
                } else novel
            })
        }
    }

    fun saveWorldEntry(
        novelId: String,
        existingId: String? = null,
        title: String,
        category: String,
        description: String,
        imagePath: String?
    ) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val updatedEntries = if (existingId != null) {
                        novel.worldEntries.map { e ->
                            if (e.id == existingId) e.copy(
                                title = title.trim(),
                                category = category,
                                description = description.trim(),
                                imagePath = imagePath
                            ) else e
                        }
                    } else {
                        novel.worldEntries + WorldEntry(
                            title = title.trim(),
                            category = category,
                            description = description.trim(),
                            imagePath = imagePath
                        )
                    }
                    novel.copy(worldEntries = updatedEntries, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun deleteWorldEntry(novelId: String, entryId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        worldEntries = novel.worldEntries.filterNot { it.id == entryId },
                        updatedAt = System.currentTimeMillis()
                    )
                } else novel
            })
        }
    }

    fun savePlotNote(
        novelId: String,
        existingId: String? = null,
        title: String,
        arcStage: String,
        timelineLabel: String,
        details: String,
        imagePath: String?,
        tensionLevel: Int,
        isResolved: Boolean
    ) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val nextOrder = (novel.plotNotes.maxOfOrNull { it.orderIndex } ?: -1) + 1
                    val updatedNotes = if (existingId != null) {
                        novel.plotNotes.map { n ->
                            if (n.id == existingId) n.copy(
                                title = title.trim(),
                                arcStage = arcStage,
                                timelineLabel = timelineLabel.trim(),
                                details = details.trim(),
                                imagePath = imagePath,
                                tensionLevel = tensionLevel.coerceIn(1, 5),
                                isResolved = isResolved
                            ) else n
                        }
                    } else {
                        novel.plotNotes + PlotNote(
                            title = title.trim(),
                            arcStage = arcStage,
                            timelineLabel = timelineLabel.trim(),
                            details = details.trim(),
                            imagePath = imagePath,
                            tensionLevel = tensionLevel.coerceIn(1, 5),
                            orderIndex = nextOrder,
                            isResolved = isResolved
                        )
                    }
                    novel.copy(plotNotes = updatedNotes, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun movePlotNote(novelId: String, noteId: String, moveUp: Boolean) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val sorted = novel.plotNotes.sortedBy { it.orderIndex }.toMutableList()
                    val idx = sorted.indexOfFirst { it.id == noteId }
                    val targetIdx = if (moveUp) idx - 1 else idx + 1
                    if (idx >= 0 && targetIdx in sorted.indices) {
                        val item = sorted.removeAt(idx)
                        sorted.add(targetIdx, item)
                        val reindexed = sorted.mapIndexed { i, p -> p.copy(orderIndex = i) }
                        novel.copy(plotNotes = reindexed, updatedAt = System.currentTimeMillis())
                    } else novel
                } else novel
            })
        }
    }

    fun togglePlotResolved(novelId: String, noteId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    novel.copy(
                        plotNotes = novel.plotNotes.map { n ->
                            if (n.id == noteId) n.copy(isResolved = !n.isResolved) else n
                        },
                        updatedAt = System.currentTimeMillis()
                    )
                } else novel
            })
        }
    }

    fun deletePlotNote(novelId: String, noteId: String) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val remaining = novel.plotNotes
                        .filterNot { it.id == noteId }
                        .sortedBy { it.orderIndex }
                        .mapIndexed { i, p -> p.copy(orderIndex = i) }
                    novel.copy(plotNotes = remaining, updatedAt = System.currentTimeMillis())
                } else novel
            })
        }
    }

    fun exportNovelAsPdf(novel: Novel, onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val file = repository.exportNovelToPdfFile(novel)
            shareFile(file, "application/pdf", novel.title, "تصدير الكتاب بصيغة PDF", onReady)
        }
    }

    fun exportNovelAsText(novel: Novel, onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val file = repository.exportNovelToTextFile(novel)
            shareFile(file, "text/plain", novel.title, "تصدير المخطوطة النصية", onReady)
        }
    }

    fun exportStudioBackup(onReady: (Intent) -> Unit) {
        uploadBackupToGoogleDrive(onReady)
    }

    fun saveBackupToUri(targetUri: Uri, onComplete: (Result<BackupSummary>) -> Unit) {
        viewModelScope.launch {
            val result = repository.writeFullBackupZipToUri(_db.value, targetUri)
            if (result.isSuccess) {
                updateSettings { it.copy(lastBackupAt = System.currentTimeMillis()) }
            }
            onComplete(result)
        }
    }

    fun uploadBackupToGoogleDrive(onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            val (file, _) = repository.exportFullBackupZipFile(_db.value)
            updateSettings { it.copy(lastBackupAt = System.currentTimeMillis()) }
            val app = getApplication<Application>()
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)

            // Try targeting Google Drive directly if installed; fall back cleanly to system share chooser
            val driveIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                setPackage("com.google.android.apps.docs")
                putExtra(Intent.EXTRA_SUBJECT, "Mirax Studio Backup")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val hasDrive = app.packageManager.resolveActivity(driveIntent, 0) != null
            if (hasDrive) {
                onReady(driveIntent)
            } else {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية كاملة — ميراكس استوديو")
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                onReady(Intent.createChooser(fallback, "حفظ النسخة الاحتياطية في Google Drive"))
            }
        }
    }

    fun restoreBackupFromUri(sourceUri: Uri, onComplete: (Result<BackupSummary>) -> Unit) {
        viewModelScope.launch {
            val result = repository.restoreBackupFromUri(sourceUri)
            result.onSuccess { (restoredDb, summary) ->
                _db.value = restoredDb
                onComplete(Result.success(summary))
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    // ── Online Publishing, Profiles, XP & Hidden Moderation ─────────────────

    fun refreshMyOnlineProfile() {
        val s = _db.value.settings
        if (s.onlineUserId.isBlank()) {
            _onlineProfile.value = null
            return
        }
        viewModelScope.launch {
            onlineClient.fetchProfile(s.onlineUserId, s.onlineAccessToken).onSuccess { prof ->
                _onlineProfile.value = prof
            }
        }
    }

    fun loadPublicProfile(userId: String, onComplete: (Result<OnlineUserProfile>) -> Unit) {
        viewModelScope.launch {
            onComplete(onlineClient.fetchProfile(userId))
        }
    }

    fun updateMyOnlineProfile(
        bio: String? = null,
        avatarPath: String? = null,
        clearAvatar: Boolean = false,
        bannerPath: String? = null,
        clearBanner: Boolean = false,
        onComplete: (Result<OnlineUserProfile>) -> Unit
    ) {
        val token = _db.value.settings.onlineAccessToken
        viewModelScope.launch {
            val res = onlineClient.updateProfile(
                accessToken = token,
                bio = bio,
                avatarPath = avatarPath,
                clearAvatar = clearAvatar,
                bannerPath = bannerPath,
                clearBanner = clearBanner
            )
            res.onSuccess { _onlineProfile.value = it }
            onComplete(res)
        }
    }

    fun signUpOnline(email: String, password: String, penName: String, onComplete: (Result<OnlineAuthResult>) -> Unit) {
        viewModelScope.launch {
            val res = onlineClient.signUp(email, password, penName)
            res.onSuccess { auth ->
                updateSettings {
                    it.copy(
                        onlineAccessToken = auth.accessToken,
                        onlineUserId = auth.userId,
                        onlineUserEmail = auth.email,
                        onlinePenName = auth.penName,
                        onlineRole = "user"
                    )
                }
                refreshMyOnlineProfile()
            }
            onComplete(res)
        }
    }

    fun signInOnline(email: String, password: String, onComplete: (Result<OnlineAuthResult>) -> Unit) {
        viewModelScope.launch {
            val res = onlineClient.signIn(email, password)
            res.onSuccess { auth ->
                updateSettings {
                    it.copy(
                        onlineAccessToken = auth.accessToken,
                        onlineUserId = auth.userId,
                        onlineUserEmail = auth.email,
                        onlinePenName = auth.penName,
                        onlineRole = "user"
                    )
                }
                refreshMyOnlineProfile()
            }
            onComplete(res)
        }
    }

    fun signOutOnline() {
        _onlineProfile.value = null
        updateSettings {
            it.copy(
                onlineAccessToken = "",
                onlineUserId = "",
                onlineUserEmail = "",
                onlinePenName = "",
                onlineRole = "user"
            )
        }
    }

    fun refreshOnlineNovels() {
        viewModelScope.launch {
            _onlineLoading.value = true
            _onlineError.value = null
            val res = onlineClient.fetchPublishedNovels()
            _onlineLoading.value = false
            res.onSuccess { list ->
                _onlineNovels.value = list
            }.onFailure { err ->
                _onlineError.value = err.message ?: "تعذّر الاتصال بالمكتبة الأونلاين."
            }
        }
        refreshMyOnlineProfile()
    }

    fun publishNovelOnline(
        novel: Novel,
        selectedChapterIds: Set<String>,
        includeCover: Boolean,
        onComplete: (Result<Unit>) -> Unit
    ) {
        val s = _db.value.settings
        viewModelScope.launch {
            val res = onlineClient.publishNovel(
                accessToken = s.onlineAccessToken,
                penName = s.onlinePenName,
                novel = novel,
                selectedChapterIds = selectedChapterIds,
                includeCover = includeCover
            )
            res.onSuccess { onlineId ->
                updateAndPersist { current ->
                    current.copy(novels = current.novels.map { n ->
                        if (n.id == novel.id) n.copy(publishedOnlineId = onlineId) else n
                    })
                }
                refreshOnlineNovels()
                onComplete(Result.success(Unit))
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    fun unpublishNovelOnline(novel: Novel, onComplete: (Result<Unit>) -> Unit) {
        val onlineId = novel.publishedOnlineId ?: return
        val s = _db.value.settings
        viewModelScope.launch {
            val res = onlineClient.unpublishNovel(s.onlineAccessToken, onlineId)
            res.onSuccess {
                updateAndPersist { current ->
                    current.copy(novels = current.novels.map { n ->
                        if (n.id == novel.id) n.copy(publishedOnlineId = null) else n
                    })
                }
                refreshOnlineNovels()
            }
            onComplete(res)
        }
    }

    fun loadOnlineNovelDetails(
        novelId: String,
        onResult: (Result<OnlineNovelDetails>) -> Unit
    ) {
        val token = _db.value.settings.onlineAccessToken.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            val res = onlineClient.fetchNovelDetails(novelId, token)
            if (res.isSuccess && token != null) {
                refreshMyOnlineProfile()
            }
            onResult(res)
        }
    }

    fun postOnlineComment(novelId: String, body: String, onComplete: (Result<Unit>) -> Unit) {
        val s = _db.value.settings
        viewModelScope.launch {
            val res = onlineClient.postComment(
                accessToken = s.onlineAccessToken,
                novelId = novelId,
                authorName = s.onlinePenName.ifBlank { s.onlineUserEmail.substringBefore("@") },
                commentBody = body
            )
            if (res.isSuccess) refreshMyOnlineProfile()
            onComplete(res)
        }
    }

    fun likeOnlineNovel(novelId: String, onComplete: (Result<Unit>) -> Unit) {
        val token = _db.value.settings.onlineAccessToken.takeIf { it.isNotBlank() }
        viewModelScope.launch {
            val res = onlineClient.likeNovel(novelId, token)
            res.onSuccess { newCount ->
                _onlineNovels.value = _onlineNovels.value.map {
                    if (it.id == novelId) it.copy(likesCount = newCount) else it
                }
                if (token != null) refreshMyOnlineProfile()
                onComplete(Result.success(Unit))
            }.onFailure { err ->
                onComplete(Result.failure(err))
            }
        }
    }

    fun reportOnlineNovel(novelId: String, reason: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onComplete(onlineClient.reportPlagiarism(novelId, reason))
        }
    }

    fun adminLogin(
        passcode: String,
        email: String = "",
        penName: String = "",
        onComplete: (Result<OnlineAuthResult>) -> Unit
    ) {
        viewModelScope.launch {
            val res = onlineClient.adminLogin(passcode, email, penName)
            res.onSuccess { auth ->
                updateSettings {
                    it.copy(
                        onlineAccessToken = auth.accessToken,
                        onlineUserId = auth.userId,
                        onlineUserEmail = auth.email,
                        onlinePenName = auth.penName,
                        onlineRole = "admin"
                    )
                }
                refreshMyOnlineProfile()
                refreshOnlineNovels()
            }
            onComplete(res)
        }
    }

    fun loadAdminDashboard(adminToken: String, onComplete: (Result<AdminDashboardData>) -> Unit) {
        viewModelScope.launch {
            onComplete(onlineClient.fetchAdminDashboard(adminToken))
        }
    }

    fun adminDeleteNovel(adminToken: String, novelId: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = onlineClient.adminDeleteNovel(adminToken, novelId)
            if (res.isSuccess) refreshOnlineNovels()
            onComplete(res)
        }
    }

    fun adminDismissAlert(adminToken: String, alertId: String, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onComplete(onlineClient.adminDismissAlert(adminToken, alertId))
        }
    }

    private fun shareFile(
        file: java.io.File,
        mimeType: String,
        subject: String,
        chooserTitle: String,
        onReady: (Intent) -> Unit
    ) {
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        onReady(Intent.createChooser(shareIntent, chooserTitle))
    }
}
