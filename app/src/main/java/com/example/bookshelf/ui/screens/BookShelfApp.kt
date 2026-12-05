package com.example.bookshelf.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bookshelf.viewmodel.AppViewModelProvider
import com.example.bookshelf.viewmodel.LibraryViewModel
import com.example.bookshelf.viewmodel.SearchViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val ROUTE_SEARCH = "Find_books"
private const val ROUTE_LIBRARY = "Saved_books"

@Composable
fun BookshelfNav() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == ROUTE_SEARCH,
                    onClick = { navigateToTab(navController, ROUTE_SEARCH) },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Search Books") }
                )
                NavigationBarItem(
                    selected = currentRoute == ROUTE_LIBRARY,
                    onClick = { navigateToTab(navController, ROUTE_LIBRARY) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text("Library") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_SEARCH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_SEARCH) {
                val viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val uiState by viewModel.uiState.collectAsState()
                val savedIds by viewModel.savedBookIds.collectAsState()

                SearchScreen(
                    uiState = uiState,
                    savedIds = savedIds,
                    onSearch = { viewModel.search(it) },
                    onRetry = { viewModel.retry() },
                    onSave = { viewModel.saveBook(it) }
                )
            }
            composable(ROUTE_LIBRARY) {
                val viewModel: LibraryViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val books by viewModel.books.collectAsState()

                LibraryScreen(
                    books = books,
                    onToggleCompleted = { id, completed -> viewModel.updateCompletedStatus(id, completed) },
                    onDelete = { id -> viewModel.removeBook(id) }
                )
            }
        }
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}