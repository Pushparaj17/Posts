package com.push.dev.postmvi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.push.dev.postmvi.data.network.NetworkMonitor
import com.push.dev.postmvi.domain.usecase.GetPostsUseCase
import com.push.dev.postmvi.ui.PostsIntent
import com.push.dev.postmvi.ui.PostsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PostsViewModel(
    private val getPostsUseCase: GetPostsUseCase,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        handleIntent(PostsIntent.LoadPosts)
    }

    fun handleIntent(intent: PostsIntent) {
        when (intent) {
            is PostsIntent.LoadPosts -> loadPosts()
            is PostsIntent.RefreshPosts -> refreshPosts()
        }
    }

    /**
     * Offline-first: Loads cached data immediately, then attempts background sync.
     * The UI always shows data from cache, ensuring the app works offline.
     */
    private fun loadPosts() {
        viewModelScope.launch {
            // Combine posts data with network status for offline-first experience
            combine(
                getPostsUseCase.execute(),
                networkMonitor.isOnline
            ) { posts, isOnline ->
                // Show cached data immediately, even if offline
                val currentState = _uiState.value
                when (currentState) {
                    is PostsUiState.Loading -> {
                        // First load: show cached data immediately
                        PostsUiState.Success(
                            posts = posts,
                            isOffline = !isOnline,
                            isRefreshing = false
                        )
                    }
                    is PostsUiState.Success -> {
                        // Update existing state with new data and network status
                        PostsUiState.Success(
                            posts = posts,
                            isOffline = !isOnline,
                            isRefreshing = _isRefreshing.value
                        )
                    }
                    else -> currentState
                }
            }
                .catch { e ->
                    // Even on error, try to show cached data
                    val currentState = _uiState.value
                    if (currentState is PostsUiState.Success) {
                        // Keep showing cached data
                        _uiState.value = currentState.copy(isOffline = true)
                    } else {
                        _uiState.value = PostsUiState.Error(e.message ?: "Unknown Error")
                    }
                }
                .collect { newState ->
                    _uiState.value = newState
                }
        }

        // Attempt background sync if network is available
        viewModelScope.launch {
            if (networkMonitor.isNetworkAvailable()) {
                refreshPosts(showLoading = false)
            }
        }
    }

    /**
     * Refreshes data from network in the background.
     * If offline, silently fails and continues using cached data.
     */
    private fun refreshPosts(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) {
                _isRefreshing.value = true
                // Update state to show refreshing indicator
                val currentState = _uiState.value
                if (currentState is PostsUiState.Success) {
                    _uiState.value = currentState.copy(isRefreshing = true)
                }
            }

            try {
                getPostsUseCase.refresh()
                // Refresh successful - the Flow will automatically update with new data
            } catch (e: Exception) {
                // Refresh failed - but we don't show error since we have cached data
                // Just update the offline status
                val currentState = _uiState.value
                if (currentState is PostsUiState.Success) {
                    _uiState.value = currentState.copy(
                        isOffline = !networkMonitor.isNetworkAvailable(),
                        isRefreshing = false
                    )
                }
            } finally {
                _isRefreshing.value = false
                // Update state to remove refreshing indicator
                val currentState = _uiState.value
                if (currentState is PostsUiState.Success) {
                    _uiState.value = currentState.copy(isRefreshing = false)
                }
            }
        }
    }
}
