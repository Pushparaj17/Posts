package com.push.dev.postmvi.domain.usecase

import com.push.dev.postmvi.domain.model.Post
import com.push.dev.postmvi.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow

class GetPostsUseCase(private val repository: PostRepository) {
    fun execute(): Flow<List<Post>> = repository.getPosts()
    suspend fun refresh() = repository.refreshPosts()
}
