package com.medad.writersstudio.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.AdminDashboardData
import com.medad.writersstudio.data.OnlineNovel
import com.medad.writersstudio.data.OnlineUserProfile
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch

private data class LiteraryRankTier(
    val title: String,
    val minXp: Int,
    val minLevel: Int,
    val description: String,
    val icon: ImageVector
)

private val MIRAX_RANK_TIERS = listOf(
    LiteraryRankTier("قارئ مبتدئ", 0, 1, "بداية رحلتك في مكتبة ميراكس وقراءة الفصول الأولى.", Icons.AutoMirrored.Outlined.MenuBook),
    LiteraryRankTier("باحث عن الحكايات", 100, 2, "قارئ نشط يستكشف العوالم ويشارك تفاعله مع الكتّاب.", Icons.Outlined.AutoStories),
    LiteraryRankTier("راوي متمرّس", 300, 4, "حضور بارز في التعليقات والقصص وبداية مسيرة التأليف.", Icons.Outlined.Edit),
    LiteraryRankTier("كاتب بارع", 600, 7, "مؤلف متمكّن له بصمته الواضحة في مكتبة ميراكس.", Icons.Outlined.StarOutline),
    LiteraryRankTier("أديب مبدع", 1000, 11, "رتبة النخبة للكتّاب والقرّاء أصحاب الأثر المستمر.", Icons.Outlined.MilitaryTech),
    LiteraryRankTier("سيد الحبر", 2000, 21, "إتقان رفيع في السرد والقراءة وبناء العوالم القصصية.", Icons.Outlined.WorkspacePremium),
    LiteraryRankTier("أسطورة ميراكس", 4000, 41, "أعلى وسام أدبي شرفي في مجتمع ميراكس استوديو.", Icons.Outlined.Shield)
)

/**
 * Redesigned Editorial Author & Reader Profile (Arabic Literary Press — v4.3).
 * - Generous 108dp tappable portrait with camera badge & auto-compressed JPEG upload.
 * - Full-width 4-column tabular ledger (XP / Views / Likes / Novels).
 * - Interactive Level & Rank Card opening the complete 7-Tier Levels & Ranks Roadmap.
 * - Integrated persistent Admin Controls when logged in as Moderator.
 */
@Composable
fun OnlineProfilePanel(
    profile: OnlineUserProfile?,
    fallbackPenName: String,
    isAdmin: Boolean,
    onOpenAdminPanel: () -> Unit,
    onOpenLevelsSystem: () -> Unit,
    onImportAvatar: suspend (android.net.Uri) -> String?,
    onUpdateProfile: (
        bio: String?,
        avatarPath: String?,
        clearAvatar: Boolean,
        bannerPath: String?,
        clearBanner: Boolean,
        onComplete: (Result<OnlineUserProfile>) -> Unit
    ) -> Unit,
    onSignOut: () -> Unit,
    onOpenNovel: (OnlineNovel) -> Unit
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var bioText by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }
    // Pair(localImagePath, isBanner) -> opens interactive zoom/crop studio before uploading
    var pendingCrop by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                msg = null
                val localPath = onImportAvatar(uri)
                if (localPath != null) {
                    pendingCrop = localPath to false
                } else {
                    isErr = true
                    msg = "تعذّر قراءة الصورة المختارة."
                }
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                msg = null
                val localPath = onImportAvatar(uri)
                if (localPath != null) {
                    pendingCrop = localPath to true
                } else {
                    isErr = true
                    msg = "تعذّر قراءة صورة الخلفية المختارة."
                }
            }
        }
    }

    pendingCrop?.let { (localPath, isBanner) ->
        ProfileImageCropDialog(
            sourceImagePath = localPath,
            isBanner = isBanner,
            onDismiss = { pendingCrop = null },
            onCroppedReady = { croppedPath ->
                pendingCrop = null
                busy = true
                msg = null
                onUpdateProfile(
                    null,
                    if (!isBanner) croppedPath else null,
                    false,
                    if (isBanner) croppedPath else null,
                    false
                ) { res ->
                    busy = false
                    res.onSuccess {
                        isErr = false
                        msg = if (isBanner) "تم تحديث خلفية الملف الشخصي بنجاح." else "تم تحديث صورتك الشخصية بالمقاس الجديد."
                    }.onFailure { err ->
                        isErr = true
                        msg = err.message ?: "تعذّر رفع الصورة."
                    }
                }
            }
        )
    }

    val points = profile?.points ?: 0
    val level = profile?.level ?: 1
    val rank = profile?.rank ?: "قارئ مبتدئ"
    val nextLevelPts = (profile?.nextLevelPoints ?: 100).coerceAtLeast(100)
    val xpInCurrentLevel = points % 100
    val levelProgress = (xpInCurrentLevel / 100f).coerceIn(0f, 1f)
    val remainingToNextLevel = (100 - xpInCurrentLevel).coerceAtLeast(1)
    val joinDate = formatIsoDate(profile?.createdAt)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Heroic Full-Width Author Folio Banner (Custom Cover Background + Overlapping 108dp Portrait)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Layered Banner + Overlapping Circular Avatar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                ) {
                    // Full-bleed Profile Cover Background (146dp tall)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(146.dp)
                            .clickable(enabled = !busy) { bannerPicker.launch("image/*") }
                            .background(
                                Brush.linearGradient(
                                    colors = if (colors.isDark) {
                                        listOf(Color(0xFF281A18), Color(0xFF1A1918), Color(0xFF2D211B))
                                    } else {
                                        listOf(Color(0xFFEBE2D7), Color(0xFFDFD2C3), Color(0xFFE8D8C8))
                                    }
                                )
                            )
                    ) {
                        if (!profile?.bannerUrl.isNullOrBlank()) {
                            key(profile?.bannerUrl) {
                                AsyncImage(
                                    model = profile?.bannerUrl,
                                    contentDescription = "خلفية الملف الشخصي",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // Subtle editorial scrim for crisp contrast on action chips
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.25f),
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.35f)
                                            )
                                        )
                                    )
                            )
                        }

                        // Top-End Banner Controls ("إضافة / تغيير الخلفية" + optional Remove)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!profile?.bannerUrl.isNullOrBlank()) {
                                Surface(
                                    onClick = {
                                        if (!busy) {
                                            busy = true
                                            msg = null
                                            onUpdateProfile(null, null, false, null, true) { res ->
                                                busy = false
                                                res.onSuccess {
                                                    isErr = false
                                                    msg = "تمت إزالة الخلفية."
                                                }.onFailure { err ->
                                                    isErr = true
                                                    msg = err.message ?: "تعذّر إزالة الخلفية."
                                                }
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.52f)
                                ) {
                                    Box(
                                        modifier = Modifier.size(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "إزالة الخلفية",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { if (!busy) bannerPicker.launch("image/*") },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Wallpaper,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (profile?.bannerUrl.isNullOrBlank()) "إضافة خلفية" else "تغيير الخلفية",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Large 108dp Tappable Portrait Overlapping the Banner
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(114.dp)
                            .clickable(enabled = !busy) { avatarPicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(colors.canvas)
                                .border(2.5.dp, colors.ribbon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!profile?.avatarUrl.isNullOrBlank()) {
                                key(profile?.avatarUrl) {
                                    AsyncImage(
                                        model = profile?.avatarUrl,
                                        contentDescription = "تغيير صورة الملف الشخصي وضبط مقاسها",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Icon(
                                    Icons.Outlined.PersonOutline,
                                    contentDescription = "إضافة صورة شخصية",
                                    tint = colors.ribbon,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            if (busy) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(colors.canvas.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = colors.ribbon, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                                }
                            }
                        }

                        // Crisp Camera Badge at Bottom-End
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.ribbon)
                                .border(2.dp, colors.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.PhotoCamera,
                                contentDescription = "تغيير الصورة وضبط مقاسها",
                                tint = colors.onRibbon,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Author Pen Name + Admin Badge + Join Date + Ledger
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = profile?.penName?.ifBlank { fallbackPenName } ?: fallbackPenName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isAdmin) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(colors.ribbon)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.Shield, null, tint = colors.onRibbon, modifier = Modifier.size(13.dp))
                                    Text("مشرف عام", style = MaterialTheme.typography.labelMedium, color = colors.onRibbon, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (joinDate.isNotBlank()) {
                                Text(
                                    text = "انضم في $joinDate",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }

                    // 4-Column Editorial Author Ledger (Hairline Dividers)
                    HorizontalDivider(color = colors.hairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LedgerMetricCell("النقاط", "$points", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("المشاهدات", "${profile?.totalViews ?: 0}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("الإعجابات", "${profile?.totalLikes ?: 0}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("الروايات", "${profile?.publishedCount ?: 0}", Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Persistent Admin Control Center Card (Visible ONLY when logged in as Admin)
        if (isAdmin) {
            Button(
                onClick = onOpenAdminPanel,
                colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Outlined.Shield, null, modifier = Modifier.size(MiraxIconSize.Md))
                Spacer(modifier = Modifier.width(8.dp))
                Text("فتح لوحة المشرفين وتراكر السرقات", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
        }

        // 3. Interactive Clickable Level & Rank Card (Opens Full Levels & Ranks System!)
        Surface(
            onClick = onOpenLevelsSystem,
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.ribbon.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.ribbonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.MilitaryTech, null, tint = colors.ribbon, modifier = Modifier.size(24.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "المستوى $level  ·  $rank",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "تبقّى $remainingToNextLevel نقطة للمستوى ${level + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    Icon(
                        Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "عرض نظام المستويات والرتب",
                        tint = colors.ribbon,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }

                LinearProgressIndicator(
                    progress = { levelProgress },
                    color = colors.ribbon,
                    trackColor = colors.hairline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$points / $nextLevelPts XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                    Text(
                        text = "اضغط لعرض الرتب وطرق كسب النقاط",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ribbon
                    )
                }
            }
        }

        if (msg != null) {
            val accent = if (isErr) colors.danger else colors.sage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(if (isErr) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle, null, tint = accent, modifier = Modifier.size(MiraxIconSize.Sm))
                Text(msg!!, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
            }
        }

        // 4. Bio Editor Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("النبذة التعريفية (البايو)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text("${bioText.length}/300", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                }
                OutlinedTextField(
                    value = bioText,
                    onValueChange = { if (it.length <= 300) bioText = it },
                    placeholder = { Text("اكتب نبذة مختصرة عنك وعن أسلوبك الأدبي...", color = colors.inkSecondary.copy(alpha = 0.65f)) },
                    minLines = 3,
                    maxLines = 5,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        busy = true
                        msg = null
                        onUpdateProfile(bioText, null, false, null, false) { res ->
                            busy = false
                            res.onSuccess {
                                isErr = false
                                msg = "تم حفظ البايو بنجاح."
                            }.onFailure { err ->
                                isErr = true
                                msg = err.message ?: "تعذّر حفظ البايو."
                            }
                        }
                    },
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    if (busy) {
                        CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Text("حفظ البايو", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 5. Published Novels Showcase (with real cover art!)
        val published = profile?.publishedNovels.orEmpty()
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("رواياتك المنشورة (${published.size})", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                if (published.isEmpty()) {
                    Text(
                        text = "لم تنشر أي رواية بعد. انشر روايتك الأولى من تبويب «منشوراتي» لتربح +100 نقطة وترتقي رتبتك!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                } else {
                    published.forEach { n ->
                        Surface(
                            onClick = { onOpenNovel(n) },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.canvas,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!n.coverUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = n.coverUrl,
                                        contentDescription = n.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(46.dp)
                                            .aspectRatio(0.68f)
                                            .clip(RoundedCornerShape(5.dp))
                                    )
                                } else {
                                    BookCoverArt(
                                        title = n.title,
                                        author = n.authorName,
                                        genre = n.genre,
                                        coverImagePath = null,
                                        coverPresetId = n.coverPresetId,
                                        compact = true,
                                        modifier = Modifier.width(46.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, fontFamily = FontFamily.Serif, color = colors.inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${n.genre} · ${n.chaptersCount} فصول", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Outlined.Visibility, null, tint = colors.inkSecondary, modifier = Modifier.size(14.dp))
                                            Text("${n.viewsCount}", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Outlined.FavoriteBorder, null, tint = colors.ribbon, modifier = Modifier.size(14.dp))
                                            Text("${n.likesCount}", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Sign Out
        OutlinedButton(
            onClick = onSignOut,
            border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تسجيل الخروج", color = colors.danger)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * Full-Screen Interactive Levels, Literary Ranks & XP Missions System.
 */
@Composable
fun LevelsAndRanksDialog(
    points: Int,
    level: Int,
    rank: String,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    val xpInLevel = points % 100
    val nextLevelPts = level * 100
    val progress = (xpInLevel / 100f).coerceIn(0f, 1f)
    val nextTier = MIRAX_RANK_TIERS.firstOrNull { it.minXp > points }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = colors.canvas) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkPrimary)
                        }
                        Text("نظام المستويات والرتب", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.ribbonSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("$points XP", style = MaterialTheme.typography.labelLarge, color = colors.ribbon, fontWeight = FontWeight.Bold)
                    }
                }
                HorizontalDivider(color = colors.hairline)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Current Level Gauge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.ribbon.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(colors.ribbonSoft)
                                    .border(2.dp, colors.ribbon, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$level",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ribbon
                                )
                            }
                            Text(rank, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif, color = colors.inkPrimary)
                            Text(
                                text = if (nextTier != null) {
                                    "تبقّى ${nextTier.minXp - points} نقطة للوصول إلى رتبة «${nextTier.title}»"
                                } else {
                                    "وصلت إلى أعلى رتبة أدبية في ميراكس استوديو!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                textAlign = TextAlign.Center
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = colors.ribbon,
                                trackColor = colors.hairline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("المستوى $level", style = MaterialTheme.typography.labelMedium, color = colors.inkPrimary)
                                Text("$points / $nextLevelPts XP", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                Text("المستوى ${level + 1}", style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                            }
                        }
                    }

                    // XP Missions Table ("How to earn XP")
                    Text("مهام كسب النقاط (XP)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            XpMissionRow(Icons.Outlined.CloudUpload, "نشر رواية جديدة للقرّاء", "+100 XP")
                            HorizontalDivider(color = colors.hairline)
                            XpMissionRow(Icons.Outlined.PersonOutline, "مكافأة فتح الحساب الجديد", "+50 XP")
                            HorizontalDivider(color = colors.hairline)
                            XpMissionRow(Icons.Outlined.Edit, "تحديث أو إضافة فصول لرواية منشورة", "+30 XP")
                            HorizontalDivider(color = colors.hairline)
                            XpMissionRow(Icons.AutoMirrored.Outlined.MenuBook, "قراءة رواية في مكتبة الأونلاين", "+15 XP")
                            HorizontalDivider(color = colors.hairline)
                            XpMissionRow(Icons.AutoMirrored.Outlined.Comment, "كتابة تعليق أدبي على رواية", "+10 XP")
                            HorizontalDivider(color = colors.hairline)
                            XpMissionRow(Icons.Outlined.FavoriteBorder, "تسجيل إعجاب على رواية", "+5 XP")
                        }
                    }

                    // Complete 7-Tier Literary Rank Ladder
                    Text("سُلّم الرتب الأدبية (7 رتب)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    MIRAX_RANK_TIERS.forEachIndexed { idx, tier ->
                        val nextMin = MIRAX_RANK_TIERS.getOrNull(idx + 1)?.minXp ?: Int.MAX_VALUE
                        val isCurrent = points >= tier.minXp && points < nextMin
                        val isUnlocked = points >= tier.minXp

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface,
                            border = BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = when {
                                    isCurrent -> colors.ribbon
                                    isUnlocked -> colors.sage.copy(alpha = 0.55f)
                                    else -> colors.hairline
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isCurrent -> colors.ribbonSoft
                                                isUnlocked -> colors.sage.copy(alpha = 0.16f)
                                                else -> colors.canvas
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) tier.icon else Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = when {
                                            isCurrent -> colors.ribbon
                                            isUnlocked -> colors.sage
                                            else -> colors.inkSecondary.copy(alpha = 0.6f)
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tier.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUnlocked) colors.inkPrimary else colors.inkSecondary
                                        )
                                        Text(
                                            text = when {
                                                isCurrent -> "رتبتك الحالية"
                                                isUnlocked -> "مفتوحة"
                                                else -> "${tier.minXp} XP"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when {
                                                isCurrent -> colors.ribbon
                                                isUnlocked -> colors.sage
                                                else -> colors.inkSecondary
                                            }
                                        )
                                    }
                                    Text(
                                        text = tier.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.inkSecondary
                                    )
                                    Text(
                                        text = "المستوى ${tier.minLevel}+ · تبدأ من ${tier.minXp} نقطة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun XpMissionRow(icon: ImageVector, title: String, reward: String) {
    val colors = MiraxTheme.colors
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
            Icon(icon, contentDescription = null, tint = colors.inkSecondary, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
        }
        Text(reward, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.sage)
    }
}

@Composable
fun AuthorPublicProfileDialog(
    authorId: String,
    authorNameFallback: String,
    onLoadProfile: (String, (Result<OnlineUserProfile>) -> Unit) -> Unit,
    onOpenNovel: (OnlineNovel) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    var profile by remember { mutableStateOf<OnlineUserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(authorId) {
        loading = true
        onLoadProfile(authorId) { res ->
            loading = false
            res.onSuccess { profile = it }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ملف الكاتب", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary)
                    }
                }
                HorizontalDivider(color = colors.hairline)

                if (loading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.ribbon)
                    }
                } else {
                    val p = profile
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(108.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = if (colors.isDark) {
                                                listOf(Color(0xFF281A18), Color(0xFF1A1918), Color(0xFF2D211B))
                                            } else {
                                                listOf(Color(0xFFEBE2D7), Color(0xFFDFD2C3), Color(0xFFE8D8C8))
                                            }
                                        )
                                    )
                            ) {
                                if (!p?.bannerUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = p?.bannerUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(colors.canvas)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(2.dp, colors.ribbon, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!p?.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(model = p?.avatarUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(Icons.Outlined.PersonOutline, null, tint = colors.ribbon, modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                        Text(p?.penName ?: authorNameFallback, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, color = colors.inkPrimary)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.ribbonSoft)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("المستوى ${p?.level ?: 1} · ${p?.rank ?: "قارئ مبتدئ"} (${p?.points ?: 0} XP)", style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                        }
                        val jd = formatIsoDate(p?.createdAt)
                        if (jd.isNotBlank()) {
                            Text("عضو منذ $jd", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        }
                    }

                    if (!p?.bio.isNullOrBlank()) {
                        Text(p!!.bio, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        LedgerMetricCell("المشاهدات", "${p?.totalViews ?: 0}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("الإعجابات", "${p?.totalLikes ?: 0}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("الروايات", "${p?.publishedCount ?: 0}", Modifier.weight(1f))
                    }

                    val novels = p?.publishedNovels.orEmpty()
                    if (novels.isNotEmpty()) {
                        HorizontalDivider(color = colors.hairline)
                        Text("الروايات المنشورة", style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
                        novels.forEach { n ->
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onOpenNovel(n)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary, modifier = Modifier.weight(1f))
                                    Text("${n.viewsCount} مشاهدة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Hidden Moderator Control Center — accessible anytime when signed in as Admin.
 */
@Composable
fun AdminModerationDialog(
    adminToken: String,
    onLoadDashboard: (String, (Result<AdminDashboardData>) -> Unit) -> Unit,
    onDeleteNovel: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onDismissAlert: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    var data by remember { mutableStateOf<AdminDashboardData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) }

    fun reload() {
        loading = true
        error = null
        onLoadDashboard(adminToken) { res ->
            loading = false
            res.onSuccess { data = it }.onFailure { error = it.message }
        }
    }

    LaunchedEffect(adminToken) { reload() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = colors.canvas) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "إغلاق لوحة المشرفين", tint = colors.inkPrimary)
                        }
                        Icon(Icons.Outlined.Shield, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Md))
                        Text("لوحة إدارة ميراكس", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                    }
                    IconButton(onClick = { reload() }, enabled = !loading) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "تحديث", tint = colors.inkPrimary)
                    }
                }

                data?.let { d ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(IntrinsicSize.Min)
                    ) {
                        LedgerMetricCell("المستخدمون", "${d.usersCount}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("القصص", "${d.novelsCount}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("المشاهدات", "${d.totalViews}", Modifier.weight(1f))
                        VerticalLedgerDivider()
                        LedgerMetricCell("التنبيهات", "${d.alertsCount}", Modifier.weight(1f))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("تراكر السرقات والبلاغات", "إدارة جميع القصص").forEachIndexed { idx, label ->
                        val sel = tab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) colors.ribbonSoft else colors.surface)
                                .clickable { tab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) colors.ribbon else colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.hairline)

                if (loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.ribbon)
                    }
                } else if (error != null) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(error!!, color = colors.danger)
                        TextButton(onClick = { reload() }) { Text("إعادة المحاولة", color = colors.ribbon) }
                    }
                } else {
                    val d = data!!
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (tab == 0) {
                            if (d.alerts.isEmpty()) {
                                Text("لا توجد أي تنبيهات سرقة أدبية أو بلاغات حالياً.", style = MaterialTheme.typography.bodyLarge, color = colors.inkSecondary)
                            } else {
                                d.alerts.forEach { alert ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.surface,
                                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Outlined.WarningAmber, null, tint = colors.danger, modifier = Modifier.size(18.dp))
                                                Text(
                                                    text = if (alert.similarity > 0) "تطابق ${alert.similarity}% · ${alert.reason}" else "بلاغ قارئ · ${alert.reason}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.danger
                                                )
                                            }
                                            Text("القصة المشتبه بها: ${alert.suspectTitle} (${alert.suspectAuthor})", style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
                                            if (alert.originalTitle.isNotBlank() && alert.originalAuthor.isNotBlank()) {
                                                Text("الأصل: ${alert.originalTitle} (${alert.originalAuthor})", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = {
                                                        onDeleteNovel(adminToken, alert.suspectNovelId) { reload() }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger, contentColor = colors.onRibbon),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f).height(42.dp)
                                                ) {
                                                    Icon(Icons.Outlined.DeleteOutline, null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("حذف القصة المخالفة", style = MaterialTheme.typography.labelMedium)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        onDismissAlert(adminToken, alert.id) { reload() }
                                                    },
                                                    border = BorderStroke(1.dp, colors.hairline),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.height(42.dp)
                                                ) { Text("تجاهل", color = colors.inkSecondary) }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            if (d.novels.isEmpty()) {
                                Text("لا توجد قصص منشورة حالياً.", style = MaterialTheme.typography.bodyLarge, color = colors.inkSecondary)
                            } else {
                                d.novels.forEach { n ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.surface,
                                        border = BorderStroke(1.dp, if (n.flaggedPlagiarism) colors.danger else colors.hairline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
                                                Text("بقلم ${n.authorName} · ${n.chaptersCount} فصول · ${n.viewsCount} مشاهدة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                            }
                                            IconButton(onClick = {
                                                onDeleteNovel(adminToken, n.id) { reload() }
                                            }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف القصة", tint = colors.danger)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerMetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = MiraxTheme.colors
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = colors.inkPrimary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary, maxLines = 1)
    }
}

@Composable
private fun VerticalLedgerDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 6.dp)
            .background(MiraxTheme.colors.hairline)
    )
}

private fun formatIsoDate(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return iso.take(10).replace("-", "/")
}
