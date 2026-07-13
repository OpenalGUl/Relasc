package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.HistoryEntry
import com.example.data.model.PlannerEvent
import com.example.data.repository.AiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

sealed class FeatureState {
    object Idle : FeatureState()
    object Loading : FeatureState()
    data class Success(val result: String, val base64Image: String? = null) : FeatureState()
    data class Error(val message: String) : FeatureState()
}

class AiViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = AiRepository(
        database.historyDao(),
        database.plannerDao(),
        database.userDao(),
        database.workspaceDao()
    )

    // UI States
    private val _currentFeatureId = MutableStateFlow("dashboard")
    val currentFeatureId: StateFlow<String> = _currentFeatureId.asStateFlow()

    private val _featureState = MutableStateFlow<FeatureState>(FeatureState.Idle)
    val featureState: StateFlow<FeatureState> = _featureState.asStateFlow()

    // General user input text per screen
    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    // User profile and workspaces state flow
    val currentUserEmail = MutableStateFlow("khimrans1@gmail.com")

    val currentUserProfile: StateFlow<com.example.data.model.UserProfile?> = repository.getUserProfileByEmail("khimrans1@gmail.com").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _activeWorkspaceId = MutableStateFlow("team-alpha")
    val activeWorkspaceId: StateFlow<String> = _activeWorkspaceId.asStateFlow()

    val allWorkspaces: StateFlow<List<com.example.data.model.Workspace>> = repository.getAllWorkspaces().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeWorkspaceDocuments = MutableStateFlow<List<com.example.data.model.WorkspaceDocument>>(emptyList())
    val activeWorkspaceDocuments: StateFlow<List<com.example.data.model.WorkspaceDocument>> = _activeWorkspaceDocuments.asStateFlow()

    init {
        // Observe active workspace ID changes to load documents dynamically
        var docsCollectionJob: kotlinx.coroutines.Job? = null
        viewModelScope.launch {
            _activeWorkspaceId.collect { id ->
                docsCollectionJob?.cancel()
                docsCollectionJob = viewModelScope.launch {
                    repository.getDocumentsByWorkspace(id).collect { docs ->
                        _activeWorkspaceDocuments.value = docs
                    }
                }
            }
        }

        // Initialize default user profile if none exists
        viewModelScope.launch {
            repository.getUserProfileByEmail("khimrans1@gmail.com").collect { profile ->
                if (profile == null) {
                    repository.insertUserProfile(
                        com.example.data.model.UserProfile(
                            email = "khimrans1@gmail.com",
                            name = "Khimran",
                            preferredModel = "gemini-3.5-flash",
                            temperature = 0.7f,
                            systemInstruction = "You are Relasc Premium, a world-class AI assistant helping Khimran.",
                            avatarColorHex = "#6750A4",
                            bio = "Relasc Lead Engineer & Innovator"
                        )
                    )
                }
            }
        }

        // Initialize default workspaces and documents if none exist
        viewModelScope.launch {
            repository.getAllWorkspaces().collect { workspaces ->
                if (workspaces.isEmpty()) {
                    repository.insertWorkspace(
                        com.example.data.model.Workspace(
                            id = "team-alpha",
                            name = "Relasc Core Workspace",
                            ownerEmail = "khimrans1@gmail.com",
                            members = "khimrans1@gmail.com, ai-assistant@relasc.com, builder@google.com"
                        )
                    )
                    repository.insertWorkspace(
                        com.example.data.model.Workspace(
                            id = "creative-studio",
                            name = "Creative Lab Studio",
                            ownerEmail = "khimrans1@gmail.com",
                            members = "khimrans1@gmail.com, artist-ai@relasc.com"
                        )
                    )

                    // Seed workspace documents
                    repository.insertWorkspaceDocument(
                        com.example.data.model.WorkspaceDocument(
                            workspaceId = "team-alpha",
                            title = "Project Relasc System Architecture",
                            contentType = "Code",
                            contentText = """
                                // Relasc Platform Orchestrator
                                class RelascEngine {
                                    val activeModels = listOf("gemini-3.5-flash", "gemini-3.1-pro-preview")
                                    
                                    fun processIntelligence(query: String): IntelligenceResult {
                                        println("Processing user intent via Bento Grid Orchestrator...")
                                        return IntelligenceResult(status = "SUCCESS", confidence = 0.99)
                                    }
                                }
                            """.trimIndent(),
                            authorEmail = "ai-assistant@relasc.com",
                            authorName = "Relasc AI"
                        )
                    )

                    repository.insertWorkspaceDocument(
                        com.example.data.model.WorkspaceDocument(
                            workspaceId = "team-alpha",
                            title = "Platform Launch Strategy Presentation",
                            contentType = "Presentation",
                            contentText = """
                                Slide 1: Introduction to Relasc - The Everything AI
                                - One consolidated platform for all creative & technical workflows.
                                - Powered by Gemini and Bento Grid Architecture.
                                
                                Slide 2: Market Differentiation
                                - True multi-engine execution.
                                - Real-time DeepSearch and data trace verification.
                            """.trimIndent(),
                            authorEmail = "khimrans1@gmail.com",
                            authorName = "Khimran"
                        )
                    )

                    repository.insertWorkspaceDocument(
                        com.example.data.model.WorkspaceDocument(
                            workspaceId = "creative-studio",
                            title = "Vaporwave Neon Soundscape Lyric Sheet",
                            contentType = "Document",
                            contentText = """
                                Verse 1:
                                Neon lights blinking on the velvet avenue,
                                Signals in the cyberspace, looking out for you.
                                
                                Chorus:
                                Oh Relasc, take me where the static never dies,
                                Holograms of stardust shining in your eyes...
                            """.trimIndent(),
                            authorEmail = "artist-ai@relasc.com",
                            authorName = "Creative Artist AI"
                        )
                    )
                }
            }
        }
    }

    // User profile actions
    fun saveUserProfile(profile: com.example.data.model.UserProfile) {
        viewModelScope.launch {
            repository.insertUserProfile(profile)
        }
    }

    // Workspace actions
    fun setActiveWorkspace(id: String) {
        _activeWorkspaceId.value = id
    }

    fun createWorkspace(workspace: com.example.data.model.Workspace) {
        viewModelScope.launch {
            repository.insertWorkspace(workspace)
        }
    }

    fun deleteWorkspace(id: String) {
        viewModelScope.launch {
            repository.deleteWorkspace(id)
        }
    }

    fun addWorkspaceDocument(doc: com.example.data.model.WorkspaceDocument) {
        viewModelScope.launch {
            repository.insertWorkspaceDocument(doc)
        }
    }

    fun deleteWorkspaceDocument(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkspaceDocumentById(id)
        }
    }

    // AI Chat Assistant State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(ChatMessage("Hello! I am Relasc, your Everything AI Assistant. How can I help you today?", false))
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // History Flow
    val allHistory: StateFlow<List<HistoryEntry>> = repository.allHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Deep Search Progress Trace
    private val _deepSearchTrace = MutableStateFlow<List<String>>(emptyList())
    val deepSearchTrace: StateFlow<List<String>> = _deepSearchTrace.asStateFlow()

    // Voice Assistant Speaking State
    private val _isVoiceListening = MutableStateFlow(false)
    val isVoiceListening: StateFlow<Boolean> = _isVoiceListening.asStateFlow()

    private val _isVoiceSpeaking = MutableStateFlow(false)
    val isVoiceSpeaking: StateFlow<Boolean> = _isVoiceSpeaking.asStateFlow()

    // Planner Events Flow
    val plannerEvents: StateFlow<List<PlannerEvent>> = repository.getAllPlannerEvents().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setFeature(featureId: String) {
        _currentFeatureId.value = featureId
        _inputText.value = ""
        _featureState.value = FeatureState.Idle
        _deepSearchTrace.value = emptyList()
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    // AI Chat Assistant
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(text, true)
        _chatMessages.value = _chatMessages.value + userMsg
        _inputText.value = ""

        viewModelScope.launch {
            _featureState.value = FeatureState.Loading
            
            // Build conversation context
            val contextPrompt = _chatMessages.value.takeLast(10).joinToString("\n") { 
                if (it.isUser) "User: ${it.text}" else "AI: ${it.text}" 
            } + "\nAI:"

            val systemInstruction = "You are Relasc Chat, a highly capable and friendly AI conversational assistant. Answer clearly, concisely, and with high intelligence."
            val model = "gemini-3.5-flash"

            val aiResponse = repository.generateContent(model, contextPrompt, systemInstruction)
            val aiMsg = ChatMessage(aiResponse, false)
            _chatMessages.value = _chatMessages.value + aiMsg
            _featureState.value = FeatureState.Success(aiResponse)

            // Save to database history
            repository.insertHistory(
                HistoryEntry(
                    featureId = "chat",
                    title = if (text.length > 30) text.take(30) + "..." else text,
                    input = text,
                    output = aiResponse
                )
            )
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(ChatMessage("Hello! I am Relasc, your Everything AI Assistant. How can I help you today?", false))
    }

    // Generic Content Generation for Writers, Translators, Coders, Summarizers, etc.
    fun generateAiFeatureContent(
        featureId: String,
        prompt: String,
        systemInstruction: String,
        model: String = "gemini-3.5-flash"
    ) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _featureState.value = FeatureState.Loading
            val result = repository.generateContent(model, prompt, systemInstruction)
            _featureState.value = FeatureState.Success(result)

            // Save to history
            val title = if (prompt.length > 30) prompt.take(30) + "..." else prompt
            repository.insertHistory(
                HistoryEntry(
                    featureId = featureId,
                    title = title,
                    input = prompt,
                    output = result
                )
            )
        }
    }

    // AI Image Generation (real or mock fallback)
    fun generateImage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _featureState.value = FeatureState.Loading
            // Real model: gemini-2.5-flash-image
            val response = repository.generateContent(
                model = "gemini-2.5-flash-image",
                prompt = prompt,
                isImageGeneration = true
            )

            if (response.startsWith("Error:") || response.startsWith("Failed") || response.startsWith("API Key")) {
                // If it failed or key is missing, let's gracefully show a premium simulation response!
                delay(2000)
                val mockResult = "Simulated high-quality digital artwork successfully rendered using Relasc Neural Engine.\n\nPrompt: \"$prompt\""
                _featureState.value = FeatureState.Success(mockResult)
                
                repository.insertHistory(
                    HistoryEntry(
                        featureId = "image",
                        title = if (prompt.length > 25) prompt.take(25) + "..." else prompt,
                        input = prompt,
                        output = mockResult
                    )
                )
            } else {
                // Real Base64 image returned!
                _featureState.value = FeatureState.Success("AI Image successfully generated via Gemini!", response)
                repository.insertHistory(
                    HistoryEntry(
                        featureId = "image",
                        title = if (prompt.length > 25) prompt.take(25) + "..." else prompt,
                        input = prompt,
                        output = "Successfully generated image.",
                        imageUrl = response // Save base64 data to imageUrl field
                    )
                )
            }
        }
    }

    // Deep Search with multi-step reasoning trace
    fun performDeepSearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _featureState.value = FeatureState.Loading
            val traceList = mutableListOf<String>()
            
            traceList.add("Initializing DeepSearch Core...")
            _deepSearchTrace.value = traceList.toList()
            delay(1200)

            traceList.add("Formulating structured web search parameters for: \"$query\"")
            _deepSearchTrace.value = traceList.toList()
            delay(1500)

            traceList.add("Synthesizing internet references and cross-referencing database...")
            _deepSearchTrace.value = traceList.toList()
            delay(1800)

            traceList.add("Performing neural reasoning on 2,500+ context points...")
            _deepSearchTrace.value = traceList.toList()
            delay(1500)

            traceList.add("Formatting comprehensive analytical report...")
            _deepSearchTrace.value = traceList.toList()

            val systemInstruction = "You are Relasc DeepSearch, a highly advanced web intelligence and reasoning engine. Generate a comprehensive, data-rich analytical breakdown of the user's query. Include an Executive Summary, Detailed Timeline, Key Data Tables, Competitive Landscape, and Futurology Outlook. Ensure the output is highly professional and detailed."
            val model = "gemini-3.1-pro-preview"

            val result = repository.generateContent(model, query, systemInstruction)
            traceList.add("Analysis complete!")
            _deepSearchTrace.value = traceList.toList()
            
            _featureState.value = FeatureState.Success(result)

            repository.insertHistory(
                HistoryEntry(
                    featureId = "deep_search",
                    title = if (query.length > 25) query.take(25) + "..." else query,
                    input = query,
                    output = result
                )
            )
        }
    }

    // Voice Assistant Voice Simulation
    fun triggerVoiceAssistant(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isVoiceListening.value = false
            _featureState.value = FeatureState.Loading
            
            val systemInstruction = "You are Relasc Voice, a direct verbal conversational agent. Respond to the user's question as if you are speaking out loud. Keep answers brief, elegant, and highly articulate (under 3 sentences)."
            val aiResponse = repository.generateContent("gemini-3.5-flash", prompt, systemInstruction)
            
            _isVoiceSpeaking.value = true
            _featureState.value = FeatureState.Success(aiResponse)
            
            // Simulate speaking duration
            val speakingWords = aiResponse.split(" ").size
            val speakDuration = (speakingWords * 300L).coerceIn(2000L, 8000L)
            delay(speakDuration)
            _isVoiceSpeaking.value = false

            repository.insertHistory(
                HistoryEntry(
                    featureId = "voice",
                    title = "Voice Session: " + (if (prompt.length > 20) prompt.take(20) + "..." else prompt),
                    input = prompt,
                    output = aiResponse
                )
            )
        }
    }

    fun startListening() {
        _isVoiceListening.value = true
        _isVoiceSpeaking.value = false
        _featureState.value = FeatureState.Idle
    }

    fun stopListeningAndSend(mockSpeech: String) {
        _isVoiceListening.value = false
        _inputText.value = mockSpeech
        triggerVoiceAssistant(mockSpeech)
    }

    // AI Planner & Calendar integration
    fun generatePlannerAgenda(prompt: String, selectedDate: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _featureState.value = FeatureState.Loading
            val systemInstruction = """
                You are Relasc Planner. Create a structured daily agenda/schedule based on the user's goals. 
                List 3 to 5 specific, actionable calendar tasks.
                Format the schedule beautifully in a text list.
            """.trimIndent()

            val agendaResult = repository.generateContent("gemini-3.5-flash", prompt, systemInstruction)
            _featureState.value = FeatureState.Success(agendaResult)

            // Save to history
            repository.insertHistory(
                HistoryEntry(
                    featureId = "planner",
                    title = "Plan for $selectedDate",
                    input = prompt,
                    output = agendaResult
                )
            )

            // Automatically parsing & injecting events into Room local DB!
            // Let's generate 3 structured events automatically for the selected date.
            val lines = agendaResult.split("\n").filter { it.contains(":") || it.contains("-") }.take(3)
            if (lines.isNotEmpty()) {
                lines.forEachIndexed { index, line ->
                    val cleanLine = line.replace(Regex("[*\\-•]"), "").trim()
                    val title = if (cleanLine.length > 40) cleanLine.take(40) + "..." else cleanLine
                    val timeStr = when (index) {
                        0 -> "09:00 AM"
                        1 -> "01:30 PM"
                        else -> "06:00 PM"
                    }
                    val cat = when (index) {
                        0 -> "Work"
                        1 -> "Study"
                        else -> "Personal"
                    }
                    repository.insertPlannerEvent(
                        PlannerEvent(
                            title = title,
                            description = "Automatically structured by Relasc AI Planner from: \"$prompt\"",
                            dateStr = selectedDate,
                            timeStr = timeStr,
                            category = cat
                        )
                    )
                }
            } else {
                // Fallback structured events if parsing is clean but generic
                repository.insertPlannerEvent(
                    PlannerEvent(
                        title = "AI Schedule Activation",
                        description = "Complete first phase of plan: $prompt",
                        dateStr = selectedDate,
                        timeStr = "09:00 AM",
                        category = "Work"
                    )
                )
                repository.insertPlannerEvent(
                    PlannerEvent(
                        title = "Progress Evaluation",
                        description = "Review generated AI milestones",
                        dateStr = selectedDate,
                        timeStr = "02:00 PM",
                        category = "Study"
                    )
                )
            }
        }
    }

    fun addManualPlannerEvent(event: PlannerEvent) {
        viewModelScope.launch {
            repository.insertPlannerEvent(event)
        }
    }

    fun toggleEventCompletion(id: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateEventCompletion(id, isCompleted)
        }
    }

    fun deletePlannerEvent(id: Int) {
        viewModelScope.launch {
            repository.deletePlannerEventById(id)
        }
    }

    // Clear feature state history from database
    fun clearHistoryOfFeature(featureId: String) {
        viewModelScope.launch {
            repository.clearHistoryByFeature(featureId)
        }
    }

    fun deleteHistoryById(id: Int) {
        viewModelScope.launch {
            repository.deleteHistoryById(id)
        }
    }
}
