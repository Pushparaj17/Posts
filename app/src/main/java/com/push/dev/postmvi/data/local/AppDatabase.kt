package com.push.dev.postmvi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PostEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract val postDao: PostDao

    companion object {
        const val DATABASE_NAME = "posts_db"
    }
}
