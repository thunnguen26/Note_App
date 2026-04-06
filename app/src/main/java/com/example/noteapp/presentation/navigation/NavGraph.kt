package com.example.noteapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.noteapp.presentation.auth.AuthViewModel
import com.example.noteapp.presentation.auth.LoginScreen
import com.example.noteapp.presentation.auth.RegisterScreen
import com.example.noteapp.presentation.note_list.NoteListScreen
import com.example.noteapp.presentation.note_list.NoteListViewModel
import com.example.noteapp.presentation.note_manage.NoteManageScreen
import com.example.noteapp.presentation.note_manage.NoteManageViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    noteListViewModel: NoteListViewModel,
    noteManageViewModel: NoteManageViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController, viewModel = authViewModel)
        }
        composable(route = Screen.Register.route) {
            RegisterScreen(navController = navController, viewModel = authViewModel)
        }
        composable(route = Screen.NoteList.route) {
            NoteListScreen(
                navController = navController,
                viewModel = noteListViewModel,
                authViewModel = authViewModel
            )
        }
        composable(
            route = Screen.NoteManage.route,
            arguments = listOf(navArgument("noteId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            NoteManageScreen(
                navController = navController,
                viewModel = noteManageViewModel,
                authViewModel = authViewModel,
                noteId = noteId
            )
        }
    }
}
