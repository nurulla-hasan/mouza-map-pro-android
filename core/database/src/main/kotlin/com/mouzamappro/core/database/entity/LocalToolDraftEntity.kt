package com.mouzamappro.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Auto-saved work-in-progress state for canvas and surveyor tools. */
@Entity(
    tableName = "local_tool_drafts",
    indices = [
        Index(value = ["toolId"]),
        Index(value = ["updatedAt"]),
    ],
)
data class LocalToolDraftEntity(
    @PrimaryKey
    val draftId: String,
    val toolId: String,
    val title: String,
    val stateJson: String,
    val updatedAt: Long,
)
