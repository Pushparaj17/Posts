package com.push.dev.postmvi.ui

import com.push.dev.postmvi.domain.model.Post

sealed class PostsUiState {
    object Loading : PostsUiState()
    data class Success(
        val posts: List<Post>,
        val isOffline: Boolean = false,
        val isRefreshing: Boolean = false
    ) : PostsUiState()
    data class Error(val message: String) : PostsUiState()
}

sealed class PostsIntent {
    object LoadPosts : PostsIntent()
    object RefreshPosts : PostsIntent()
}
