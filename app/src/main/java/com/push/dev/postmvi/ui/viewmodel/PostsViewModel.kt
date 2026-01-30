package com.push.dev.postmvi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.push.dev.postmvi.domain.usecase.GetPostsUseCase
import com.push.dev.postmvi.ui.PostsIntent
import com.push.dev.postmvi.ui.PostsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PostsViewModel(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    init {
        handleIntent(PostsIntent.LoadPosts)
    }

    fun handleIntent(intent: PostsIntent) {
        when (intent) {
            is PostsIntent.LoadPosts -> loadPosts()
            is PostsIntent.RefreshPosts -> refreshPosts()
        }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            getPostsUseCase.execute()
                .catch { e ->
                    _uiState.value = PostsUiState.Error(e.message ?: "Unknown Error")
                }
                .collect { posts ->
                    _uiState.value = PostsUiState.Success(posts)
                    if (posts.isEmpty()) {
                        refreshPosts()
                    }
                }
        }
    }

    private fun refreshPosts() {
        viewModelScope.launch {
            try {
                getPostsUseCase.refresh()
            } catch (e: Exception) {
                _uiState.value = PostsUiState.Error(e.message ?: "Failed to refresh")
            }
        }
    }
}
