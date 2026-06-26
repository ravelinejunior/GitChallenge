package com.raveline.gitclonemindera.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.raveline.gitclonemindera.data.local.entity.RepoEntity

@Database(
    entities = [RepoEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class GithubDatabase : RoomDatabase() {
    abstract fun repoDao(): RepoDao

    companion object {
        const val NAME = "github_explorer.db"
    }
}
