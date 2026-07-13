package com.example.data.repository

import com.example.BuildConfig
import com.example.data.database.HistoryDao
import com.example.data.database.PlannerDao
import com.example.data.database.UserDao
import com.example.data.database.WorkspaceDao
import com.example.data.model.HistoryEntry
import com.example.data.model.PlannerEvent
import com.example.data.model.UserProfile
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceDocument
import com.example.data.network.Content
import com.example.data.network.GenerateContentRequest
import com.example.data.network.GenerationConfig
import com.example.data.network.ImageConfig
import com.example.data.network.Part
import com.example.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AiRepository(
    private val historyDao: HistoryDao,
    private val plannerDao: PlannerDao,
    private val userDao: UserDao,
    private val workspaceDao: WorkspaceDao
) {
    val allHistory: Flow<List<HistoryEntry>> = historyDao.getAllHistory()

    // User Profile Actions
    fun getUserProfileByEmail(email: String): Flow<UserProfile?> {
        return userDao.getUserProfileByEmail(email)
    }

    fun getAllUserProfiles(): Flow<List<UserProfile>> {
        return userDao.getAllUserProfiles()
    }

    suspend fun insertUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        userDao.insertUserProfile(profile)
    }

    suspend fun deleteUserProfile(email: String) = withContext(Dispatchers.IO) {
        userDao.deleteUserProfile(email)
    }

    // Workspace Actions
    fun getAllWorkspaces(): Flow<List<Workspace>> {
        return workspaceDao.getAllWorkspaces()
    }

    fun getWorkspaceById(id: String): Flow<Workspace?> {
        return workspaceDao.getWorkspaceById(id)
    }

    suspend fun insertWorkspace(workspace: Workspace) = withContext(Dispatchers.IO) {
        workspaceDao.insertWorkspace(workspace)
    }

    suspend fun deleteWorkspace(id: String) = withContext(Dispatchers.IO) {
        workspaceDao.deleteWorkspace(id)
    }

    fun getDocumentsByWorkspace(workspaceId: String): Flow<List<WorkspaceDocument>> {
        return workspaceDao.getDocumentsByWorkspace(workspaceId)
    }

    suspend fun insertWorkspaceDocument(document: WorkspaceDocument) = withContext(Dispatchers.IO) {
        workspaceDao.insertDocument(document)
    }

    suspend fun deleteWorkspaceDocumentById(id: Int) = withContext(Dispatchers.IO) {
        workspaceDao.deleteDocumentById(id)
    }

    fun getHistoryByFeature(featureId: String): Flow<List<HistoryEntry>> {
        return historyDao.getHistoryByFeature(featureId)
    }

    suspend fun insertHistory(entry: HistoryEntry) = withContext(Dispatchers.IO) {
        historyDao.insertHistory(entry)
    }

    suspend fun deleteHistoryById(id: Int) = withContext(Dispatchers.IO) {
        historyDao.deleteHistoryById(id)
    }

    suspend fun clearHistoryByFeature(featureId: String) = withContext(Dispatchers.IO) {
        historyDao.clearHistoryByFeature(featureId)
    }

    // Planner DAO
    fun getAllPlannerEvents(): Flow<List<PlannerEvent>> {
        return plannerDao.getAllEvents()
    }

    fun getEventsByDate(dateStr: String): Flow<List<PlannerEvent>> {
        return plannerDao.getEventsByDate(dateStr)
    }

    suspend fun insertPlannerEvent(event: PlannerEvent) = withContext(Dispatchers.IO) {
        plannerDao.insertEvent(event)
    }

    suspend fun updateEventCompletion(id: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        plannerDao.updateEventCompletion(id, isCompleted)
    }

    suspend fun deletePlannerEventById(id: Int) = withContext(Dispatchers.IO) {
        plannerDao.deleteEventById(id)
    }

    // Gemini API Call
    suspend fun generateContent(
        model: String,
        prompt: String,
        systemInstruction: String? = null,
        isImageGeneration: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key is missing. Please configure it in the AI Studio Secrets panel."
        }

        val textPart = Part(text = prompt)
        val contentsList = listOf(Content(parts = listOf(textPart)))

        val config = if (isImageGeneration) {
            GenerationConfig(
                responseModalities = listOf("IMAGE"),
                imageConfig = ImageConfig(aspectRatio = "1:1", imageSize = "1K")
            )
        } else {
            GenerationConfig(temperature = 0.7f)
        }

        val systemInst = systemInstruction?.let {
            Content(parts = listOf(Part(text = it)))
        }

        val request = GenerateContentRequest(
            contents = contentsList,
            generationConfig = config,
            systemInstruction = systemInst
        )

        try {
            val response = RetrofitClient.service.generateContent(model, apiKey, request)
            val candidate = response.candidates?.firstOrNull()
            val parts = candidate?.content?.parts

            if (isImageGeneration) {
                // Find inlineData containing base64 image data
                val inlineDataPart = parts?.firstOrNull { it.inlineData != null }
                if (inlineDataPart != null) {
                    return@withContext inlineDataPart.inlineData!!.data
                }
                // Fallback: check if we got text instead
                val textResponse = parts?.firstOrNull { it.text != null }?.text
                if (textResponse != null) {
                    return@withContext "Error: $textResponse"
                }
                return@withContext "Error: No image data returned"
            } else {
                return@withContext parts?.firstOrNull { it.text != null }?.text ?: "No text generated."
            }
        } catch (e: Exception) {
            return@withContext "Failed to generate response: ${e.localizedMessage ?: e.message}"
        }
    }
}
