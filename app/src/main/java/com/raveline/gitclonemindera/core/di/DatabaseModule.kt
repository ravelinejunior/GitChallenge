package com.raveline.gitclonemindera.core.di

import android.content.Context
import androidx.room.Room
import com.raveline.gitclonemindera.data.local.GithubDatabase
import com.raveline.gitclonemindera.data.local.RepoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GithubDatabase =
        Room.databaseBuilder(context, GithubDatabase::class.java, GithubDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideRepoDao(database: GithubDatabase): RepoDao = database.repoDao()
}
