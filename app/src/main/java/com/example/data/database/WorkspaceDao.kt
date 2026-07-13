package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceDocument
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspaces")
    fun getAllWorkspaces(): Flow<List<Workspace>>

    @Query("SELECT * FROM workspaces WHERE id = :id")
    fun getWorkspaceById(id: String): Flow<Workspace?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspace(workspace: Workspace): Long

    @Query("DELETE FROM workspaces WHERE id = :id")
    suspend fun deleteWorkspace(id: String)

    // Workspace Documents
    @Query("SELECT * FROM workspace_documents WHERE workspaceId = :workspaceId ORDER BY timestamp DESC")
    fun getDocumentsByWorkspace(workspaceId: String): Flow<List<WorkspaceDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: WorkspaceDocument): Long

    @Query("DELETE FROM workspace_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Int)
}
