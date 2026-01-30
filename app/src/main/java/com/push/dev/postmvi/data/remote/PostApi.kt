package com.push.dev.postmvi.data.remote

import com.push.dev.postmvi.domain.model.Post
import retrofit2.http.GET

interface PostApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
