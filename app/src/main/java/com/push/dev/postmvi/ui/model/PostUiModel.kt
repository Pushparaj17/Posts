package com.push.dev.postmvi.ui.model

import com.push.dev.postmvi.domain.model.Post

data class PostUiModel(
    val id: Int,
    val title: String,
    val body: String
)

fun Post.toUiModel() = PostUiModel(id, title, body)
