package com.push.dev.postmvi.data.repository

import android.util.Log
import com.push.dev.postmvi.data.local.PostDao
import com.push.dev.postmvi.data.local.toDomain
import com.push.dev.postmvi.data.local.toEntity
import com.push.dev.postmvi.data.network.NetworkMonitor
import com.push.dev.postmvi.data.remote.PostApi
import com.push.dev.postmvi.domain.model.Post
import com.push.dev.postmvi.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class PostRepositoryImpl(
    private val api: PostApi,
    private val dao: PostDao,
    private val networkMonitor: NetworkMonitor
) : PostRepository {

    companion object {
        private const val TAG = "PostRepositoryImpl"
    }

    /**
     * Returns local data immediately (offline-first approach).
     * Data is always available from cache, even when offline.
     */
    override fun getPosts(): Flow<List<Post>> {
        return dao.getAllPosts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Attempts to refresh data from network.
     * If offline or network fails, silently uses cached data.
     * This ensures the app always works, even without internet.
     */
    override suspend fun refreshPosts() {
        if (!networkMonitor.isNetworkAvailable()) {
            Log.d(TAG, "Network unavailable, skipping refresh. Using cached data.")
            return
        }

        try {
            val remotePosts = api.getPosts()
            dao.insertPosts(remotePosts.map { it.toEntity() })
            Log.d(TAG, "Successfully refreshed ${remotePosts.size} posts from network")
        } catch (e: IOException) {
            Log.w(TAG, "Network error during refresh, using cached data", e)
            // Don't throw - app continues with cached data
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during refresh", e)
            // Don't throw - app continues with cached data
        }
    }

    override suspend fun getPostById(id: Int): Post? {
        return dao.getPostById(id)?.toDomain()
    }
}
