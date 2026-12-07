package com.mouzamappro.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mouzamappro.core.database.entity.LocalToolDraftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalToolDraftDao {

    @Query("SELECT * FROM local_tool_drafts WHERE toolId = :toolId ORDER BY updatedAt DESC")
    fun observeByToolId(toolId: String): Flow<List<LocalToolDraftEntity>>

    @Query("SELECT * FROM local_tool_drafts WHERE draftId = :draftId LIMIT 1")
    suspend fun getByDraftId(draftId: String): LocalToolDraftEntity?

    @Query("SELECT * FROM local_tool_drafts WHERE toolId = :toolId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestByToolId(toolId: String): LocalToolDraftEntity?

    @Upsert
    suspend fun upsert(draft: LocalToolDraftEntity)

    @Query("DELETE FROM local_tool_drafts WHERE draftId = :draftId")
    suspend fun deleteByDraftId(draftId: String)

    @Query("DELETE FROM local_tool_drafts WHERE toolId = :toolId")
    suspend fun deleteByToolId(toolId: String)
}
