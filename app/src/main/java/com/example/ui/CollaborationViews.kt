package com.example.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceDocument
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiViewModel
import com.example.ui.viewmodel.FeatureState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CollaborationViews(viewModel: AiViewModel) {
    val activeWorkspaceId by viewModel.activeWorkspaceId.collectAsStateWithLifecycle()
    val workspaces by viewModel.allWorkspaces.collectAsStateWithLifecycle()
    val documents by viewModel.activeWorkspaceDocuments.collectAsStateWithLifecycle()
    val profileState by viewModel.currentUserProfile.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Dialog state controllers
    var showCreateWorkspaceDialog by remember { mutableStateOf(false) }
    var showContributeDocDialog by remember { mutableStateOf(false) }
    var selectedDocumentForDetail by remember { mutableStateOf<WorkspaceDocument?>(null) }

    // Dialog inputs
    var newWsName by remember { mutableStateOf("") }
    var newWsId by remember { mutableStateOf("") }
    var newWsMembers by remember { mutableStateOf("") }

    var newDocTitle by remember { mutableStateOf("") }
    var newDocType by remember { mutableStateOf("Document") } // Document, Presentation, Code
    var newDocContent by remember { mutableStateOf("") }
    var newDocPrompt by remember { mutableStateOf("") }
    var isGeneratingDocAi by remember { mutableStateOf(false) }

    // Find current active workspace
    val currentWorkspace = workspaces.find { it.id == activeWorkspaceId } ?: workspaces.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Workspace Switcher Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Workspace Core Orchestrator",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpacePrimary,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = currentWorkspace?.name ?: "Relasc Shared Workspace",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = { showCreateWorkspaceDialog = true },
                        modifier = Modifier.background(SpacePrimary.copy(alpha = 0.12f), CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add workspace", tint = SpacePrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable workspace row chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    workspaces.forEach { ws ->
                        val isActive = ws.id == activeWorkspaceId
                        val bg = if (isActive) SpacePrimary else SpaceSurface
                        val textColor = if (isActive) Color.White else TextSecondary
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { viewModel.setActiveWorkspace(ws.id) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Default.FolderOpen else Icons.Default.Folder,
                                    contentDescription = "Workspace folder",
                                    tint = textColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = ws.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Workspace Information (Bento-Grid cell layout)
        currentWorkspace?.let { ws ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BentoDeepSearchBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Workspace Members (${ws.members.split(",").size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoDeepSearchText
                        )
                        Text(
                            text = "Owner: ${ws.ownerEmail.substringBefore("@")}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoDeepSearchText.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Flow of Member circular tags
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ws.members.split(",").forEach { email ->
                            val cleanEmail = email.trim()
                            if (cleanEmail.isNotEmpty()) {
                                val letter = cleanEmail.take(1).uppercase()
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .border(1.dp, BentoDeepSearchText.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(SpacePrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = cleanEmail,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoDeepSearchText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shared Documents Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Workspace Assets & Docs",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Button(
                onClick = { showContributeDocDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = "Upload doc", modifier = Modifier.size(16.dp))
                    Text("Contribute", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Shared documents grid
        if (documents.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = SpaceSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = "No documents", tint = TextSecondary, modifier = Modifier.size(36.dp))
                    Text("No shared assets in this workspace yet.", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                    Text("Click 'Contribute' above to write or AI-generate documents, slide decks, or code!", fontSize = 11.sp, color = TextSecondary.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                }
            }
        } else {
            // Display documents 2-by-2 in bento grid-inspired row layouts
            val chunks = documents.chunked(2)
            chunks.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { doc ->
                        // Get styles based on document type
                        val cardBg = when (doc.contentType) {
                            "Presentation" -> BentoWriterBg
                            "Code" -> BentoUtilityBg
                            else -> BentoAcademicBg
                        }
                        val titleColor = when (doc.contentType) {
                            "Presentation" -> BentoWriterText
                            "Code" -> BentoUtilityText
                            else -> BentoAcademicText
                        }
                        val iconVector = when (doc.contentType) {
                            "Presentation" -> Icons.Default.Slideshow
                            "Code" -> Icons.Default.Code
                            else -> Icons.Default.Description
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(140.dp)
                                .clickable { selectedDocumentForDetail = doc },
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(titleColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(iconVector, contentDescription = doc.contentType, tint = titleColor, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteWorkspaceDocument(doc.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = titleColor.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                                    }
                                }

                                Column {
                                    Text(
                                        text = doc.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = titleColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = doc.contentText,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp,
                                        color = titleColor.copy(alpha = 0.8f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "By ${doc.authorName}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = titleColor.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    // DIALOG 1: CREATE WORKSPACE
    if (showCreateWorkspaceDialog) {
        AlertDialog(
            onDismissRequest = { showCreateWorkspaceDialog = false },
            title = { Text("Orchestrate Shared Workspace", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Establish a neural joint workspace to share AI documents, slides, and code scripts.", fontSize = 12.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = newWsName,
                        onValueChange = { newWsName = it },
                        label = { Text("Workspace Name") },
                        placeholder = { Text("e.g. Design Team Workgroup") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newWsId,
                        onValueChange = { newWsId = it },
                        label = { Text("Workspace ID") },
                        placeholder = { Text("e.g. design-team") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newWsMembers,
                        onValueChange = { newWsMembers = it },
                        label = { Text("Members (comma separated emails)") },
                        placeholder = { Text("e.g. assistant@relasc.com, engineer@google.com") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newWsName.isNotBlank() && newWsId.isNotBlank()) {
                            val activeUserEmail = profileState?.email ?: "khimrans1@gmail.com"
                            val combinedMembers = "$activeUserEmail, ${newWsMembers.trim()}"
                            viewModel.createWorkspace(
                                Workspace(
                                    id = newWsId.trim(),
                                    name = newWsName.trim(),
                                    ownerEmail = activeUserEmail,
                                    members = combinedMembers
                                )
                            )
                            viewModel.setActiveWorkspace(newWsId.trim())
                            showCreateWorkspaceDialog = false
                            newWsName = ""
                            newWsId = ""
                            newWsMembers = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
                ) {
                    Text("Orchestrate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateWorkspaceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // DIALOG 2: CONTRIBUTE CONTENT (WITH EMBEDDED AI GENERATION FLOW!)
    if (showContributeDocDialog) {
        AlertDialog(
            onDismissRequest = { showContributeDocDialog = false },
            title = { Text("Contribute Shared Asset", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Contribute formatted drafts directly to workspace, or use Relasc AI to build complete assets.", fontSize = 12.sp, color = TextSecondary)

                    OutlinedTextField(
                        value = newDocTitle,
                        onValueChange = { newDocTitle = it },
                        label = { Text("Asset Title") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Selection of asset content types
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Asset Format", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Document", "Presentation", "Code").forEach { type ->
                                val isSelected = newDocType == type
                                val bg = if (isSelected) SpacePrimary else SpaceSurface
                                val textCol = if (isSelected) Color.White else TextSecondary
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .clickable { newDocType = type }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(type, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textCol)
                                }
                            }
                        }
                    }

                    // Toggle AI Generation or Manual Text Box
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SpaceSurface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Generate with Relasc AI Engine", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SpacePrimary)
                            OutlinedTextField(
                                value = newDocPrompt,
                                onValueChange = { newDocPrompt = it },
                                label = { Text("What should the AI write?") },
                                placeholder = { Text("e.g. Write a brief outline of marketing slides...") },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                            Button(
                                onClick = {
                                    if (newDocPrompt.isNotBlank()) {
                                        scope.launch {
                                            isGeneratingDocAi = true
                                            val systemPrompt = "You are Relasc Workspace Coprocessor. Create structured detailed workspace material based on the user's prompt. Formulate it directly in the style of a " + newDocType + ". Keep it professional and fully fleshed out."
                                            val activeModel = profileState?.preferredModel ?: "gemini-3.5-flash"
                                            val result = viewModel.repository.generateContent(
                                                model = activeModel,
                                                prompt = newDocPrompt,
                                                systemInstruction = systemPrompt
                                            )
                                            newDocContent = result
                                            isGeneratingDocAi = false
                                        }
                                    }
                                },
                                enabled = !isGeneratingDocAi,
                                colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isGeneratingDocAi) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Text("Synthesizing...", fontSize = 12.sp)
                                    } else {
                                        Icon(Icons.Default.Psychology, contentDescription = "AI Generate", modifier = Modifier.size(16.dp))
                                        Text("Synthesize Content with AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Content Field
                    OutlinedTextField(
                        value = newDocContent,
                        onValueChange = { newDocContent = it },
                        label = { Text("Asset Content") },
                        placeholder = { Text("Type manual draft or wait for AI to synthesize...") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        maxLines = 8
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newDocTitle.isNotBlank() && newDocContent.isNotBlank()) {
                            val activeUserEmail = profileState?.email ?: "khimrans1@gmail.com"
                            val activeUserName = profileState?.name ?: "Khimran"
                            viewModel.addWorkspaceDocument(
                                WorkspaceDocument(
                                    workspaceId = activeWorkspaceId,
                                    title = newDocTitle.trim(),
                                    contentType = newDocType,
                                    contentText = newDocContent,
                                    authorEmail = activeUserEmail,
                                    authorName = activeUserName
                                )
                            )
                            showContributeDocDialog = false
                            newDocTitle = ""
                            newDocContent = ""
                            newDocPrompt = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
                ) {
                    Text("Contribute")
                }
            },
            dismissButton = {
                TextButton(onClick = { showContributeDocDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // DIALOG 3: DETAILED VIEW OF ASSET (DOC/SLIDES/CODE TERMINAL)
    selectedDocumentForDetail?.let { doc ->
        var currentSlideIndex by remember { mutableStateOf(0) }
        val slideItems = remember(doc) {
            if (doc.contentType == "Presentation") {
                doc.contentText.split(Regex("Slide \\d+:?")).filter { it.trim().isNotEmpty() }
            } else {
                emptyList()
            }
        }

        AlertDialog(
            onDismissRequest = { selectedDocumentForDetail = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val icon = when (doc.contentType) {
                        "Presentation" -> Icons.Default.Slideshow
                        "Code" -> Icons.Default.Code
                        else -> Icons.Default.Description
                    }
                    Icon(icon, contentDescription = doc.contentType, tint = SpacePrimary)
                    Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    // Author label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Author: ${doc.authorName} (${doc.authorEmail})", fontSize = 10.sp, color = TextSecondary)
                        Text(
                            text = java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(doc.timestamp)),
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }

                    Divider()

                    // RENDER VISUAL INTERFACE BASED ON CONTENT TYPE
                    when (doc.contentType) {
                        "Presentation" -> {
                            // High fidelity presentation visualizer slideshow
                            if (slideItems.isNotEmpty()) {
                                val slideIndex = currentSlideIndex.coerceIn(0, slideItems.size - 1)
                                val slideContent = slideItems[slideIndex].trim()
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    colors = CardDefaults.cardColors(containerColor = BentoDeepSearchBg),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Slide ${slideIndex + 1} of ${slideItems.size}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoDeepSearchText.copy(alpha = 0.6f)
                                        )
                                        Text(
                                            text = slideContent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = BentoDeepSearchText,
                                            maxLines = 8,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "Relasc Slider Engine 📽️",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = BentoDeepSearchText.copy(alpha = 0.4f)
                                            )
                                        }
                                    }
                                }

                                // Presentation Nav Sliders
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { if (currentSlideIndex > 0) currentSlideIndex-- },
                                        enabled = currentSlideIndex > 0
                                    ) {
                                        Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Slide")
                                    }
                                    Text(
                                        text = "Flip Slides",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                    IconButton(
                                        onClick = { if (currentSlideIndex < slideItems.size - 1) currentSlideIndex++ },
                                        enabled = currentSlideIndex < slideItems.size - 1
                                    ) {
                                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Slide")
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .background(SpaceSurface, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(doc.contentText, fontSize = 12.sp, color = TextPrimary)
                                }
                            }
                        }
                        "Code" -> {
                            // Dark terminal container with Copy Action
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                                        .verticalScroll(rememberScrollState())
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = doc.contentText,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = Color(0xFF9CDCFE)
                                    )
                                }
                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(doc.contentText))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(12.dp))
                                        Text("Copy Script", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        else -> {
                            // Document view
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .background(SpaceSurface, RoundedCornerShape(12.dp))
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                             ) {
                                Text(doc.contentText, fontSize = 12.sp, color = TextPrimary, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedDocumentForDetail = null },
                    colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
