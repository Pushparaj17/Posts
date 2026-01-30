package com.push.dev.postmvi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.push.dev.postmvi.ui.PostsUiState
import com.push.dev.postmvi.ui.viewmodel.PostsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int,
    viewModel: PostsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Post Detail") }) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            when (val state = uiState) {
                is PostsUiState.Success -> {
                    val post = state.posts.find { it.id == postId }
                    if (post != null) {
                        Column {
                            Text(text = post.title, style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = post.body, style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        Text("Post not found")
                    }
                }
                is PostsUiState.Loading -> CircularProgressIndicator()
                is PostsUiState.Error -> Text("Error: ${state.message}")
            }
        }
    }
}
