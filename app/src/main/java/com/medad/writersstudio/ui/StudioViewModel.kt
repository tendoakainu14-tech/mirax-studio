package com.medad.writersstudio.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.medad.writersstudio.data.Chapter
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.data.StudioRepository
import com.medad.writersstudio.data.StudioSettings
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.countWords
import com.medad.writersstudio.data.todayDateKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudioRepository(application.applicationContext)

    private val _db = MutableStateFlow(StudioDatabase())
    val db: StateFlow<StudioDatabase> = _db.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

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

    suspend fun importCoverImage(uri: Uri): String? = repository.importImage(uri, "cover")
    suspend fun importAvatarImage(uri: Uri): String? = repository.importImage(uri, "avatar")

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
        coverPresetId: String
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
        avatarPath: String?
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
                                avatarPath = avatarPath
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
                            avatarPath = avatarPath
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
        description: String
    ) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val updatedEntries = if (existingId != null) {
                        novel.worldEntries.map { e ->
                            if (e.id == existingId) e.copy(
                                title = title.trim(),
                                category = category,
                                description = description.trim()
                            ) else e
                        }
                    } else {
                        novel.worldEntries + WorldEntry(
                            title = title.trim(),
                            category = category,
                            description = description.trim()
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
        details: String,
        isResolved: Boolean
    ) {
        updateAndPersist { current ->
            current.copy(novels = current.novels.map { novel ->
                if (novel.id == novelId) {
                    val updatedNotes = if (existingId != null) {
                        novel.plotNotes.map { n ->
                            if (n.id == existingId) n.copy(
                                title = title.trim(),
                                arcStage = arcStage,
                                details = details.trim(),
                                isResolved = isResolved
                            ) else n
                        }
                    } else {
                        novel.plotNotes + PlotNote(
                            title = title.trim(),
                            arcStage = arcStage,
                            details = details.trim(),
                            isResolved = isResolved
                        )
                    }
                    novel.copy(plotNotes = updatedNotes, updatedAt = System.currentTimeMillis())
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
                    novel.copy(
                        plotNotes = novel.plotNotes.filterNot { it.id == noteId },
                        updatedAt = System.currentTimeMillis()
                    )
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
        viewModelScope.launch {
            val file = repository.exportBackupJsonFile(_db.value)
            shareFile(file, "application/json", "نسخة احتياطية — ميراكس استوديو", "حفظ نسخة احتياطية", onReady)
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
