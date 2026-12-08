package com.medad.writersstudio.data

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupSummary(
    val novelsCount: Int,
    val chaptersCount: Int,
    val imagesCount: Int
)

class StudioRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val dbFile: File
        get() = File(context.filesDir, "mirax_studio_db.json")

    private val imagesDir: File
        get() = File(context.filesDir, "media").apply { if (!exists()) mkdirs() }

    private val exportsDir: File
        get() = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

    suspend fun loadDatabase(): StudioDatabase = withContext(Dispatchers.IO) {
        if (!dbFile.exists()) {
            return@withContext StudioDatabase()
        }
        runCatching {
            val raw = dbFile.readText(Charsets.UTF_8)
            json.decodeFromString<StudioDatabase>(raw)
        }.getOrElse {
            StudioDatabase()
        }
    }

    suspend fun saveDatabase(db: StudioDatabase) = withContext(Dispatchers.IO) {
        val tempFile = File(context.filesDir, "mirax_studio_db.json.tmp")
        val payload = json.encodeToString(db)
        tempFile.writeText(payload, Charsets.UTF_8)
        if (!tempFile.renameTo(dbFile)) {
            dbFile.writeText(payload, Charsets.UTF_8)
            tempFile.delete()
        }
    }

    suspend fun importImage(uri: Uri, prefix: String = "cover"): String? = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@runCatching null
            val targetFile = File(imagesDir, "${prefix}_${UUID.randomUUID()}.jpg")
            inputStream.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            targetFile.absolutePath
        }.getOrNull()
    }

    suspend fun exportNovelToTextFile(novel: Novel): File = withContext(Dispatchers.IO) {
        val safeTitle = sanitizeFileName(novel.title)
        val file = File(exportsDir, "${safeTitle}.txt")
        val sb = StringBuilder()
        sb.appendLine("════════════════════════════════════════")
        sb.appendLine(novel.title)
        if (novel.subtitle.isNotBlank()) sb.appendLine(novel.subtitle)
        if (novel.author.isNotBlank()) sb.appendLine("تأليف: ${novel.author}")
        sb.appendLine("التصنيف: ${novel.genre} | الحالة: ${novel.status}")
        sb.appendLine("إجمالي الكلمات: ${novel.totalWordCount}")
        sb.appendLine("════════════════════════════════════════")
        sb.appendLine()
        if (novel.synopsis.isNotBlank()) {
            sb.appendLine("نبذة عن الرواية:")
            sb.appendLine(novel.synopsis)
            sb.appendLine()
            sb.appendLine("────────────────────────────────────────")
            sb.appendLine()
        }
        novel.chapters.sortedBy { it.orderIndex }.forEachIndexed { idx, chapter ->
            sb.appendLine("الفصل ${idx + 1}: ${chapter.title}")
            sb.appendLine()
            sb.appendLine(chapter.content.ifBlank { "(فصل فارغ)" })
            sb.appendLine()
            sb.appendLine("────────────────────────────────────────")
            sb.appendLine()
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        file
    }

    /**
     * Generates a formatted A4 Arabic RTL PDF book with a cover page,
     * styled chapter headers, automatic pagination, and page numbers.
     */
    suspend fun exportNovelToPdfFile(novel: Novel): File = withContext(Dispatchers.IO) {
        val safeTitle = sanitizeFileName(novel.title)
        val outFile = File(exportsDir, "${safeTitle}.pdf")
        val pdf = PdfDocument()

        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val marginX = 56
        val marginTop = 64
        val marginBottom = 60
        val contentWidth = pageWidth - (marginX * 2)

        var pageNumber = 1

        // 1. Cover Page
        run {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber++).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            // Deep dark editorial cover background
            val bgPaint = Paint().apply { color = AndroidColor.parseColor("#0D1018") }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            // Double gold editorial frame
            val borderPaint = Paint().apply {
                color = AndroidColor.parseColor("#E5B869")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRect(36f, 36f, (pageWidth - 36).toFloat(), (pageHeight - 36).toFloat(), borderPaint)
            borderPaint.strokeWidth = 0.8f
            canvas.drawRect(44f, 44f, (pageWidth - 44).toFloat(), (pageHeight - 44).toFloat(), borderPaint)

            val genrePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#E5B869")
                textSize = 14f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            drawRtlLayout(canvas, novel.genre, genrePaint, contentWidth, marginX.toFloat(), 150f, Layout.Alignment.ALIGN_CENTER)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#F5F1EA")
                textSize = 34f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val titleHeight = drawRtlLayout(canvas, novel.title, titlePaint, contentWidth, marginX.toFloat(), 250f, Layout.Alignment.ALIGN_CENTER)

            if (novel.subtitle.isNotBlank()) {
                val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#E5B869")
                    textSize = 16f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                }
                drawRtlLayout(canvas, novel.subtitle, subPaint, contentWidth, marginX.toFloat(), 265f + titleHeight, Layout.Alignment.ALIGN_CENTER)
            }

            // Gold divider line
            val linePaint = Paint().apply {
                color = AndroidColor.parseColor("#E5B869")
                strokeWidth = 1.5f
            }
            canvas.drawLine(pageWidth / 2f - 70f, 430f, pageWidth / 2f + 70f, 430f, linePaint)

            if (novel.synopsis.isNotBlank()) {
                val synPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#B6BFD2")
                    textSize = 13f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                }
                drawRtlLayout(canvas, novel.synopsis, synPaint, contentWidth - 40, (marginX + 20).toFloat(), 465f, Layout.Alignment.ALIGN_CENTER)
            }

            val authorPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#F5F1EA")
                textSize = 16f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val authorLine = novel.author.ifBlank { "ميراكس استوديو" }
            drawRtlLayout(canvas, authorLine, authorPaint, contentWidth, marginX.toFloat(), 720f, Layout.Alignment.ALIGN_CENTER)

            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#7D879C")
                textSize = 10f
            }
            drawRtlLayout(canvas, "تم التصدير بواسطة ميراكس استوديو", footerPaint, contentWidth, marginX.toFloat(), 765f, Layout.Alignment.ALIGN_CENTER)

            pdf.finishPage(page)
        }

        // 2. Chapter Pages (Clean Print-Ready Paper Style)
        val chapterTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#18181B")
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#27272A")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val pageNumPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#71717A")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        val headerRulePaint = Paint().apply {
            color = AndroidColor.parseColor("#D4B475")
            strokeWidth = 1f
        }

        val sortedChapters = novel.chapters.sortedBy { it.orderIndex }
        sortedChapters.forEachIndexed { idx, chapter ->
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var cursorY = marginTop.toFloat()

            // Chapter heading
            val heading = "الفصل ${idx + 1}: ${chapter.title}"
            val headingH = drawRtlLayout(canvas, heading, chapterTitlePaint, contentWidth, marginX.toFloat(), cursorY, Layout.Alignment.ALIGN_CENTER)
            cursorY += headingH + 10f
            canvas.drawLine(marginX + 120f, cursorY, pageWidth - marginX - 120f, cursorY, headerRulePaint)
            cursorY += 24f

            val paragraphs = chapter.content.ifBlank { " " }.split("\n")
            for (paragraph in paragraphs) {
                val text = paragraph.ifBlank { " " }
                val layout = StaticLayout.Builder
                    .obtain(text, 0, text.length, bodyPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setTextDirection(TextDirectionHeuristics.RTL)
                    .setLineSpacing(6f, 1.3f)
                    .build()

                if (cursorY + layout.height > pageHeight - marginBottom) {
                    canvas.drawText("$pageNumber", pageWidth / 2f, (pageHeight - 28).toFloat(), pageNumPaint)
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    cursorY = marginTop.toFloat()
                }

                canvas.save()
                canvas.translate(marginX.toFloat(), cursorY)
                layout.draw(canvas)
                canvas.restore()
                cursorY += layout.height + 10f
            }

            canvas.drawText("$pageNumber", pageWidth / 2f, (pageHeight - 28).toFloat(), pageNumPaint)
            pdf.finishPage(page)
            pageNumber++
        }

        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        outFile
    }

    suspend fun exportBackupJsonFile(db: StudioDatabase): File = withContext(Dispatchers.IO) {
        val file = File(exportsDir, "mirax_studio_backup_${todayDateKey()}.json")
        file.writeText(json.encodeToString(db), Charsets.UTF_8)
        file
    }

    /**
     * Writes a self-contained portable ZIP archive (JSON + all cover/avatar/map/world/plot images)
     * directly to a SAF Uri (e.g. Google Drive or external storage).
     */
    suspend fun writeFullBackupZipToUri(db: StudioDatabase, targetUri: Uri): Result<BackupSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val out = context.contentResolver.openOutputStream(targetUri)
                    ?: error("تعذّر فتح مسار الحفظ المختار.")
                out.use { stream ->
                    writeFullBackupZipToStream(db, stream)
                }
            }
        }

    /**
     * Builds a complete portable ZIP backup file in cache for direct upload/share to Google Drive.
     */
    suspend fun exportFullBackupZipFile(db: StudioDatabase): Pair<File, BackupSummary> =
        withContext(Dispatchers.IO) {
            val file = File(exportsDir, "MiraxStudio_Backup_${todayDateKey()}.zip")
            val summary = FileOutputStream(file).use { stream ->
                writeFullBackupZipToStream(db, stream)
            }
            file to summary
        }

    private fun writeFullBackupZipToStream(db: StudioDatabase, outputStream: OutputStream): BackupSummary {
        val mediaFiles = linkedMapOf<String, File>()

        fun registerMedia(path: String?): String? {
            if (path.isNullOrBlank()) return null
            val f = File(path)
            if (!f.exists() || !f.isFile) return null
            val safeName = f.name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val entryKey = "media/$safeName"
            mediaFiles[entryKey] = f
            return entryKey
        }

        // Produce a portable database copy where all image paths are relative "media/<filename>"
        val portableDb = db.copy(
            novels = db.novels.map { novel ->
                novel.copy(
                    coverImagePath = registerMedia(novel.coverImagePath),
                    worldMapImagePath = registerMedia(novel.worldMapImagePath),
                    characters = novel.characters.map { ch ->
                        ch.copy(avatarPath = registerMedia(ch.avatarPath))
                    },
                    worldEntries = novel.worldEntries.map { w ->
                        w.copy(imagePath = registerMedia(w.imagePath))
                    },
                    plotNotes = novel.plotNotes.map { p ->
                        p.copy(imagePath = registerMedia(p.imagePath))
                    }
                )
            }
        )

        ZipOutputStream(outputStream.buffered()).use { zos ->
            // 1. Write portable JSON database
            zos.putNextEntry(ZipEntry("mirax_studio_db.json"))
            zos.write(json.encodeToString(portableDb).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 2. Write every referenced image asset
            mediaFiles.forEach { (entryPath, file) ->
                runCatching {
                    zos.putNextEntry(ZipEntry(entryPath))
                    file.inputStream().use { input -> input.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }

        return BackupSummary(
            novelsCount = db.novels.size,
            chaptersCount = db.novels.sumOf { it.chapters.size },
            imagesCount = mediaFiles.size
        )
    }

    /**
     * Restores a complete Mirax Studio backup from Google Drive or device storage.
     * Supports both full portable ZIP archives (JSON + all images) and legacy raw JSON files.
     */
    suspend fun restoreBackupFromUri(sourceUri: Uri): Result<Pair<StudioDatabase, BackupSummary>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                    ?: error("تعذّر قراءة ملف النسخة الاحتياطية.")
                if (rawBytes.isEmpty()) error("الملف المختار فارغ.")

                val isZip = rawBytes.size >= 4 &&
                    rawBytes[0] == 0x50.toByte() &&
                    rawBytes[1] == 0x4B.toByte() &&
                    rawBytes[2] == 0x03.toByte() &&
                    rawBytes[3] == 0x04.toByte()

                val restoredDb: StudioDatabase
                var restoredImagesCount = 0

                if (isZip) {
                    var jsonPayload: String? = null
                    val extractedPaths = mutableMapOf<String, String>()

                    ZipInputStream(ByteArrayInputStream(rawBytes)).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            val name = entry.name
                            if (!entry.isDirectory) {
                                if (name == "mirax_studio_db.json" || name.endsWith(".json")) {
                                    jsonPayload = zis.readBytes().toString(Charsets.UTF_8)
                                } else if (name.startsWith("media/")) {
                                    val baseName = File(name).name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                                    if (baseName.isNotBlank()) {
                                        val dest = File(imagesDir, baseName)
                                        dest.outputStream().use { out -> zis.copyTo(out) }
                                        extractedPaths["media/$baseName"] = dest.absolutePath
                                        extractedPaths[name] = dest.absolutePath
                                        restoredImagesCount++
                                    }
                                }
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }

                    val payload = jsonPayload ?: error("لم يتم العثور على قاعدة بيانات صالحة داخل النسخة الاحتياطية.")
                    val decoded = json.decodeFromString<StudioDatabase>(payload)

                    fun remapPath(path: String?): String? {
                        if (path.isNullOrBlank()) return null
                        extractedPaths[path]?.let { return it }
                        val byName = File(path).name
                        extractedPaths["media/$byName"]?.let { return it }
                        val existing = File(path)
                        return if (existing.exists()) path else null
                    }

                    restoredDb = decoded.copy(
                        novels = decoded.novels.map { novel ->
                            novel.copy(
                                coverImagePath = remapPath(novel.coverImagePath),
                                worldMapImagePath = remapPath(novel.worldMapImagePath),
                                characters = novel.characters.map { ch ->
                                    ch.copy(avatarPath = remapPath(ch.avatarPath))
                                },
                                worldEntries = novel.worldEntries.map { w ->
                                    w.copy(imagePath = remapPath(w.imagePath))
                                },
                                plotNotes = novel.plotNotes.map { p ->
                                    p.copy(imagePath = remapPath(p.imagePath))
                                }
                            )
                        }
                    )
                } else {
                    val text = rawBytes.toString(Charsets.UTF_8)
                    restoredDb = json.decodeFromString<StudioDatabase>(text)
                }

                saveDatabase(restoredDb)
                val summary = BackupSummary(
                    novelsCount = restoredDb.novels.size,
                    chaptersCount = restoredDb.novels.sumOf { it.chapters.size },
                    imagesCount = restoredImagesCount
                )
                restoredDb to summary
            }
        }

    private fun drawRtlLayout(
        canvas: android.graphics.Canvas,
        text: String,
        paint: TextPaint,
        width: Int,
        x: Float,
        y: Float,
        alignment: Layout.Alignment
    ): Float {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width)
            .setAlignment(alignment)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(4f, 1.25f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[^\\p{L}\\p{N}_\\- ]"), "").trim().ifEmpty { "mirax_novel" }
}
