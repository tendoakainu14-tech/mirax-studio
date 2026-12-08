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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun OnlineProfilePanel(
    profile: OnlineUserProfile?,
    fallbackPenName: String,
    onImportAvatar: suspend (android.net.Uri) -> String?,
    onUpdateProfile: (bio: String?, avatarPath: String?, clearAvatar: Boolean, onComplete: (Result<OnlineUserProfile>) -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onOpenNovel: (OnlineNovel) -> Unit
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var bioText by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                msg = null
                val localPath = onImportAvatar(uri)
                if (localPath != null) {
                    onUpdateProfile(null, localPath, false) { res ->
                        busy = false
                        res.onSuccess {
                            isErr = false
                            msg = "تم تحديث صورة الملف الشخصي بنجاح."
                        }.onFailure { err ->
                            isErr = true
                            msg = err.message ?: "تعذّر رفع الصورة."
                        }
                    }
                } else {
                    busy = false
                }
            }
        }
    }

    val points = profile?.points ?: 0
    val level = profile?.level ?: 1
    val rank = profile?.rank ?: "قارئ مبتدئ"
    val nextLevelPts = (profile?.nextLevelPoints ?: 100).coerceAtLeast(100)
    val levelProgress = ((points % 100) / 100f).coerceIn(0f, 1f)
    val joinDate = formatIsoDate(profile?.createdAt)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Profile Identity & Level/Rank Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(colors.canvas)
                            .border(2.dp, colors.ribbon, CircleShape)
                            .clickable(enabled = !busy) { avatarPicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profile?.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = profile?.avatarUrl,
                                contentDescription = "صورة الملف الشخصي",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Outlined.PersonOutline,
                                contentDescription = "إضافة صورة شخصية",
                                tint = colors.ribbon,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = profile?.penName?.ifBlank { fallbackPenName } ?: fallbackPenName,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Serif,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.ribbonSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "المستوى $level · $rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.ribbon
                                )
                            }
                        }
                        if (joinDate.isNotBlank()) {
                            Text(
                                text = "تاريخ فتح الحساب: $joinDate",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }

                // Change Avatar Button
                OutlinedButton(
                    onClick = { avatarPicker.launch("image/*") },
                    enabled = !busy,
                    border = BorderStroke(1.dp, colors.hairline),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (profile?.avatarUrl.isNullOrBlank()) "إضافة صورة للملف الشخصي" else "تغيير صورة الملف الشخصي",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkPrimary
                    )
                }

                // XP & Level Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Outlined.MilitaryTech, null, tint = colors.ribbon, modifier = Modifier.size(16.dp))
                            Text("$points نقطة (XP)", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                        }
                        Text("التالي: $nextLevelPts XP", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    }
                    LinearProgressIndicator(
                        progress = { levelProgress },
                        color = colors.ribbon,
                        trackColor = colors.hairline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = "التسجيل +50 · القراءة +15 · الإعجاب +5 · التعليق +10 · النشر +100",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                }

                // Author Metrics Strip (Views / Likes / Published)
                HorizontalDivider(color = colors.hairline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileMetricBox("المشاهدات", "${profile?.totalViews ?: 0}")
                    ProfileMetricBox("الإعجابات", "${profile?.totalLikes ?: 0}")
                    ProfileMetricBox("الروايات", "${profile?.publishedCount ?: 0}")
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
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(if (isErr) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle, null, tint = accent, modifier = Modifier.size(MiraxIconSize.Sm))
                Text(msg!!, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
            }
        }

        // 2. Bio Editor Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("النبذة التعريفية (البايو)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                OutlinedTextField(
                    value = bioText,
                    onValueChange = { if (it.length <= 300) bioText = it },
                    placeholder = { Text("عرّف القرّاء بنفسك وأسلوبك الأدبي...", color = colors.inkSecondary.copy(alpha = 0.65f)) },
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
                        onUpdateProfile(bioText, null, false) { res ->
                            busy = false
                            res.onSuccess {
                                isErr = false
                                msg = "تم حفظ النبذة الشخصية بنجاح."
                            }.onFailure { err ->
                                isErr = true
                                msg = err.message ?: "تعذّر حفظ النبذة."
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

        // 3. Author's Published Novels Showcase
        val published = profile?.publishedNovels.orEmpty()
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("رواياتك المنشورة (${published.size})", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                if (published.isEmpty()) {
                    Text(
                        text = "لم تنشر أي رواية بعد. انشر روايتك الأولى من تبويب «منشوراتي» لتربح +100 نقطة!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                } else {
                    published.forEach { n ->
                        Surface(
                            onClick = { onOpenNovel(n) },
                            shape = RoundedCornerShape(8.dp),
                            color = colors.canvas,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, fontFamily = FontFamily.Serif, color = colors.inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${n.genre} · ${n.chaptersCount} فصول", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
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

        // 4. Sign Out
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .border(1.5.dp, colors.ribbon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!p?.avatarUrl.isNullOrBlank()) {
                                AsyncImage(model = p?.avatarUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Outlined.PersonOutline, null, tint = colors.ribbon, modifier = Modifier.size(28.dp))
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(p?.penName ?: authorNameFallback, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, color = colors.inkPrimary)
                            Text("المستوى ${p?.level ?: 1} · ${p?.rank ?: "قارئ مبتدئ"} (${p?.points ?: 0} XP)", style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                            val jd = formatIsoDate(p?.createdAt)
                            if (jd.isNotBlank()) {
                                Text("عضو منذ $jd", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                            }
                        }
                    }

                    if (!p?.bio.isNullOrBlank()) {
                        Text(p!!.bio, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ProfileMetricBox("المشاهدات", "${p?.totalViews ?: 0}")
                        ProfileMetricBox("الإعجابات", "${p?.totalLikes ?: 0}")
                        ProfileMetricBox("الروايات", "${p?.publishedCount ?: 0}")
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
                                    modifier = Modifier.padding(10.dp),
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
 * Hidden Moderator Control Center — accessible ONLY after server-verified Admin Login.
 * Includes the automatic Plagiarism & Stolen-Work Tracker and full content moderation controls.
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

                // Stats Bar
                data?.let { d ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileMetricBox("المستخدمون", "${d.usersCount}")
                        ProfileMetricBox("القصص", "${d.novelsCount}")
                        ProfileMetricBox("المشاهدات", "${d.totalViews}")
                        ProfileMetricBox("التنبيهات", "${d.alertsCount}")
                    }
                }

                // 2 Tabs: Plagiarism Tracker | All Stories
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
private fun ProfileMetricBox(label: String, value: String) {
    val colors = MiraxTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, color = colors.inkPrimary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
    }
}

private fun formatIsoDate(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return iso.take(10).replace("-", "/")
}
