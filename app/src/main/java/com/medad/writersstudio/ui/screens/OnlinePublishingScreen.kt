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
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.material3.AlertDialog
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
import com.medad.writersstudio.data.AdminDashboardData
import com.medad.writersstudio.data.NOVEL_GENRES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.OnlineAuthResult
import com.medad.writersstudio.data.OnlineChapter
import com.medad.writersstudio.data.OnlineComment
import com.medad.writersstudio.data.OnlineNovel
import com.medad.writersstudio.data.OnlineNovelDetails
import com.medad.writersstudio.data.OnlineUserProfile
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.ui.components.AdminModerationDialog
import com.medad.writersstudio.ui.components.AuthorPublicProfileDialog
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.LevelsAndRanksDialog
import com.medad.writersstudio.ui.components.OnlineProfilePanel
import com.medad.writersstudio.ui.components.editorialChipColors
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme

@Composable
fun OnlinePublishingScreen(
    db: StudioDatabase,
    onlineNovels: List<OnlineNovel>,
    onlineProfile: OnlineUserProfile?,
    isLoading: Boolean,
    errorMessage: String?,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onImportAvatar: suspend (android.net.Uri) -> String?,
    onUpdateProfile: (
        bio: String?,
        avatarPath: String?,
        clearAvatar: Boolean,
        bannerPath: String?,
        clearBanner: Boolean,
        onComplete: (Result<OnlineUserProfile>) -> Unit
    ) -> Unit,
    onLoadPublicProfile: (userId: String, onComplete: (Result<OnlineUserProfile>) -> Unit) -> Unit,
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
    onLoadDetails: (novelId: String, onResult: (Result<OnlineNovelDetails>) -> Unit) -> Unit,
    onPostComment: (novelId: String, body: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onLikeNovel: (novelId: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onReportNovel: (novelId: String, reason: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onAdminLogin: (passcode: String, email: String, penName: String, onComplete: (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onLoadAdminDashboard: (adminToken: String, onComplete: (Result<AdminDashboardData>) -> Unit) -> Unit,
    onAdminDeleteNovel: (adminToken: String, novelId: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onAdminDismissAlert: (adminToken: String, alertId: String, onComplete: (Result<Unit>) -> Unit) -> Unit
) {
    val colors = MiraxTheme.colors
    val settings = db.settings
    val isSignedIn = settings.onlineAccessToken.isNotBlank() && settings.onlineUserId.isNotBlank()
    val isAdmin = isSignedIn && settings.onlineRole == "admin"

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var readingNovel by remember { mutableStateOf<OnlineNovel?>(null) }
    var publishingNovel by remember { mutableStateOf<Novel?>(null) }
    var viewingAuthor by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showAdminModal by remember { mutableStateOf(false) }
    var showLevelsModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onRefresh()
    }

    Scaffold(
        containerColor = colors.canvas
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Editorial Top Bar (Clean — persistent Admin Shield when logged in as Admin)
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
                    Column(
                        modifier = Modifier.clickable(enabled = isSignedIn) { showLevelsModal = true }
                    ) {
                        Text(
                            text = "مكتبة ميراكس الأونلاين",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = if (isSignedIn) {
                                val lv = onlineProfile?.level ?: 1
                                val rk = onlineProfile?.rank ?: "قارئ مبتدئ"
                                val rolePrefix = if (isAdmin) "مشرف · " else ""
                                "$rolePrefix${settings.onlinePenName.ifBlank { "كاتب" }} · المستوى $lv ($rk)"
                            } else {
                                "اقرأ وانشر رواياتك واجمع النقاط"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSignedIn) colors.ribbon else colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(onClick = { showAdminModal = true }) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = "لوحة إدارة ميراكس",
                                tint = colors.ribbon,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                    }
                    IconButton(onClick = onRefresh, enabled = !isLoading) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "تحديث المكتبة",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                }
            }

            // 3-Segment Section Switcher (Discover / My Publications / My Profile)
            val tabs = listOf("اكتشف", "منشوراتي", "ملفي")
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
                    onlineNovels = onlineNovels,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    isAdmin = isAdmin,
                    onAdminDeleteNovel = { novelId ->
                        onAdminDeleteNovel(settings.onlineAccessToken, novelId) {}
                    },
                    onGoToPublish = { selectedTab = 1 },
                    onRefresh = onRefresh,
                    onOpenNovel = { readingNovel = it },
                    onOpenAuthor = { id, name -> viewingAuthor = id to name }
                )

                1 -> MyPublicationsTab(
                    localNovels = db.novels,
                    isSignedIn = isSignedIn,
                    onGoToAccount = { selectedTab = 2 },
                    onOpenPublishDialog = { publishingNovel = it },
                    onUnpublish = onUnpublishNovel
                )

                else -> {
                    if (isSignedIn) {
                        OnlineProfilePanel(
                            profile = onlineProfile,
                            fallbackPenName = settings.onlinePenName.ifBlank { "كاتب ميراكس" },
                            isAdmin = isAdmin,
                            onOpenAdminPanel = { showAdminModal = true },
                            onOpenLevelsSystem = { showLevelsModal = true },
                            onImportAvatar = onImportAvatar,
                            onUpdateProfile = onUpdateProfile,
                            onSignOut = onSignOut,
                            onOpenNovel = { readingNovel = it }
                        )
                    } else {
                        AuthAndHiddenAdminTab(
                            defaultEmail = settings.onlineUserEmail,
                            defaultPenName = settings.onlinePenName,
                            onSignUp = onSignUp,
                            onSignIn = onSignIn,
                            onAdminLogin = { passcode, email, penName, onDone ->
                                onAdminLogin(passcode, email, penName) { res ->
                                    onDone(res)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    readingNovel?.let { novel ->
        OnlineNovelReaderDialog(
            novel = novel,
            isSignedIn = isSignedIn,
            isAdmin = isAdmin,
            onAdminDelete = {
                onAdminDeleteNovel(settings.onlineAccessToken, novel.id) { res ->
                    if (res.isSuccess) readingNovel = null
                }
            },
            onLoadDetails = onLoadDetails,
            onPostComment = onPostComment,
            onLike = onLikeNovel,
            onReport = onReportNovel,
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

    viewingAuthor?.let { (authorId, authorName) ->
        AuthorPublicProfileDialog(
            authorId = authorId,
            authorNameFallback = authorName,
            onLoadProfile = onLoadPublicProfile,
            onOpenNovel = { readingNovel = it },
            onDismiss = { viewingAuthor = null }
        )
    }

    if (showLevelsModal) {
        LevelsAndRanksDialog(
            points = onlineProfile?.points ?: 0,
            level = onlineProfile?.level ?: 1,
            rank = onlineProfile?.rank ?: "قارئ مبتدئ",
            onDismiss = { showLevelsModal = false }
        )
    }

    if (showAdminModal && isAdmin) {
        AdminModerationDialog(
            adminToken = settings.onlineAccessToken,
            onLoadDashboard = onLoadAdminDashboard,
            onDeleteNovel = onAdminDeleteNovel,
            onDismissAlert = onAdminDismissAlert,
            onDismiss = { showAdminModal = false }
        )
    }
}

@Composable
private fun AuthAndHiddenAdminTab(
    defaultEmail: String,
    defaultPenName: String,
    onSignUp: (String, String, String, (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onSignIn: (String, String, (Result<OnlineAuthResult>) -> Unit) -> Unit,
    onAdminLogin: (String, String, String, (Result<OnlineAuthResult>) -> Unit) -> Unit
) {
    val colors = MiraxTheme.colors
    var isSignUpMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf(defaultEmail) }
    var password by remember { mutableStateOf("") }
    var penName by remember { mutableStateOf(defaultPenName) }
    var authBusy by remember { mutableStateOf(false) }
    var authMsg by remember { mutableStateOf<String?>(null) }
    var authErr by remember { mutableStateOf(false) }

    // Hidden Moderator Trigger: activates ONLY when the email ends with "ادمن" or "admin"
    val trimmedEmail = email.trim()
    val isHiddenAdminTrigger = trimmedEmail.endsWith("ادمن") ||
        trimmedEmail.endsWith("أدمن") ||
        trimmedEmail.lowercase().endsWith("admin")
    var adminPasscode by remember { mutableStateOf("") }
    var adminBusy by remember { mutableStateOf(false) }
    var adminErrMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PersonOutline, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Md))
                    Text(
                        text = if (isSignUpMode) "إنشاء حساب كاتب وقارئ" else "تسجيل الدخول",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                }

                Text(
                    text = "احصل على +50 نقطة عند التسجيل، واجمع النقاط عند القراءة والنشر والإعجاب والتعليق لترتقي في رتب ميراكس.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )

                if (isSignUpMode) {
                    OutlinedTextField(
                        value = penName,
                        onValueChange = { penName = it },
                        label = { Text("اسم المستخدم / اسم القلم") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        adminErrMsg = null
                    },
                    label = { Text("البريد الإلكتروني") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isHiddenAdminTrigger) {
                    // Hidden Moderator Passcode Field (invisible to normal users!)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.canvas,
                        border = BorderStroke(1.dp, colors.ribbon.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.Shield, null, tint = colors.ribbon, modifier = Modifier.size(18.dp))
                                Text("بوابة المشرفين الخاصة", style = MaterialTheme.typography.labelLarge, color = colors.ribbon)
                            }
                            OutlinedTextField(
                                value = adminPasscode,
                                onValueChange = { adminPasscode = it },
                                label = { Text("كلمة سر المشرفين") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = editorialTextFieldColors(),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (adminErrMsg != null) {
                                StatusStrip(text = adminErrMsg!!, isError = true)
                            }
                            Button(
                                onClick = {
                                    adminBusy = true
                                    adminErrMsg = null
                                    onAdminLogin(adminPasscode, email, penName) { res ->
                                        adminBusy = false
                                        res.onFailure { err ->
                                            adminErrMsg = err.message ?: "كلمة السر غير صحيحة."
                                        }.onSuccess {
                                            adminPasscode = ""
                                        }
                                    }
                                },
                                enabled = adminPasscode.isNotBlank() && !adminBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                if (adminBusy) {
                                    CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Text("دخول لوحة المشرفين", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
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
                                    res.onSuccess {
                                        authErr = false
                                        authMsg = "تم إنشاء حسابك بنجاح (+50 نقطة ترحيبية)!"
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
                        enabled = email.isNotBlank() && password.length >= 6 && !authBusy && (!isSignUpMode || penName.trim().length >= 2),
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
    }
}

@Composable
private fun DiscoverOnlineTab(
    onlineNovels: List<OnlineNovel>,
    isLoading: Boolean,
    errorMessage: String?,
    isAdmin: Boolean,
    onAdminDeleteNovel: (String) -> Unit,
    onGoToPublish: () -> Unit,
    onRefresh: () -> Unit,
    onOpenNovel: (OnlineNovel) -> Unit,
    onOpenAuthor: (authorId: String, authorName: String) -> Unit
) {
    val colors = MiraxTheme.colors
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("الكل") }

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
                        .padding(vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (onlineNovels.isEmpty()) "مكتبة ميراكس الأونلاين بانتظار أول رواية" else "لا توجد نتائج مطابقة",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = if (onlineNovels.isEmpty()) {
                            "انشر روايتك الأولى الآن من تبويب «منشوراتي» لتربح +100 نقطة وتظهر هنا لكل قرّاء التطبيق."
                        } else {
                            "جرّب تغيير التصنيف أو كلمة البحث."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    if (onlineNovels.isEmpty()) {
                        Button(
                            onClick = onGoToPublish,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(MiraxIconSize.Sm))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("انشر روايتك الأولى الآن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { novel ->
                OnlineNovelListCard(
                    novel = novel,
                    isAdmin = isAdmin,
                    onAdminDelete = { onAdminDeleteNovel(novel.id) },
                    onClick = { onOpenNovel(novel) },
                    onOpenAuthor = {
                        if (novel.authorId.isNotBlank()) onOpenAuthor(novel.authorId, novel.authorName)
                    }
                )
            }
        }
    }
}

@Composable
private fun OnlineNovelListCard(
    novel: OnlineNovel,
    isAdmin: Boolean,
    onAdminDelete: () -> Unit,
    onClick: () -> Unit,
    onOpenAuthor: () -> Unit
) {
    val colors = MiraxTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, if (isAdmin && novel.flaggedPlagiarism) colors.danger else colors.hairline),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${novel.genre}  ·  ${novel.status}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ribbon
                    )
                    if (isAdmin) {
                        IconButton(onClick = onAdminDelete, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف القصة (مشرف)", tint = colors.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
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
                    color = colors.cobalt,
                    modifier = Modifier.clickable(onClick = onOpenAuthor)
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
    isSignedIn: Boolean,
    onGoToAccount: () -> Unit,
    onOpenPublishDialog: (Novel) -> Unit,
    onUnpublish: (Novel, (Result<Unit>) -> Unit) -> Unit
) {
    val colors = MiraxTheme.colors
    var feedback by remember { mutableStateOf<String?>(null) }

    if (!isSignedIn) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "أنشئ حساب كاتب مجاني للنشر",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.inkPrimary
            )
            Text(
                text = "سجّل دخولك أو أنشئ حساباً باسم قلمك لتنشر رواياتك وفصولك مباشرة وتربح +100 نقطة على كل رواية منشورة.",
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
                Icon(Icons.Outlined.PersonOutline, null, modifier = Modifier.size(MiraxIconSize.Md))
                Spacer(modifier = Modifier.width(8.dp))
                Text("الانتقال إلى ملفي", style = MaterialTheme.typography.labelLarge)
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
                    Text(
                        text = "نشر «${novel.title}» أونلاين",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                    ) { Text("إغلاق", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            busy = true
                            message = null
                            onPublish(selectedIds, includeCover) { res ->
                                busy = false
                                res.onSuccess {
                                    isErr = false
                                    message = "تم نشر الرواية بنجاح! أُضيفت النقاط إلى رصيدك في ملفك الشخصي."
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
    isAdmin: Boolean,
    onAdminDelete: () -> Unit,
    onLoadDetails: (novelId: String, onResult: (Result<OnlineNovelDetails>) -> Unit) -> Unit,
    onPostComment: (novelId: String, body: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onLike: (novelId: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    onReport: (novelId: String, reason: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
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
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("اشتباه سرقة أدبية أو نسخ من عمل آخر") }
    var reportSent by remember { mutableStateOf(false) }

    fun reload() {
        loading = true
        onLoadDetails(novel.id) { res ->
            loading = false
            res.onSuccess { details ->
                chapters = details.chapters
                comments = details.comments
            }
        }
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
                        if (isAdmin) {
                            IconButton(onClick = onAdminDelete) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف القصة (مشرف)", tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                            }
                        } else {
                            IconButton(onClick = { showReportDialog = true }) {
                                Icon(Icons.Outlined.Flag, contentDescription = "إبلاغ عن سرقة أدبية", tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                            }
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
                        if (reportSent) {
                            StatusStrip(text = "تم إرسال بلاغك للمشرفين للمراجعة الفورية.", isError = false)
                        }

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
                                Icon(Icons.AutoMirrored.Outlined.Comment, null, tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                                Text("${comments.size} تعليقات", style = MaterialTheme.typography.labelLarge, color = colors.inkSecondary)
                            }
                        }

                        if (isSignedIn) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("اكتب رأيك في الرواية (+10 نقاط)...", color = colors.inkSecondary) },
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
                                text = "سجّل الدخول من تبويب «ملفي» لكسب النقاط وإضافة تعليقك.",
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

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("الإبلاغ عن عمل مسروق أو مخالف", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("سبب البلاغ") },
                    minLines = 2,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    onReport(novel.id, reportReason) {
                        reportSent = true
                    }
                }) { Text("إرسال البلاغ", color = colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("إلغاء", color = colors.inkSecondary) }
            }
        )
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
