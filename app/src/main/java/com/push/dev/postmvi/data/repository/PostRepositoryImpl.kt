package com.push.dev.postmvi.data.repository

import com.push.dev.postmvi.data.local.PostDao
import com.push.dev.postmvi.data.local.toDomain
import com.push.dev.postmvi.data.local.toEntity
import com.push.dev.postmvi.data.remote.PostApi
import com.push.dev.postmvi.domain.model.Post
import com.push.dev.postmvi.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PostRepositoryImpl(
    private val api: PostApi,
    private val dao: PostDao
) : PostRepository {

    override fun getPosts(): Flow<List<Post>> {
        return dao.getAllPosts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshPosts() {
        val remotePosts = api.getPosts()
        dao.insertPosts(remotePosts.map { it.toEntity() })
    }

    override suspend fun getPostById(id: Int): Post? {
        return dao.getPostById(id)?.toDomain()
    }
}
