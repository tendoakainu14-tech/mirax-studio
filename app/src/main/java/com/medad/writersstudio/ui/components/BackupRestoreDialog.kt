package com.medad.writersstudio.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medad.writersstudio.data.BackupSummary
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.data.todayDateKey
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Google Drive & Cloud Backup / Restore Center (v3.4 — Arabic Literary Press).
 * Supports saving self-contained ZIP archives (JSON + all cover/avatar/map/world/plot images)
 * directly to Google Drive via SAF CreateDocument or direct Google Drive upload,
 * and one-tap restore from Google Drive after reinstall or device switch.
 */
@Composable
fun BackupRestoreDialog(
    db: StudioDatabase,
    onSaveToGoogleDriveUri: (Uri, (Result<BackupSummary>) -> Unit) -> Unit,
    onDirectUploadToGoogleDrive: () -> Unit,
    onRestoreFromUri: (Uri, (Result<BackupSummary>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    var isWorking by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    val totalChapters = remember(db) { db.novels.sumOf { it.chapters.size } }
    val totalImages = remember(db) {
        val paths = mutableSetOf<String>()
        db.novels.forEach { n ->
            n.coverImagePath?.takeIf { File(it).exists() }?.let(paths::add)
            n.worldMapImagePath?.takeIf { File(it).exists() }?.let(paths::add)
            n.characters.forEach { c -> c.avatarPath?.takeIf { File(it).exists() }?.let(paths::add) }
            n.worldEntries.forEach { w -> w.imagePath?.takeIf { File(it).exists() }?.let(paths::add) }
            n.plotNotes.forEach { p -> p.imagePath?.takeIf { File(it).exists() }?.let(paths::add) }
        }
        paths.size
    }

    val lastBackupLabel = remember(db.settings.lastBackupAt) {
        if (db.settings.lastBackupAt <= 0L) {
            "لم يتم إنشاء نسخة سحابية بعد"
        } else {
            val fmt = SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.getDefault())
            "آخر نسخة احتياطية: ${fmt.format(Date(db.settings.lastBackupAt))}"
        }
    }

    // SAF CreateDocument — lets user pick Google Drive folder directly and save full .zip archive
    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            isWorking = true
            statusMessage = null
            onSaveToGoogleDriveUri(uri) { result ->
                isWorking = false
                result.onSuccess { summary ->
                    statusIsError = false
                    statusMessage = "تم حفظ النسخة الكاملة بنجاح (${summary.novelsCount} روايات، ${summary.chaptersCount} فصول، ${summary.imagesCount} صور)."
                }.onFailure { err ->
                    statusIsError = true
                    statusMessage = err.message ?: "تعذّر حفظ النسخة الاحتياطية."
                }
            }
        }
    }

    // SAF OpenDocument — restores full .zip or legacy .json backup straight from Google Drive
    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isWorking = true
            statusMessage = null
            onRestoreFromUri(uri) { result ->
                isWorking = false
                result.onSuccess { summary ->
                    statusIsError = false
                    statusMessage = "تمت الاستعادة بنجاح: ${summary.novelsCount} روايات، ${summary.chaptersCount} فصول، ${summary.imagesCount} صور."
                }.onFailure { err ->
                    statusIsError = true
                    statusMessage = err.message ?: "ملف النسخة الاحتياطية غير صالح أو تالف."
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.ribbonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = colors.ribbon,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                        Column {
                            Text(
                                text = "النسخ الاحتياطي و Google Drive",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = lastBackupLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    IconButton(onClick = { if (!isWorking) onDismiss() }) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary)
                    }
                }

                HorizontalDivider(color = colors.hairline)

                // Current Studio Archive Summary
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "حزمة أمان شاملة (البيانات + كل الصور)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "تحفظ النسخة الاحتياطية جميع رواياتك وفصولك وشخصياتك والكيميا وأنظمة السحر وخرائط العالم والصور في ملف واحد على Google Drive، لتتمكن من استرجاع كل شيء حتى بعد حذف التطبيق أو تغيير الهاتف.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${db.novels.size} روايات",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.ribbon
                            )
                            Text(
                                text = "$totalChapters فصول",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "$totalImages صور وأغلفة",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.cobalt
                            )
                        }
                    }
                }

                if (isWorking) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.ribbon,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "جاري تجهيز ومعالجة حزمة النسخة الاحتياطية...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary
                        )
                    }
                }

                if (statusMessage != null) {
                    val accent = if (statusIsError) colors.danger else colors.sage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.14f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (statusIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Action 1: Direct Save to Google Drive via native Google Drive upload
                Button(
                    onClick = {
                        onDirectUploadToGoogleDrive()
                    },
                    enabled = !isWorking,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.ribbon,
                        contentColor = colors.onRibbon
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Md))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("رفع النسخة مباشرة إلى Google Drive", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }

                // Action 2: Choose exact folder in Google Drive / Phone via SAF CreateDocument
                OutlinedButton(
                    onClick = {
                        createBackupLauncher.launch("MiraxStudio_Backup_${todayDateKey()}.zip")
                    },
                    enabled = !isWorking,
                    border = BorderStroke(1.dp, colors.hairline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اختيار مجلد الحفظ (Drive أو الهاتف)", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                }

                HorizontalDivider(color = colors.hairline)

                // Action 3: One-tap Full Restore from Google Drive
                OutlinedButton(
                    onClick = {
                        restoreBackupLauncher.launch(
                            arrayOf(
                                "application/zip",
                                "application/json",
                                "application/octet-stream",
                                "*/*"
                            )
                        )
                    },
                    enabled = !isWorking,
                    border = BorderStroke(1.dp, colors.cobalt),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Outlined.CloudDownload, contentDescription = null, tint = colors.cobalt, modifier = Modifier.size(MiraxIconSize.Md))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("استعادة نسخة من Google Drive أو ملف", style = MaterialTheme.typography.labelLarge, color = colors.cobalt, fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "ملاحظة: يدعم التطبيق أيضاً النسخ الاحتياطي التلقائي لحساب Google في نظام أندرويد، وتُستعاد جميع الأغلفة وخرائط العالم مع النصوص.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
        }
    }
}
