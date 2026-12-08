package com.medad.writersstudio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Comment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.NOVEL_GENRES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.OnlineAuthResult
import com.medad.writersstudio.data.OnlineChapter
import com.medad.writersstudio.data.OnlineComment
import com.medad.writersstudio.data.OnlineNovel
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.editorialChipColors
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme

@Composable
fun OnlinePublishingScreen(
    db: StudioDatabase,
    onlineNovels: List<OnlineNovel>,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSaveServerConfig: (url: String, anonKey: String, onComplete: (Result<Int>) -> Unit) -> Unit,
    onSignUp: (email: String, password: String, penName: String, onComplete: (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onSignIn: (email: String, password: String, onComplete: (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onPublishNovel: (
        novel: Novel,
        selectedChapterIds: Set<String>,
        includeCover: Boolean,
        onComplete: (Result<Unit>) -> Unit
    ) -> Unit,
    onUnpublishNovel: (novel: Novel, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onLoadDetails: (
        novelId: String,
        onChapters: (Result<List<OnlineChapter>>) -> Unit,
        onComments: (Result<List<OnlineComment>>) -> Unit
    ) -> Unit,
    onPostComment: (novelId: String, body: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onLikeNovel: (novelId: String, onComplete: (Result<Unit>) -> Unit) -> Unit
) {
    val colors = MiraxTheme.colors
    val settings = db.settings
    val isServerConfigured = settings.supabaseUrl.startsWith("http") && settings.supabaseAnonKey.length > 20
    val isSignedIn = settings.onlineAccessToken.isNotBlank() && settings.onlineUserId.isNotBlank()

    var selectedTab by remember { mutableIntStateOf(0) }
    var readingNovel by remember { mutableStateOf<OnlineNovel?>(null) }
    var publishingNovel by remember { mutableStateOf<Novel?>(null) }

    LaunchedEffect(isServerConfigured) {
        if (isServerConfigured) {
            onRefresh()
        }
    }

    Scaffold(
        containerColor = colors.canvas
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Editorial Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "العودة للمكتبة",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    Column {
                        Text(
                            text = "النشر الأونلاين",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isServerConfigured) colors.sage else colors.inkSecondary)
                            )
                            Text(
                                text = if (isServerConfigured) {
                                    if (isSignedIn) "متصل · ${settings.onlinePenName.ifBlank { settings.onlineUserEmail }}"
                                    else "متصل · تصفّح كزائر"
                                } else {
                                    "السيرفر غير مربوط بعد"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(onClick = onRefresh, enabled = isServerConfigured && !isLoading) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "تحديث المكتبة الأونلاين",
                        tint = if (isServerConfigured) colors.inkPrimary else colors.inkSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }
            }

            // 3-Segment Section Switcher (Discover / My Publications / Account & Server)
            val tabs = listOf("اكتشف", "منشوراتي", "السيرفر والحساب")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.ribbonSoft else colors.surface)
                            .clickable { selectedTab = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) colors.ribbon else colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.hairline)

            when (selectedTab) {
                0 -> DiscoverOnlineTab(
                    isServerConfigured = isServerConfigured,
                    onlineNovels = onlineNovels,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onGoToServerSetup = { selectedTab = 2 },
                    onRefresh = onRefresh,
                    onOpenNovel = { readingNovel = it }
                )

                1 -> MyPublicationsTab(
                    localNovels = db.novels,
                    isServerConfigured = isServerConfigured,
                    isSignedIn = isSignedIn,
                    onGoToAccount = { selectedTab = 2 },
                    onOpenPublishDialog = { publishingNovel = it },
                    onUnpublish = onUnpublishNovel
                )

                else -> ServerAndAccountTab(
                    settings = settings,
                    isServerConfigured = isServerConfigured,
                    isSignedIn = isSignedIn,
                    onSaveServerConfig = onSaveServerConfig,
                    onSignUp = onSignUp,
                    onSignIn = onSignIn,
                    onSignOut = onSignOut
                )
            }
        }
    }

    readingNovel?.let { novel ->
        OnlineNovelReaderDialog(
            novel = novel,
            isSignedIn = isSignedIn,
            onLoadDetails = onLoadDetails,
            onPostComment = onPostComment,
            onLike = onLikeNovel,
            onDismiss = { readingNovel = null }
        )
    }

    publishingNovel?.let { localNovel ->
        PublishNovelDialog(
            novel = localNovel,
            onPublish = { selectedIds, includeCover, onDone ->
                onPublishNovel(localNovel, selectedIds, includeCover, onDone)
            },
            onDismiss = { publishingNovel = null }
        )
    }
}

@Composable
private fun DiscoverOnlineTab(
    isServerConfigured: Boolean,
    onlineNovels: List<OnlineNovel>,
    isLoading: Boolean,
    errorMessage: String?,
    onGoToServerSetup: () -> Unit,
    onRefresh: () -> Unit,
    onOpenNovel: (OnlineNovel) -> Unit
) {
    val colors = MiraxTheme.colors
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("الكل") }

    if (!isServerConfigured) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.ribbonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Public, contentDescription = null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Lg))
            }
            Text(
                text = "مكتبة النشر الأونلاين جاهزة للربط",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Text(
                text = "اربط التطبيق بمشروع Supabase المجاني الخاص بك لتفتح قسم النشر والقراءة للجميع: رفع الروايات والفصول، الأغلفة، المشاهدات، الإعجابات، وتعليقات القرّاء.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSecondary
            )
            Button(
                onClick = onGoToServerSetup,
                colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Outlined.Dns, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Md))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إعداد السيرفر المجاني (Supabase)", style = MaterialTheme.typography.labelLarge)
            }
        }
        return
    }

    val filtered = remember(onlineNovels, query, selectedGenre) {
        onlineNovels.filter { n ->
            val genreOk = selectedGenre == "الكل" || n.genre == selectedGenre
            val queryOk = query.isBlank() ||
                n.title.contains(query, ignoreCase = true) ||
                n.authorName.contains(query, ignoreCase = true) ||
                n.genre.contains(query, ignoreCase = true)
            genreOk && queryOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث في الروايات المنشورة...", color = colors.inkSecondary) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = colors.inkSecondary) },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("الكل") + NOVEL_GENRES).forEach { g ->
                        FilterChip(
                            selected = selectedGenre == g,
                            onClick = { selectedGenre = g },
                            label = { Text(g, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = colors.ribbon, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("جاري تحميل الروايات المنشورة...", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                }
            }
        } else if (errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.danger.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(errorMessage, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                        TextButton(onClick = onRefresh) {
                            Text("إعادة المحاولة", color = colors.ribbon)
                        }
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (onlineNovels.isEmpty()) "لا توجد روايات منشورة بعد" else "لا توجد نتائج مطابقة",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = if (onlineNovels.isEmpty()) {
                            "كن أول كاتب ينشر روايته من تبويب «منشوراتي» ليقرأها الجميع."
                        } else {
                            "جرّب تغيير التصنيف أو كلمة البحث."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { novel ->
                OnlineNovelListCard(novel = novel, onClick = { onOpenNovel(novel) })
            }
        }
    }
}

@Composable
private fun OnlineNovelListCard(
    novel: OnlineNovel,
    onClick: () -> Unit
) {
    val colors = MiraxTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!novel.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = novel.coverUrl,
                    contentDescription = novel.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(68.dp)
                        .aspectRatio(0.68f)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, colors.hairline, RoundedCornerShape(6.dp))
                )
            } else {
                BookCoverArt(
                    title = novel.title,
                    author = novel.authorName,
                    genre = novel.genre,
                    coverImagePath = null,
                    coverPresetId = novel.coverPresetId,
                    compact = true,
                    is3D = novel.coverIs3D,
                    modifier = Modifier.width(68.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${novel.genre}  ·  ${novel.status}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ribbon
                )
                Text(
                    text = novel.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    color = colors.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "بقلم ${novel.authorName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
                if (novel.synopsis.isNotBlank()) {
                    Text(
                        text = novel.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${novel.chaptersCount} فصول",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.Visibility, null, tint = colors.inkSecondary, modifier = Modifier.size(14.dp))
                        Text("${novel.viewsCount}", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.FavoriteBorder, null, tint = colors.ribbon, modifier = Modifier.size(14.dp))
                        Text("${novel.likesCount}", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyPublicationsTab(
    localNovels: List<Novel>,
    isServerConfigured: Boolean,
    isSignedIn: Boolean,
    onGoToAccount: () -> Unit,
    onOpenPublishDialog: (Novel) -> Unit,
    onUnpublish: (Novel, (Result<Unit>) -> Unit) -> Unit
) {
    val colors = MiraxTheme.colors
    var feedback by remember { mutableStateOf<String?>(null) }

    if (!isServerConfigured || !isSignedIn) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (!isServerConfigured) "اربط السيرفر أولاً" else "سجّل الدخول للنشر",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Text(
                text = if (!isServerConfigured) {
                    "أضف بيانات مشروع Supabase المجاني من تبويب «السيرفر والحساب» لتبدأ بنشر رواياتك."
                } else {
                    "أنشئ حساب كاتب مجاني أو سجّل الدخول لتتمكن من نشر رواياتك وحماية حقوق تعديلها وحذفها."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSecondary
            )
            Button(
                onClick = onGoToAccount,
                colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("الانتقال إلى السيرفر والحساب", style = MaterialTheme.typography.labelLarge)
            }
        }
        return
    }

    if (localNovels.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("لا توجد روايات في مكتبتك المحلية", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
            Text("أنشئ رواية واكتب فصلها الأول من شاشة المكتبة ثم عد هنا لنشرها أونلاين.", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (feedback != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedback!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        items(localNovels, key = { it.id }) { novel ->
            val isPublished = !novel.publishedOnlineId.isNullOrBlank()
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCoverArt(
                            title = novel.title,
                            author = novel.author,
                            genre = novel.genre,
                            coverImagePath = novel.coverImagePath,
                            coverPresetId = novel.coverPresetId,
                            compact = true,
                            is3D = novel.coverIs3D,
                            modifier = Modifier.width(56.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPublished) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = if (isPublished) colors.sage else colors.inkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isPublished) "منشورة أونلاين" else "مسودة محلية خاصة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isPublished) colors.sage else colors.inkSecondary
                                )
                            }
                            Text(
                                text = novel.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${novel.chapters.size} فصول · %,d كلمة".format(novel.totalWordCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenPublishDialog(novel) },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(MiraxIconSize.Sm))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPublished) "تحديث الفصول المنشورة" else "نشر أونلاين",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        if (isPublished) {
                            OutlinedButton(
                                onClick = {
                                    onUnpublish(novel) { res ->
                                        feedback = if (res.isSuccess) "تم إلغاء نشر «${novel.title}»."
                                        else res.exceptionOrNull()?.message ?: "تعذّر إلغاء النشر."
                                    }
                                },
                                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "إلغاء النشر", tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerAndAccountTab(
    settings: com.medad.writersstudio.data.StudioSettings,
    isServerConfigured: Boolean,
    isSignedIn: Boolean,
    onSaveServerConfig: (String, String, (Result<Int>) -> Unit) -> Unit,
    onSignUp: (String, String, String, (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onSignIn: (String, String, (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    val colors = MiraxTheme.colors
    var urlText by remember(settings.supabaseUrl) { mutableStateOf(settings.supabaseUrl) }
    var keyText by remember(settings.supabaseAnonKey) { mutableStateOf(settings.supabaseAnonKey) }
    var serverBusy by remember { mutableStateOf(false) }
    var serverMsg by remember { mutableStateOf<String?>(null) }
    var serverErr by remember { mutableStateOf(false) }

    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf(settings.onlineUserEmail) }
    var password by remember { mutableStateOf("") }
    var penName by remember { mutableStateOf(settings.onlinePenName) }
    var authBusy by remember { mutableStateOf(false) }
    var authMsg by remember { mutableStateOf<String?>(null) }
    var authErr by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Author Account Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PersonOutline, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Md))
                    Text("حساب الكاتب والقارئ", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                }

                if (isSignedIn) {
                    Text("اسم القلم: ${settings.onlinePenName.ifBlank { "كاتب ميراكس" }}", style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
                    Text(settings.onlineUserEmail, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Outlined.Logout, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تسجيل الخروج", color = colors.danger)
                    }
                } else {
                    if (isSignUpMode) {
                        OutlinedTextField(
                            value = penName,
                            onValueChange = { penName = it },
                            label = { Text("اسم القلم (يظهر للقراء)") },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("البريد الإلكتروني") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور (6 أحرف فأكثر)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (authMsg != null) {
                        StatusStrip(text = authMsg!!, isError = authErr)
                    }

                    Button(
                        onClick = {
                            authBusy = true
                            authMsg = null
                            if (isSignUpMode) {
                                onSignUp(email, password, penName) { res ->
                                    authBusy = false
                                    res.onSuccess { auth ->
                                        authErr = false
                                        authMsg = if (auth.requiresEmailConfirm) {
                                            "تم إنشاء الحساب! افحص بريدك لتأكيد التسجيل ثم سجّل الدخول."
                                        } else {
                                            "تم إنشاء الحساب وتسجيل الدخول بنجاح."
                                        }
                                    }.onFailure { err ->
                                        authErr = true
                                        authMsg = err.message ?: "تعذّر إنشاء الحساب."
                                    }
                                }
                            } else {
                                onSignIn(email, password) { res ->
                                    authBusy = false
                                    res.onSuccess {
                                        authErr = false
                                        authMsg = "تم تسجيل الدخول بنجاح."
                                    }.onFailure { err ->
                                        authErr = true
                                        authMsg = err.message ?: "تعذّر تسجيل الدخول."
                                    }
                                }
                            }
                        },
                        enabled = isServerConfigured && email.isNotBlank() && password.length >= 6 && !authBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (authBusy) {
                            CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text(if (isSignUpMode) "إنشاء حساب مجاني" else "تسجيل الدخول", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    TextButton(
                        onClick = {
                            isSignUpMode = !isSignUpMode
                            authMsg = null
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (isSignUpMode) "لديك حساب بالفعل؟ سجّل الدخول" else "مستخدم جديد؟ أنشئ حساباً مجانياً",
                            color = colors.cobalt
                        )
                    }
                }
            }
        }

        // 2. Free Supabase Server Configuration Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Dns, null, tint = colors.cobalt, modifier = Modifier.size(MiraxIconSize.Md))
                    Text("إعداد السيرفر المجاني (Supabase)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                }

                Text(
                    text = "1) أنشئ مشروعاً مجانياً على supabase.com\n2) انسخ ملف supabase_schema.sql في SQL Editor واضغط Run\n3) الصق Project URL و Anon Public Key هنا:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )

                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("Supabase Project URL") },
                    placeholder = { Text("https://xxxxx.supabase.co", color = colors.inkSecondary.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text("Anon Public Key") },
                    minLines = 2,
                    maxLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (serverMsg != null) {
                    StatusStrip(text = serverMsg!!, isError = serverErr)
                }

                Button(
                    onClick = {
                        serverBusy = true
                        serverMsg = null
                        onSaveServerConfig(urlText, keyText) { res ->
                            serverBusy = false
                            res.onSuccess {
                                serverErr = false
                                serverMsg = "تم الاتصال بسيرفر Supabase بنجاح! يمكنك الآن التصفح والنشر."
                            }.onFailure { err ->
                                serverErr = true
                                serverMsg = err.message ?: "تعذّر الاتصال بالسيرفر."
                            }
                        }
                    },
                    enabled = urlText.isNotBlank() && keyText.isNotBlank() && !serverBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.cobalt, contentColor = colors.onRibbon),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (serverBusy) {
                        CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Text("حفظ واختبار الاتصال بالسيرفر", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishNovelDialog(
    novel: Novel,
    onPublish: (selectedChapterIds: Set<String>, includeCover: Boolean, onDone: (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    val sortedChapters = remember(novel) { novel.chapters.sortedBy { it.orderIndex } }
    var selectedIds by remember(novel) { mutableStateOf(sortedChapters.map { it.id }.toSet()) }
    var includeCover by remember { mutableStateOf(!novel.coverImagePath.isNullOrBlank()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isErr by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!busy) onDismiss() },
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("نشر «${novel.title}» أونلاين", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = { if (!busy) onDismiss() }) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary)
                    }
                }
                HorizontalDivider(color = colors.hairline)

                Text("اختر الفصول التي تريد نشرها للقرّاء:", style = MaterialTheme.typography.labelLarge, color = colors.inkSecondary)

                sortedChapters.forEachIndexed { idx, ch ->
                    val checked = ch.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                selectedIds = if (checked) selectedIds - ch.id else selectedIds + ch.id
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds = if (isChecked) selectedIds + ch.id else selectedIds - ch.id
                            },
                            colors = CheckboxDefaults.colors(checkedColor = colors.ribbon, checkmarkColor = colors.onRibbon)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الفصل ${idx + 1}: ${ch.title}", style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                            Text("${ch.wordCount} كلمة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        }
                    }
                }

                if (!novel.coverImagePath.isNullOrBlank()) {
                    HorizontalDivider(color = colors.hairline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("رفع صورة الغلاف مع الرواية", style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                        Switch(
                            checked = includeCover,
                            onCheckedChange = { includeCover = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.onRibbon, checkedTrackColor = colors.ribbon)
                        )
                    }
                }

                if (message != null) {
                    StatusStrip(text = message!!, isError = isErr)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !busy,
                        border = BorderStroke(1.dp, colors.hairline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            busy = true
                            message = null
                            onPublish(selectedIds, includeCover) { res ->
                                busy = false
                                res.onSuccess {
                                    isErr = false
                                    message = "تم نشر الرواية بنجاح! أصبحت متاحة الآن للقرّاء في تبويب «اكتشف»."
                                }.onFailure { err ->
                                    isErr = true
                                    message = err.message ?: "تعذّر نشر الرواية."
                                }
                            }
                        },
                        enabled = selectedIds.isNotEmpty() && !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.4f).height(48.dp)
                    ) {
                        if (busy) {
                            CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text("نشر الآن (${selectedIds.size} فصول)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineNovelReaderDialog(
    novel: OnlineNovel,
    isSignedIn: Boolean,
    onLoadDetails: (
        novelId: String,
        onChapters: (Result<List<OnlineChapter>>) -> Unit,
        onComments: (Result<List<OnlineComment>>) -> Unit
    ) -> Unit,
    onPostComment: (novelId: String, body: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onLike: (novelId: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    var chapters by remember { mutableStateOf<List<OnlineChapter>>(emptyList()) }
    var comments by remember { mutableStateOf<List<OnlineComment>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var activeChapterIdx by remember { mutableIntStateOf(0) }
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var liked by remember { mutableStateOf(false) }
    var likesCount by remember(novel.likesCount) { mutableIntStateOf(novel.likesCount) }
    var commentText by remember { mutableStateOf("") }
    var sendingComment by remember { mutableStateOf(false) }

    fun reload() {
        loading = true
        onLoadDetails(
            novel.id,
            { res ->
                loading = false
                res.onSuccess { chapters = it }
            },
            { res ->
                res.onSuccess { comments = it }
            }
        )
    }

    LaunchedEffect(novel.id) { reload() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = colors.canvas) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                // Top Reader Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق القارئ", tint = colors.inkPrimary)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(novel.title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("بقلم ${novel.authorName}", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(14f) }) {
                            Icon(Icons.Outlined.TextDecrease, contentDescription = "تصغير الخط", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                        IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) }) {
                            Icon(Icons.Outlined.TextIncrease, contentDescription = "تكبير الخط", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                    }
                }
                HorizontalDivider(color = colors.hairline)

                if (loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.ribbon)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (chapters.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chapters.forEachIndexed { idx, ch ->
                                    FilterChip(
                                        selected = activeChapterIdx == idx,
                                        onClick = { activeChapterIdx = idx },
                                        label = { Text("الفصل ${idx + 1}: ${ch.title}", maxLines = 1) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = editorialChipColors()
                                    )
                                }
                            }

                            val current = chapters.getOrNull(activeChapterIdx)
                            if (current != null) {
                                Text(
                                    text = current.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontFamily = FontFamily.Serif,
                                    color = colors.inkPrimary
                                )
                                Text(
                                    text = current.content.ifBlank { "(فصل فارغ)" },
                                    fontFamily = FontFamily.Serif,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.8f).sp,
                                    color = colors.inkPrimary
                                )
                            }
                        } else {
                            Text("لا توجد فصول منشورة في هذه الرواية حالياً.", style = MaterialTheme.typography.bodyLarge, color = colors.inkSecondary)
                        }

                        HorizontalDivider(color = colors.hairline)

                        // Like & Stats Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (!liked) {
                                        liked = true
                                        likesCount++
                                        onLike(novel.id) {}
                                    }
                                },
                                border = BorderStroke(1.dp, if (liked) colors.ribbon else colors.hairline),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Outlined.FavoriteBorder, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعجاب ($likesCount)", color = colors.inkPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.Comment, null, tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                                Text("${comments.size} تعليقات", style = MaterialTheme.typography.labelLarge, color = colors.inkSecondary)
                            }
                        }

                        // Comments Section
                        if (isSignedIn) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("اكتب رأيك في الرواية...", color = colors.inkSecondary) },
                                    colors = editorialTextFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (commentText.isNotBlank() && !sendingComment) {
                                            sendingComment = true
                                            val text = commentText
                                            onPostComment(novel.id, text) { res ->
                                                sendingComment = false
                                                if (res.isSuccess) {
                                                    commentText = ""
                                                    reload()
                                                }
                                            }
                                        }
                                    },
                                    enabled = commentText.isNotBlank() && !sendingComment
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "إرسال التعليق", tint = colors.ribbon)
                                }
                            }
                        } else {
                            Text(
                                text = "سجّل الدخول من تبويب «السيرفر والحساب» لإضافة تعليقك.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }

                        comments.forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(c.authorName, style = MaterialTheme.typography.labelLarge, color = colors.ribbon)
                                    Text(c.body, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusStrip(text: String, isError: Boolean) {
    val colors = MiraxTheme.colors
    val accent = if (isError) colors.danger else colors.sage
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(MiraxIconSize.Sm)
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
    }
}
