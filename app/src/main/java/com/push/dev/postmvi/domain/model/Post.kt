package com.push.dev.postmvi.domain.model

data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)
