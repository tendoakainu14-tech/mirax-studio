package com.medad.writersstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.medad.writersstudio.ui.StudioViewModel
import com.medad.writersstudio.ui.screens.ChapterEditorScreen
import com.medad.writersstudio.ui.screens.LibraryScreen
import com.medad.writersstudio.ui.screens.NovelWorkspaceScreen
import com.medad.writersstudio.ui.theme.GoldAccent
import com.medad.writersstudio.ui.theme.MedadWritersStudioTheme
import com.medad.writersstudio.ui.theme.ObsidianBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedadWritersStudioTheme {
                MiraxStudioApp()
            }
        }
    }
}

@Composable
fun MiraxStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val db by viewModel.db.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GoldAccent)
        }
        return
    }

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
                onImportCover = { uri -> viewModel.importCoverImage(uri) },
                onSaveNovel = { existingId, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId ->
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
                        coverPresetId = presetId
                    )
                },
                onDeleteNovel = { novelId -> viewModel.deleteNovel(novelId) },
                onUpdateDailyGoal = { newGoal ->
                    viewModel.updateSettings { it.copy(dailyWordGoal = newGoal) }
                },
                onExportBackup = {
                    viewModel.exportStudioBackup { intent -> context.startActivity(intent) }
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
                onImportCover = { uri -> viewModel.importCoverImage(uri) },
                onImportAvatar = { uri -> viewModel.importAvatarImage(uri) },
                onUpdateNovel = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId ->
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
                        coverPresetId = presetId
                    )
                },
                onExportPdf = {
                    viewModel.exportNovelAsPdf(novel) { intent -> context.startActivity(intent) }
                },
                onExportText = {
                    viewModel.exportNovelAsText(novel) { intent -> context.startActivity(intent) }
                },
                onSaveCharacter = { existingId, name, role, appearance, motivation, relationships, notes, avatarPath ->
                    viewModel.saveCharacter(
                        novelId, existingId, name, role, appearance, motivation, relationships, notes, avatarPath
                    )
                },
                onDeleteCharacter = { charId ->
                    viewModel.deleteCharacter(novelId, charId)
                },
                onSaveWorldEntry = { existingId, title, category, description ->
                    viewModel.saveWorldEntry(novelId, existingId, title, category, description)
                },
                onDeleteWorldEntry = { entryId ->
                    viewModel.deleteWorldEntry(novelId, entryId)
                },
                onSavePlotNote = { existingId, title, stage, details, resolved ->
                    viewModel.savePlotNote(novelId, existingId, title, stage, details, resolved)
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
