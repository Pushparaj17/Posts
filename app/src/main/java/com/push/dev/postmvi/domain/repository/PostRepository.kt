package com.push.dev.postmvi.domain.repository

import com.push.dev.postmvi.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getPosts(): Flow<List<Post>>
    suspend fun refreshPosts()
    suspend fun getPostById(id: Int): Post?
}
