package com.example.simplenotes.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.simplenotes.presentation.screens.NoteDetailScreen
import com.example.simplenotes.presentation.screens.NotesListScreen

@Composable
fun NotesAppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.NotesList.route
    ) {
        composable(route = Screen.NotesList.route) {
            NotesListScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                },
                onAddNote = {
                    navController.navigate(Screen.NoteDetail.createRoute(null))
                }
            )
        }

        composable(
            route = Screen.NoteDetail.route,
            arguments = Screen.NoteDetail.navArguments
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toLongOrNull()
            NoteDetailScreen(
                noteId = noteId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object NotesList : Screen("notes_list")
    object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Long?) = "note_detail/${noteId ?: "new"}"
        val navArguments = listOf(
            androidx.navigation.navArgument("noteId") {
                type = androidx.navigation.NavType.StringType
                nullable = true
            }
        )
    }
}