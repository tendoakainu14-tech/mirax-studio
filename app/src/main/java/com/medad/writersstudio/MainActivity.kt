package com.medad.writersstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.medad.writersstudio.data.EditorCanvasTheme
import com.medad.writersstudio.ui.StudioViewModel
import com.medad.writersstudio.ui.screens.ChapterEditorScreen
import com.medad.writersstudio.ui.screens.LibraryScreen
import com.medad.writersstudio.ui.screens.NovelWorkspaceScreen
import com.medad.writersstudio.ui.screens.OnlinePublishingScreen
import com.medad.writersstudio.ui.theme.MedadWritersStudioTheme
import com.medad.writersstudio.ui.theme.MiraxTheme

class MainActivity : ComponentActivity() {
    private var currentDarkTheme: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyImmersiveNavigationBar(useDark = currentDarkTheme)
        setContent {
            MiraxStudioRoot(activity = this)
        }
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveNavigationBar(useDark = currentDarkTheme)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveNavigationBar(useDark = currentDarkTheme)
        }
    }

    fun applyImmersiveNavigationBar(useDark: Boolean) {
        currentDarkTheme = useDark
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.isAppearanceLightStatusBars = !useDark
        controller.isAppearanceLightNavigationBars = !useDark
    }
}

@Composable
fun MiraxStudioRoot(
    activity: MainActivity,
    viewModel: StudioViewModel = viewModel()
) {
    val db by viewModel.db.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val useDark = db.settings.useDarkTheme

    MedadWritersStudioTheme(darkTheme = useDark) {
        val colors = MiraxTheme.colors
        val barColor = colors.canvas.toArgb()
        SideEffect {
            activity.enableEdgeToEdge(
                statusBarStyle = if (useDark) {
                    SystemBarStyle.dark(barColor)
                } else {
                    SystemBarStyle.light(barColor, barColor)
                },
                navigationBarStyle = if (useDark) {
                    SystemBarStyle.dark(barColor)
                } else {
                    SystemBarStyle.light(barColor, barColor)
                }
            )
            activity.applyImmersiveNavigationBar(useDark = useDark)
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.canvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.ribbon)
            }
            return@MedadWritersStudioTheme
        }

        val navController = rememberNavController()
        val context = LocalContext.current

        NavHost(
            navController = navController,
            startDestination = "library"
        ) {
            composable("library") {
                LibraryScreen(
                    db = db,
                    onOpenNovel = { novelId ->
                        navController.navigate("novel/$novelId")
                    },
                    onResumeChapter = { novelId, chapterId ->
                        navController.navigate("editor/$novelId/$chapterId")
                    },
                    onImportCover = { uri -> viewModel.importMediaImage(uri, "cover") },
                    onSaveNovel = { existingId, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D ->
                        viewModel.saveNovel(
                            existingId = existingId,
                            title = title,
                            subtitle = subtitle,
                            author = author,
                            genre = genre,
                            synopsis = synopsis,
                            status = status,
                            targetWordCount = targetWords,
                            coverImagePath = coverPath,
                            coverPresetId = presetId,
                            coverIs3D = coverIs3D
                        )
                    },
                    onDeleteNovel = { novelId -> viewModel.deleteNovel(novelId) },
                    onUpdateDailyGoal = { newGoal ->
                        viewModel.updateSettings { it.copy(dailyWordGoal = newGoal) }
                    },
                    onToggleTheme = {
                        viewModel.updateSettings { current ->
                            val nextDark = !current.useDarkTheme
                            current.copy(
                                useDarkTheme = nextDark,
                                editorThemeId = if (nextDark) EditorCanvasTheme.CARBON_INK.id else EditorCanvasTheme.ARCHIVAL_PAPER.id
                            )
                        }
                    },
                    onSaveBackupToUri = { uri, onComplete ->
                        viewModel.saveBackupToUri(uri, onComplete)
                    },
                    onDirectUploadToDrive = {
                        viewModel.uploadBackupToGoogleDrive { intent -> context.startActivity(intent) }
                    },
                    onRestoreBackupFromUri = { uri, onComplete ->
                        viewModel.restoreBackupFromUri(uri, onComplete)
                    },
                    onOpenOnlinePublishing = {
                        navController.navigate("online?tab=0")
                    },
                    onOpenOnlineProfile = {
                        navController.navigate("online?tab=2")
                    }
                )
            }

            composable(
                route = "online?tab={tab}",
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
                val onlineNovels by viewModel.onlineNovels.collectAsStateWithLifecycle()
                val onlineProfile by viewModel.onlineProfile.collectAsStateWithLifecycle()
                val onlineLoading by viewModel.onlineLoading.collectAsStateWithLifecycle()
                val onlineError by viewModel.onlineError.collectAsStateWithLifecycle()

                OnlinePublishingScreen(
                    db = db,
                    onlineNovels = onlineNovels,
                    onlineProfile = onlineProfile,
                    isLoading = onlineLoading,
                    errorMessage = onlineError,
                    initialTab = initialTab,
                    onBack = { navController.popBackStack() },
                    onRefresh = { viewModel.refreshOnlineNovels() },
                    onImportAvatar = { uri -> viewModel.importMediaImage(uri, "profile_avatar") },
                    onUpdateProfile = { bio, avatarPath, clearAvatar, bannerPath, clearBanner, onComplete ->
                        viewModel.updateMyOnlineProfile(bio, avatarPath, clearAvatar, bannerPath, clearBanner, onComplete)
                    },
                    onLoadPublicProfile = { userId, onComplete ->
                        viewModel.loadPublicProfile(userId, onComplete)
                    },
                    onSignUp = { email, password, penName, onComplete ->
                        viewModel.signUpOnline(email, password, penName, onComplete)
                    },
                    onSignIn = { email, password, onComplete ->
                        viewModel.signInOnline(email, password, onComplete)
                    },
                    onSignOut = { viewModel.signOutOnline() },
                    onPublishNovel = { novel, selectedChapterIds, includeCover, onComplete ->
                        viewModel.publishNovelOnline(novel, selectedChapterIds, includeCover, onComplete)
                    },
                    onUnpublishNovel = { novel, onComplete ->
                        viewModel.unpublishNovelOnline(novel, onComplete)
                    },
                    onLoadDetails = { novelId, onResult ->
                        viewModel.loadOnlineNovelDetails(novelId, onResult)
                    },
                    onPostComment = { novelId, body, onComplete ->
                        viewModel.postOnlineComment(novelId, body, onComplete)
                    },
                    onLikeNovel = { novelId, onComplete ->
                        viewModel.likeOnlineNovel(novelId, onComplete)
                    },
                    onReportNovel = { novelId, reason, onComplete ->
                        viewModel.reportOnlineNovel(novelId, reason, onComplete)
                    },
                    onAdminLogin = { passcode, email, penName, onComplete ->
                        viewModel.adminLogin(passcode, email, penName, onComplete)
                    },
                    onLoadAdminDashboard = { adminToken, onComplete ->
                        viewModel.loadAdminDashboard(adminToken, onComplete)
                    },
                    onAdminDeleteNovel = { adminToken, novelId, onComplete ->
                        viewModel.adminDeleteNovel(adminToken, novelId, onComplete)
                    },
                    onAdminDismissAlert = { adminToken, alertId, onComplete ->
                        viewModel.adminDismissAlert(adminToken, alertId, onComplete)
                    }
                )
            }

            composable(
                route = "novel/{novelId}",
                arguments = listOf(navArgument("novelId") { type = NavType.StringType })
            ) { backStackEntry ->
                val novelId = backStackEntry.arguments?.getString("novelId") ?: return@composable
                val novel = db.novels.firstOrNull { it.id == novelId }
                if (novel == null) {
                    navController.popBackStack()
                    return@composable
                }

                NovelWorkspaceScreen(
                    novel = novel,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { chapterId ->
                        navController.navigate("editor/$novelId/$chapterId")
                    },
                    onAddChapter = { title, summary ->
                        val newId = viewModel.addChapter(novelId, title, summary)
                        if (newId.isNotEmpty()) {
                            navController.navigate("editor/$novelId/$newId")
                        }
                    },
                    onMoveChapter = { chapterId, moveUp ->
                        viewModel.moveChapter(novelId, chapterId, moveUp)
                    },
                    onDeleteChapter = { chapterId ->
                        viewModel.deleteChapter(novelId, chapterId)
                    },
                    onImportMedia = { uri, prefix -> viewModel.importMediaImage(uri, prefix) },
                    onUpdateNovel = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D ->
                        viewModel.saveNovel(
                            existingId = novelId,
                            title = title,
                            subtitle = subtitle,
                            author = author,
                            genre = genre,
                            synopsis = synopsis,
                            status = status,
                            targetWordCount = targetWords,
                            coverImagePath = coverPath,
                            coverPresetId = presetId,
                            coverIs3D = coverIs3D
                        )
                    },
                    onSetWorldMapPath = { path ->
                        viewModel.setWorldMapImage(novelId, path)
                    },
                    onSaveWorldMapPin = { existingId, title, note, category, x, y ->
                        viewModel.saveWorldMapPin(novelId, existingId, title, note, category, x, y)
                    },
                    onDeleteWorldMapPin = { pinId ->
                        viewModel.deleteWorldMapPin(novelId, pinId)
                    },
                    onExportPdf = {
                        viewModel.exportNovelAsPdf(novel) { intent -> context.startActivity(intent) }
                    },
                    onExportText = {
                        viewModel.exportNovelAsText(novel) { intent -> context.startActivity(intent) }
                    },
                    onSaveCharacter = { existingId, name, role, appearance, motivation, relationships, notes, avatarPath, magicSystem, powerAffinity, powerRank, powerLevel, signatureAbilities, powerWeakness ->
                        viewModel.saveCharacter(
                            novelId,
                            existingId,
                            name,
                            role,
                            appearance,
                            motivation,
                            relationships,
                            notes,
                            avatarPath,
                            magicSystem,
                            powerAffinity,
                            powerRank,
                            powerLevel,
                            signatureAbilities,
                            powerWeakness
                        )
                    },
                    onDeleteCharacter = { charId ->
                        viewModel.deleteCharacter(novelId, charId)
                    },
                    onSaveChemistry = { existingId, charAId, charBId, bondType, harmonyScore, dynamicNote ->
                        viewModel.saveCharacterChemistry(
                            novelId, existingId, charAId, charBId, bondType, harmonyScore, dynamicNote
                        )
                    },
                    onDeleteChemistry = { chemistryId ->
                        viewModel.deleteCharacterChemistry(novelId, chemistryId)
                    },
                    onSaveWorldEntry = { existingId, title, category, description, imagePath ->
                        viewModel.saveWorldEntry(novelId, existingId, title, category, description, imagePath)
                    },
                    onDeleteWorldEntry = { entryId ->
                        viewModel.deleteWorldEntry(novelId, entryId)
                    },
                    onSavePlotNote = { existingId, title, stage, timelineLabel, details, imagePath, tension, resolved ->
                        viewModel.savePlotNote(novelId, existingId, title, stage, timelineLabel, details, imagePath, tension, resolved)
                    },
                    onMovePlotNote = { noteId, moveUp ->
                        viewModel.movePlotNote(novelId, noteId, moveUp)
                    },
                    onTogglePlotResolved = { noteId ->
                        viewModel.togglePlotResolved(novelId, noteId)
                    },
                    onDeletePlotNote = { noteId ->
                        viewModel.deletePlotNote(novelId, noteId)
                    }
                )
            }

            composable(
                route = "editor/{novelId}/{chapterId}",
                arguments = listOf(
                    navArgument("novelId") { type = NavType.StringType },
                    navArgument("chapterId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val novelId = backStackEntry.arguments?.getString("novelId") ?: return@composable
                val chapterId = backStackEntry.arguments?.getString("chapterId") ?: return@composable
                val novel = db.novels.firstOrNull { it.id == novelId }
                val chapter = novel?.chapters?.firstOrNull { it.id == chapterId }
                if (novel == null || chapter == null) {
                    navController.popBackStack()
                    return@composable
                }

                ChapterEditorScreen(
                    novel = novel,
                    chapter = chapter,
                    settings = db.settings,
                    onUpdateSettings = { transform -> viewModel.updateSettings(transform) },
                    onBack = { navController.popBackStack() },
                    onSaveChapter = { title, summary, content, status ->
                        viewModel.updateChapter(novelId, chapterId, title, summary, content, status)
                    }
                )
            }
        }
    }
}
