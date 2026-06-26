package com.raveline.gitclonemindera.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.raveline.gitclonemindera.data.local.entity.RepoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepoDao {

    @Query("SELECT * FROM repositories ORDER BY stars DESC")
    fun observeAll(): Flow<List<RepoEntity>>

    @Query("SELECT * FROM repositories WHERE id = :id")
    fun observeById(id: Long): Flow<RepoEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(repos: List<RepoEntity>)

    @Query("DELETE FROM repositories")
    suspend fun clear()


    @Transaction
    suspend fun replaceAll(repos: List<RepoEntity>) {
        clear()
        upsertAll(repos)
    }
}
