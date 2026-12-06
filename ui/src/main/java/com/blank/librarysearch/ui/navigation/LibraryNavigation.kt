package com.blank.librarysearch.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.blank.librarysearch.ui.detail.BookDetailScreen
import com.blank.librarysearch.ui.search.SearchScreen
import com.blank.librarysearch.ui.search.SearchUiState
import com.blank.librarysearch.ui.search.SearchViewModel
import org.koin.androidx.compose.koinViewModel

sealed class Screen(val route: String) {
    data object Search : Screen("search")
    data object Detail : Screen("detail")
}

@Composable
fun LibraryNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: SearchViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Screen.Search.route,
        modifier = modifier
    ) {
        composable(Screen.Search.route) {
            SearchScreen(
                uiState = uiState,
                onQueryChanged = viewModel::onQueryChanged,
                onBookClick = { book ->
                    viewModel.selectBook(book)
                    navController.navigate(Screen.Detail.route)
                },
                onRetry = viewModel::retry
            )
        }

        composable(Screen.Detail.route) {
            val selectedBook = (uiState as? SearchUiState.Success)?.selectedBook
            BookDetailScreen(
                book = selectedBook,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
