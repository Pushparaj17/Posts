package com.push.dev.postmvi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.push.dev.postmvi.domain.model.Post

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

fun PostEntity.toDomain() = Post(id, userId, title, body)
fun Post.toEntity() = PostEntity(id, userId, title, body)
