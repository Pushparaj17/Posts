package com.push.dev.postmvi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.push.dev.postmvi.ui.screens.PostDetailScreen
import com.push.dev.postmvi.ui.screens.PostListScreen
import com.push.dev.postmvi.ui.viewmodel.PostsViewModel

sealed class Screen(val route: String) {
    object PostList : Screen("post_list")
    object PostDetail : Screen("post_detail/{postId}") {
        fun createRoute(postId: Int) = "post_detail/$postId"
    }
}

@Composable
fun NavGraph(viewModel: PostsViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.PostList.route
    ) {
        composable(Screen.PostList.route) {
            PostListScreen(
                viewModel = viewModel,
                onPostClick = { postId ->
                    navController.navigate(Screen.PostDetail.createRoute(postId))
                }
            )
        }
        composable(
            route = Screen.PostDetail.route,
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: return@composable
            PostDetailScreen(
                postId = postId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
