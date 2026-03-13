package com.example.languagelearner.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.languagelearner.LocalAppRepository

enum class AppScreen(val route: String, val label: String) {
    Flashcards("flashcards", "Карточки"),
    Phrases("phrases", "Фразы"),
    Grammar("grammar", "Грамматика"),
    Profile("profile", "Профиль"),
}

@Composable
fun RootApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(LocalAppRepository.current))
    val authState by authViewModel.state.collectAsState()

    if (authState.isLoggedIn) {
        AppNav()
    } else {
        AuthScreen(vm = authViewModel)
    }
}

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val screens = listOf(
        AppScreen.Flashcards,
        AppScreen.Phrases,
        AppScreen.Grammar,
        AppScreen.Profile,
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            when (screen) {
                                AppScreen.Flashcards -> Icon(Icons.Default.Translate, contentDescription = null)
                                AppScreen.Phrases -> Icon(Icons.Default.Book, contentDescription = null)
                                AppScreen.Grammar -> Icon(Icons.Default.Description, contentDescription = null)
                                AppScreen.Profile -> Icon(Icons.Default.Person, contentDescription = null)
                            }
                        },
                        label = { Text(screen.label) },
                        selected = currentDestination.isRouteInHierarchy(screen.route),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Flashcards.route,
            modifier = androidx.compose.ui.Modifier.padding(paddingValues),
        ) {
            composable(AppScreen.Flashcards.route) { FlashcardsScreen() }
            composable(AppScreen.Phrases.route) { PhrasesScreen() }
            composable(AppScreen.Grammar.route) { GrammarScreen() }
            composable(AppScreen.Profile.route) { ProfileScreen() }
        }
    }
}

private fun NavDestination?.isRouteInHierarchy(route: String): Boolean {
    return this?.hierarchy?.any { it.route == route } == true
}

