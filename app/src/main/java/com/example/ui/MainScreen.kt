package com.example.ui

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.HistoryEntry
import com.example.data.model.PlannerEvent
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiViewModel
import com.example.ui.viewmodel.ChatMessage
import com.example.ui.viewmodel.FeatureState
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sin

// Base64 Image decoder utility
fun decodeBase64ToImage(base64Str: String): ImageBitmap? {
    return try {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

data class FeatureItem(
    val id: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String,
    val color: Color,
    val category: String = "General"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AiViewModel) {
    val currentFeatureId by viewModel.currentFeatureId.collectAsStateWithLifecycle()
    val featureState by viewModel.featureState.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val historyList by viewModel.allHistory.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val features = remember {
        listOf(
            FeatureItem("chat", "AI Chat Assistant", Icons.Default.ChatBubble, "Immersive conversational AI assistant.", SpacePrimary, "Communication"),
            FeatureItem("essay", "Essay & Speech Writer", Icons.Default.Edit, "Craft essays, speeches & professional reports.", SpaceSecondary, "Writing"),
            FeatureItem("image", "AI Image Generator", Icons.Default.Image, "Turn text prompts into stellar images.", SpaceTertiary, "Creation"),
            FeatureItem("video", "AI Video Creator", Icons.Default.Videocam, "Generate cinematic AI video screenplays & scenes.", SpaceSecondary, "Creation"),
            FeatureItem("music", "AI Music Generator", Icons.Default.MusicNote, "Compose customized musical arrangements & lyrics.", SpaceTertiary, "Creation"),
            FeatureItem("translator", "AI Translator", Icons.Default.Translate, "Instant accurate translation to multiple languages.", SpacePrimary, "Communication"),
            FeatureItem("summarizer", "PDF & Doc Summarizer", Icons.Default.Description, "Extract key highlights & summaries from documents.", SpaceSecondary, "Productivity"),
            FeatureItem("coding", "AI Coding Assistant", Icons.Default.Code, "Write, translate & debug clean code in seconds.", SpacePrimary, "Technical"),
            FeatureItem("homework", "Homework Helper", Icons.Default.School, "Get step-by-step explanations on any subject.", SpaceTertiary, "Productivity"),
            FeatureItem("presentation", "Presentation Maker", Icons.Default.Slideshow, "Design beautiful interactive slide deck structures.", SpaceSecondary, "Writing"),
            FeatureItem("research", "Research Assistant", Icons.Default.Psychology, "Synthesize detailed reports & scientific sources.", SpacePrimary, "Technical"),
            FeatureItem("voice", "Voice Assistant", Icons.Default.Mic, "Interact naturally with a vocal intelligent agent.", SpaceTertiary, "Communication"),
            FeatureItem("planner", "AI Planner & Calendar", Icons.Default.CalendarToday, "Formulate structured schedules saved locally.", SpaceSecondary, "Productivity"),
            FeatureItem("email", "Email Writer", Icons.Default.Email, "Draft professional and persuasive emails quickly.", SpacePrimary, "Writing"),
            FeatureItem("search", "AI Search Engine", Icons.Default.Search, "Instant consolidated smart search results.", SpaceSecondary, "Technical"),
            FeatureItem("deep_search", "DeepSearch Analytics 🕳️", Icons.Default.TravelExplore, "In-depth reasoning & data trace verification.", SpaceTertiary, "Technical")
        )
    }

    val isMainTab = currentFeatureId == "dashboard" || currentFeatureId == "workspaces" || currentFeatureId == "profile"

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Relasc Logo",
                            modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            val titleText = when (currentFeatureId) {
                                "dashboard" -> "RELASC"
                                "workspaces" -> "COLLABORATION"
                                "profile" -> "MY PROFILE"
                                else -> features.find { it.id == currentFeatureId }?.title ?: "Relasc"
                            }
                            Text(
                                text = titleText,
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = SpacePrimary
                            )
                            val subtitleText = when (currentFeatureId) {
                                "dashboard" -> "The Everything AI"
                                "workspaces" -> "Shared Workspaces"
                                "profile" -> "Architect Dashboard"
                                else -> null
                            }
                            if (subtitleText != null) {
                                Text(
                                    text = subtitleText,
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (currentFeatureId != "dashboard") {
                        IconButton(
                            onClick = { viewModel.setFeature("dashboard") },
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = SpacePrimary
                            )
                        }
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEADDFF))
                            .border(1.dp, Color(0xFFCAC4D0), CircleShape)
                            .clickable { viewModel.setFeature("profile") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color(0xFF21005D),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SpaceBackground
                )
            )
        },
        bottomBar = {
            if (isMainTab) {
                NavigationBar(
                    containerColor = SpaceBackground,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Apps, contentDescription = "Engines") },
                        label = { Text("Engines") },
                        selected = currentFeatureId == "dashboard",
                        onClick = { viewModel.setFeature("dashboard") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Groups, contentDescription = "Workspaces") },
                        label = { Text("Workspaces") },
                        selected = currentFeatureId == "workspaces",
                        onClick = { viewModel.setFeature("workspaces") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        selected = currentFeatureId == "profile",
                        onClick = { viewModel.setFeature("profile") }
                    )
                }
            }
        },
        containerColor = SpaceBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Animated Screen Switching
            AnimatedContent(
                targetState = currentFeatureId,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "ScreenTransition"
            ) { targetId ->
                when (targetId) {
                    "dashboard" -> DashboardView(features = features, onFeatureClick = { viewModel.setFeature(it) })
                    "workspaces" -> CollaborationViews(viewModel = viewModel)
                    "profile" -> ProfileView(viewModel = viewModel)
                    "chat" -> ChatAssistantView(viewModel, featureState, chatMessages, inputText)
                    "essay" -> EssaySpeechWriterView(viewModel, featureState, inputText)
                    "image" -> ImageGeneratorView(viewModel, featureState, inputText)
                    "video" -> VideoCreatorView(viewModel, featureState, inputText)
                    "music" -> MusicGeneratorView(viewModel, featureState, inputText)
                    "translator" -> TranslatorView(viewModel, featureState, inputText)
                    "summarizer" -> SummarizerView(viewModel, featureState, inputText)
                    "coding" -> CodingAssistantView(viewModel, featureState, inputText)
                    "homework" -> HomeworkHelperView(viewModel, featureState, inputText)
                    "presentation" -> PresentationMakerView(viewModel, featureState, inputText)
                    "research" -> ResearchAssistantView(viewModel, featureState, inputText)
                    "voice" -> VoiceAssistantView(viewModel, featureState, inputText)
                    "planner" -> PlannerCalendarView(viewModel, featureState, inputText)
                    "email" -> EmailWriterView(viewModel, featureState, inputText)
                    "search" -> SearchEngineView(viewModel, featureState, inputText)
                    "deep_search" -> DeepSearchView(viewModel, featureState, inputText)
                }
            }
        }
    }
}

// ---------------- DASHBOARD VIEW ----------------
data class BentoStyle(
    val backgroundColor: Color,
    val textColor: Color,
    val heightDp: Int,
    val hasBorder: Boolean
)

fun getBentoStyle(featureId: String): BentoStyle {
    return when (featureId) {
        "deep_search" -> BentoStyle(Color(0xFFEADDFF), Color(0xFF21005D), 140, false)
        "image" -> BentoStyle(Color(0xFFE8DEF8), Color(0xFF1D192B), 160, false)
        "video" -> BentoStyle(Color(0xFFE8DEF8), Color(0xFF1D192B), 150, false)
        "music" -> BentoStyle(Color(0xFFE8DEF8), Color(0xFF1D192B), 155, false)
        "essay" -> BentoStyle(Color(0xFFFFD8E4), Color(0xFF31111D), 145, false)
        "email" -> BentoStyle(Color(0xFFFFD8E4), Color(0xFF31111D), 135, false)
        "translator" -> BentoStyle(Color(0xFFFFFFFF), Color(0xFF49454F), 115, true)
        "homework" -> BentoStyle(Color(0xFFD3E3FD), Color(0xFF041E49), 140, false)
        "research" -> BentoStyle(Color(0xFFD3E3FD), Color(0xFF041E49), 150, false)
        "summarizer" -> BentoStyle(Color(0xFFD3E3FD), Color(0xFF041E49), 145, false)
        else -> BentoStyle(Color(0xFFF3EDF7), Color(0xFF1D1B20), 125, true) // chat, coding, presentation, voice, planner, search
    }
}

@Composable
fun DashboardView(features: List<FeatureItem>, onFeatureClick: (String) -> Unit) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember { listOf("All", "Communication", "Writing", "Creation", "Productivity", "Technical") }

    val filteredFeatures = remember(selectedCategory) {
        if (selectedCategory == "All") features else features.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.relasc_hero_banner),
                    contentDescription = "Relasc Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF6750A4).copy(alpha = 0.85f),
                                    Color(0xFF31111D).copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "WELCOME TO RELASC",
                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                        color = Color(0xFFFFD8E4)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The Everything AI Universe",
                        style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }

        // Category Selectors
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val chipBorderModifier = if (!isSelected) {
                        Modifier.border(1.dp, BentoBorderColor, RoundedCornerShape(20.dp))
                    } else {
                        Modifier
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) SpacePrimary else SpaceCardBg)
                            .then(chipBorderModifier)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            color = if (isSelected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        // Feature Grid list
        item {
            Text(
                text = "Explore AI Engines",
                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // Display features 2-by-2
        val chunks = filteredFeatures.chunked(2)
        items(chunks) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowItems.forEach { feature ->
                    val bento = getBentoStyle(feature.id)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(bento.heightDp.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (bento.hasBorder) {
                                    Modifier.border(1.dp, BentoBorderColor, RoundedCornerShape(24.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onFeatureClick(feature.id) }
                            .testTag("feature_card_${feature.id}"),
                        colors = CardDefaults.cardColors(containerColor = bento.backgroundColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bento.textColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = feature.icon,
                                    contentDescription = feature.title,
                                    tint = bento.textColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = feature.title,
                                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = bento.textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = feature.description,
                                    style = TextStyle(fontSize = 11.sp, lineHeight = 14.sp),
                                    color = bento.textColor.copy(alpha = 0.8f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                // Placeholder card if row has 1 element
                if (rowItems.size < 2) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}


// ---------------- 1. AI CHAT ASSISTANT ----------------
@Composable
fun ChatAssistantView(
    viewModel: AiViewModel,
    state: FeatureState,
    messages: List<ChatMessage>,
    inputText: String
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }
            items(messages) { msg ->
                val alignment = if (msg.isUser) Alignment.End else Alignment.Start
                val cardBg = if (msg.isUser) SpacePrimary else SpaceCardBg
                val shape = if (msg.isUser) {
                    RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
                } else {
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
                    Card(
                        shape = shape,
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .border(
                                width = 1.dp,
                                color = if (msg.isUser) Color.Transparent else SpaceSecondary.copy(alpha = 0.2f),
                                shape = shape
                            )
                    ) {
                        Text(
                            text = msg.text,
                            modifier = Modifier.padding(14.dp),
                            style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                            color = if (msg.isUser) Color.White else TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(msg.timestamp)),
                        style = TextStyle(fontSize = 10.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            if (state is FeatureState.Loading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp),
                            colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
                        ) {
                            Text(
                                text = "Typing...",
                                modifier = Modifier.padding(14.dp),
                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                color = SpaceSecondary
                            )
                        }
                    }
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpaceCardBg)
                .padding(12.dp)
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.clearChat() },
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = SpaceTertiary)
            }
            TextField(
                value = inputText,
                onValueChange = { viewModel.updateInputText(it) },
                placeholder = { Text("Ask Relasc anything...", color = TextSecondary) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SpaceBackground,
                    unfocusedContainerColor = SpaceBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { viewModel.sendChatMessage(inputText) })
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = { viewModel.sendChatMessage(inputText) },
                containerColor = SpacePrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("send_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
            }
        }
    }
}


// ---------------- 2. ESSAY & SPEECH WRITER ----------------
@Composable
fun EssaySpeechWriterView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var writerType by remember { mutableStateOf("Essay") }
    var selectedTone by remember { mutableStateOf("Academic") }
    val tones = remember { listOf("Academic", "Professional", "Persuasive", "Inspirational", "Creative") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Customize Document Creation", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { writerType = "Essay" },
                colors = ButtonDefaults.buttonColors(containerColor = if (writerType == "Essay") SpacePrimary else SpaceCardBg),
                modifier = Modifier.weight(1f)
            ) {
                Text("Essay Draft")
            }
            Button(
                onClick = { writerType = "Speech" },
                colors = ButtonDefaults.buttonColors(containerColor = if (writerType == "Speech") SpacePrimary else SpaceCardBg),
                modifier = Modifier.weight(1f)
            ) {
                Text("Speech Script")
            }
        }

        Text("Select Narrative Tone", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = TextSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tones) { tone ->
                FilterChip(
                    selected = selectedTone == tone,
                    onClick = { selectedTone = tone },
                    label = { Text(tone) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpaceSecondary,
                        selectedLabelColor = Color.Black,
                        containerColor = SpaceCardBg,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What is the topic / core guidelines?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("essay_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Writer. Generate a comprehensive, multi-paragraph, premium $writerType on the given topic. Use a highly refined $selectedTone tone. Deliver flawless logical prose structure."
                viewModel.generateAiFeatureContent("essay", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_essay_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
        ) {
            Text("Assemble AI Document")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "essay")
    }
}


// ---------------- 3. AI IMAGE GENERATOR ----------------
@Composable
fun ImageGeneratorView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var ratio by remember { mutableStateOf("1:1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Artistry Studio", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Describe the visual scenery in detail...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("image_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceTertiary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Text("Aspect Ratio", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("1:1", "16:9", "4:3").forEach { r ->
                Button(
                    onClick = { ratio = r },
                    colors = ButtonDefaults.buttonColors(containerColor = if (ratio == r) SpaceTertiary else SpaceCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(r)
                }
            }
        }

        Button(
            onClick = { viewModel.generateImage(input) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_image_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceTertiary)
        ) {
            Text("Ignite AI Image Engine")
        }

        // Response Render
        when (state) {
            is FeatureState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SpaceCardBg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SpaceTertiary)
                }
            }
            is FeatureState.Success -> {
                val bitmap = state.base64Image?.let { decodeBase64ToImage(it) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SpaceCardBg)
                        .border(1.dp, SpaceSecondary.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "AI Generated Art",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Stellar masterpiece successfully generated!", style = TextStyle(color = SpaceSecondary, fontWeight = FontWeight.Bold))
                    } else {
                        // Graphic simulation fallback
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(SpacePrimary.copy(alpha = 0.4f), SpaceBackground)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Stars", tint = SpaceSecondary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Premium Concept Art Activated", style = TextStyle(fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(state.result, style = TextStyle(color = TextPrimary, fontSize = 14.sp))
                    }
                }
            }
            is FeatureState.Error -> {
                Text("Error: ${state.message}", color = SpaceTertiary, fontWeight = FontWeight.Bold)
            }
            else -> {}
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "image")
    }
}


// ---------------- 4. AI VIDEO CREATOR ----------------
@Composable
fun VideoCreatorView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentSceneIdx by remember { mutableStateOf(0) }
    val simulatedScenes = remember {
        listOf(
            "Scene 1: Epic cosmic camera pan down showing majestic neural ring pathways.",
            "Scene 2: Transition to close up of core star cluster radiating with violet pulses.",
            "Scene 3: Deep space drone dive into a neon cyber metropolis."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Video Synthesizer", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What occurs in your cinematic screenplay?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("video_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceSecondary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Video Director. Based on the prompt, generate a detailed 3-scene cinematic screenplay breakdown including camera angles, atmospheric colors, visual special effects, and cinematic audio notes."
                viewModel.generateAiFeatureContent("video", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_video_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary)
        ) {
            Text("Generate Video Composition")
        }

        // Response Rendering + Interactive Simulator
        when (state) {
            is FeatureState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SpaceSecondary)
                }
            }
            is FeatureState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Cinematic Preview", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SpaceSecondary))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Video Box Simulator
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                                .border(1.dp, SpaceSecondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPlaying) {
                                val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
                                val scale by infiniteTransition.animateFloat(
                                    initialValue = 0.95f,
                                    targetValue = 1.05f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1200, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "scale"
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(scale)) {
                                    Icon(Icons.Default.MovieFilter, contentDescription = "Movie", tint = SpaceSecondary, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(simulatedScenes[currentSceneIdx], textAlign = TextAlign.Center, style = TextStyle(fontSize = 12.sp, color = Color.White), modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(onClick = { isPlaying = true }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(48.dp))
                                    }
                                    Text("Pre-rendering Success. Click to Play.", style = TextStyle(fontSize = 12.sp, color = TextSecondary))
                                }
                            }
                        }

                        if (isPlaying) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        currentSceneIdx = (currentSceneIdx + 1) % simulatedScenes.size
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpaceBackground)
                                ) {
                                    Text("Next Scene", color = SpaceSecondary)
                                }
                                Button(
                                    onClick = { isPlaying = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpaceTertiary)
                                ) {
                                    Text("Pause Video", color = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Screenplay Draft Output:", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(state.result, style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp), color = Color.White)
                    }
                }
            }
            else -> {}
        }
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "video")
    }
}


// ---------------- 5. AI MUSIC GENERATOR ----------------
@Composable
fun MusicGeneratorView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var selectedGenre by remember { mutableStateOf("Synthwave") }
    var isPlayingMusic by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Audio & Beats Lab", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Synthwave", "Lofi Beats", "Orchestral", "Ambient").forEach { genre ->
                FilterChip(
                    selected = selectedGenre == genre,
                    onClick = { selectedGenre = genre },
                    label = { Text(genre) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpaceTertiary,
                        selectedLabelColor = Color.White,
                        containerColor = SpaceCardBg,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What is the musical vibe and core style description?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("music_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceTertiary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Composer. Compose standard lyrics, musical notation description, track progression details, and instrumentation parameters based on style: $selectedGenre and prompt: $input."
                viewModel.generateAiFeatureContent("music", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_music_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceTertiary)
        ) {
            Text("Compose Masterpiece")
        }

        // Response + Interactive Waveform Visualizer
        when (state) {
            is FeatureState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpaceTertiary)
                }
            }
            is FeatureState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Track Player", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SpaceTertiary))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Wave visualizer
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SpaceBackground)
                                .drawBehind {
                                    if (isPlayingMusic) {
                                        val waveWidth = size.width
                                        val waveHeight = size.height
                                        val time = System.currentTimeMillis() / 150.0
                                        val step = 4f
                                        for (x in 0..waveWidth.toInt() step 8) {
                                            val y = (waveHeight / 2) + sin(x * 0.05 + time) * 20f * sin(x * 0.01)
                                            drawCircle(
                                                color = SpaceTertiary,
                                                radius = 3f,
                                                center = Offset(x.toFloat(), y.toFloat())
                                            )
                                        }
                                    }
                                }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { isPlayingMusic = !isPlayingMusic }) {
                                Icon(
                                    imageVector = if (isPlayingMusic) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                    contentDescription = "Play/Pause",
                                    tint = SpaceTertiary,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Music Composition & Lyrics:", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(state.result, style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp), color = Color.White)
                    }
                }
            }
            else -> {}
        }
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "music")
    }
}


// ---------------- 6. AI TRANSLATOR ----------------
@Composable
fun TranslatorView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var targetLang by remember { mutableStateOf("Spanish") }
    val languages = remember { listOf("Spanish", "French", "Japanese", "German", "Arabic", "Hindi") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Universal Translator", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Enter text to translate...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("translator_input_text"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Text("Select Target Language", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = TextSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(languages) { lang ->
                FilterChip(
                    selected = targetLang == lang,
                    onClick = { targetLang = lang },
                    label = { Text(lang) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpacePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = SpaceCardBg,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Button(
            onClick = {
                val sysInst = "You are Relasc Translator. Translate the given text accurately and professionally into $targetLang. Output ONLY the translated text without introductory remarks or conversational filler."
                viewModel.generateAiFeatureContent("translator", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("translate_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
        ) {
            Text("Perform Translation")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "translator")
    }
}


// ---------------- 7. DOCUMENT SUMMARIZER ----------------
@Composable
fun SummarizerView(viewModel: AiViewModel, state: FeatureState, input: String) {
    val predefinedDocs = remember {
        listOf(
            "Executive Smart Contract Summary: Section 4 dictates all operational milestones...",
            "Quantum Cryptography Scientific Journal: We present an advanced proof of quantum security...",
            "Q4 Corporate Financial Forecast: Overall revenues grew by 18% YoY exceeding predictions..."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("PDF & Smart Document Analyzer", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Text("Or use a predefined document template:", style = TextStyle(fontSize = 12.sp, color = TextSecondary))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(predefinedDocs) { doc ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SpaceCardBg)
                        .clickable { viewModel.updateInputText(doc) }
                        .padding(12.dp)
                ) {
                    Text(doc.take(30) + "...", fontSize = 11.sp, color = SpaceSecondary)
                }
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Paste document content here...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("summarizer_input_text"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceSecondary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Summarizer. Analyze the text and generate a structured summary with 1) Executive Summary, 2) Key Pillars, 3) Actionable Directives."
                viewModel.generateAiFeatureContent("summarizer", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("summarize_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary)
        ) {
            Text("Extract Smart Summary")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "summarizer")
    }
}


// ---------------- 8. AI CODING ASSISTANT ----------------
@Composable
fun CodingAssistantView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var codingLanguage by remember { mutableStateOf("Kotlin") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Architect AI Code Engine", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Kotlin", "Python", "TypeScript", "Rust").forEach { lang ->
                FilterChip(
                    selected = codingLanguage == lang,
                    onClick = { codingLanguage = lang },
                    label = { Text(lang) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpacePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = SpaceCardBg,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Describe the logic or script requirements...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("coding_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Coder. Generate clean, highly optimized, and thoroughly commented code in $codingLanguage based on the requirements. Format the script inside clear codeblocks."
                viewModel.generateAiFeatureContent("coding", input, sysInst, "gemini-3.1-pro-preview")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_code_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
        ) {
            Text("Synthesize Algorithm")
        }

        // Output Custom Render
        when (state) {
            is FeatureState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpacePrimary)
                }
            }
            is FeatureState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceBackground),
                    border = BorderStroke(1.dp, SpacePrimary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Generated $codingLanguage Script", style = TextStyle(fontWeight = FontWeight.Bold, color = SpaceSecondary))
                            val clipboard = LocalClipboardManager.current
                            IconButton(onClick = { clipboard.setText(AnnotatedString(state.result)) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = SpaceSecondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.result,
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color.White),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }
            else -> {}
        }
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "coding")
    }
}


// ---------------- 9. HOMEWORK HELPER ----------------
@Composable
fun HomeworkHelperView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var subject by remember { mutableStateOf("Math") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Personal Homework Tutor", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Math", "Physics", "Chemistry", "History").forEach { sub ->
                FilterChip(
                    selected = subject == sub,
                    onClick = { subject = sub },
                    label = { Text(sub) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpaceTertiary,
                        selectedLabelColor = Color.White,
                        containerColor = SpaceCardBg,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Paste homework question here...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("homework_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceTertiary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Tutor. Break down the answer to this $subject homework question in extremely clear, logical step-by-step paragraphs so that anyone can learn easily."
                viewModel.generateAiFeatureContent("homework", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("solve_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceTertiary)
        ) {
            Text("Explain Steps Thoroughly")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "homework")
    }
}


// ---------------- 10. PRESENTATION MAKER ----------------
@Composable
fun PresentationMakerView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var slideIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Smart Slide Deck Builder", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What is the core topic / slide goals?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("presentation_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceSecondary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Deck Designer. Create an elegant, detailed slide presentation structure. Format each slide explicitly with [Slide Title] followed by 3 bullets, creating exactly 5 beautiful slides."
                viewModel.generateAiFeatureContent("presentation", input, sysInst, "gemini-3.1-pro-preview")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_presentation_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary)
        ) {
            Text("Compile Intelligent Slides")
        }

        // Slide Deck Render representation
        when (state) {
            is FeatureState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpaceSecondary)
                }
            }
            is FeatureState.Success -> {
                val slides = state.result.split(Regex("\\[Slide|Slide \\d")).filter { it.isNotBlank() }
                if (slides.isNotEmpty()) {
                    val safeIdx = slideIndex.coerceIn(0, slides.size - 1)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                        border = BorderStroke(1.dp, SpaceSecondary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Slide ${safeIdx + 1} of ${slides.size}",
                                style = TextStyle(fontSize = 10.sp, color = SpaceSecondary, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                slides[safeIdx].trim(),
                                style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                                color = Color.White,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Button(
                                    onClick = { if (slideIndex > 0) slideIndex-- },
                                    enabled = slideIndex > 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = SpaceBackground)
                                ) {
                                    Text("Previous", color = Color.White)
                                }
                                Button(
                                    onClick = { if (slideIndex < slides.size - 1) slideIndex++ },
                                    enabled = slideIndex < slides.size - 1,
                                    colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
                                ) {
                                    Text("Next", color = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    ResponseOutputCard(state = state)
                }
            }
            else -> {}
        }
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "presentation")
    }
}


// ---------------- 11. RESEARCH ASSISTANT ----------------
@Composable
fun ResearchAssistantView(viewModel: AiViewModel, state: FeatureState, input: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Scientific Research Lab", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Define your academic research objective...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("research_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Research Scientist. Compile a comprehensive Academic Matrix for this topic containing: Executive Summary, Hypothesis, Analytical Findings, and an academic list of peer-reviewed references."
                viewModel.generateAiFeatureContent("research", input, sysInst, "gemini-3.1-pro-preview")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("conduct_research_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
        ) {
            Text("Execute Neural Synthesis")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "research")
    }
}


// ---------------- 12. VOICE ASSISTANT ----------------
@Composable
fun VoiceAssistantView(viewModel: AiViewModel, state: FeatureState, input: String) {
    val isListening by viewModel.isVoiceListening.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isVoiceSpeaking.collectAsStateWithLifecycle()

    val recommendedSpokenPhrases = remember {
        listOf(
            "What is the meaning of life?",
            "Plan my core agenda for today",
            "Explain quantum physics in one sentence"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Real-time AI Vocal Node", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        // Waveform/Node visualization
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(SpaceCardBg)
                .border(2.dp, if (isListening) SpaceSecondary else if (isSpeaking) SpaceTertiary else SpacePrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "Radar")
            val radarScale by infiniteTransition.animateFloat(
                initialValue = 0.8f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "radarScale"
            )

            if (isListening || isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .scale(radarScale)
                        .clip(CircleShape)
                        .background(
                            if (isListening) SpaceSecondary.copy(alpha = 0.2f) else SpaceTertiary.copy(alpha = 0.2f)
                        )
                )
            }

            Icon(
                imageVector = if (isListening) Icons.Default.Hearing else if (isSpeaking) Icons.Default.VolumeUp else Icons.Default.Mic,
                contentDescription = "Voice State",
                tint = if (isListening) SpaceSecondary else if (isSpeaking) SpaceTertiary else SpacePrimary,
                modifier = Modifier.size(56.dp)
            )
        }

        Text(
            text = if (isListening) "Listening carefully..." else if (isSpeaking) "Relasc speaking..." else "Node offline. Click button below to talk.",
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = if (isListening) SpaceSecondary else if (isSpeaking) SpaceTertiary else TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    if (isListening) {
                        viewModel.stopListeningAndSend("Draft a clean greeting")
                    } else {
                        viewModel.startListening()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (isListening) SpaceSecondary else SpacePrimary),
                modifier = Modifier.testTag("voice_trigger_button")
            ) {
                Text(if (isListening) "Submit Speech" else "Tap to Speak")
            }
        }

        Text("Select standard voice prompts:", style = TextStyle(fontSize = 12.sp), color = TextSecondary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recommendedSpokenPhrases.forEach { phrase ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.stopListeningAndSend(phrase) },
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
                ) {
                    Text(phrase, modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = Color.White)
                }
            }
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "voice")
    }
}


// ---------------- 13. AI PLANNER & CALENDAR ----------------
@Composable
fun PlannerCalendarView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var selectedDateStr by remember { mutableStateOf("2026-07-13") }
    val events by viewModel.plannerEvents.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogDesc by remember { mutableStateOf("") }
    var dialogTime by remember { mutableStateOf("10:00 AM") }
    var dialogCat by remember { mutableStateOf("Work") }

    val filteredEvents = remember(events, selectedDateStr) {
        events.filter { it.dateStr == selectedDateStr }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Calendar & Agenda Orchestrator", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        // Custom Date selection chips
        Text("Select Calendar Date", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("2026-07-13", "2026-07-14", "2026-07-15", "2026-07-16").forEach { dt ->
                val isSelected = selectedDateStr == dt
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) SpacePrimary else SpaceCardBg)
                        .clickable { selectedDateStr = dt }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(dt.substring(5), color = if (isSelected) Color.White else TextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Prompt input
        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What goals/schedule are we generating?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("planner_goals_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { viewModel.generatePlannerAgenda(input, selectedDateStr) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("generate_planner_agenda"),
                colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
            ) {
                Text("Generate AI Schedule")
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary),
                modifier = Modifier.weight(1f)
            ) {
                Text("+ Manual Event")
            }
        }

        // Response text
        ResponseOutputCard(state = state)

        // Local SQLite Planner Events
        Text("Registered Schedule Tasks ($selectedDateStr)", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = Color.White)
        if (filteredEvents.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
            ) {
                Text("No agenda events scheduled for this day.", modifier = Modifier.padding(16.dp), color = TextSecondary)
            }
        } else {
            filteredEvents.forEach { event ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = event.isCompleted,
                                onCheckedChange = { viewModel.toggleEventCompletion(event.id, it) },
                                colors = CheckboxDefaults.colors(checkedColor = SpacePrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    event.title,
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (event.isCompleted) TextSecondary else Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(event.description, fontSize = 11.sp, color = TextSecondary)
                                Text("${event.timeStr} | ${event.category}", fontSize = 10.sp, color = SpaceSecondary)
                            }
                        }
                        IconButton(onClick = { viewModel.deletePlannerEvent(event.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SpaceTertiary)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    // Manual Event Add Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Calendar Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dialogTitle,
                        onValueChange = { dialogTitle = it },
                        label = { Text("Event Title") }
                    )
                    OutlinedTextField(
                        value = dialogDesc,
                        onValueChange = { dialogDesc = it },
                        label = { Text("Event Description") }
                    )
                    OutlinedTextField(
                        value = dialogTime,
                        onValueChange = { dialogTime = it },
                        label = { Text("Time (e.g. 09:30 AM)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogTitle.isNotBlank()) {
                            viewModel.addManualPlannerEvent(
                                PlannerEvent(
                                    title = dialogTitle,
                                    description = dialogDesc,
                                    dateStr = selectedDateStr,
                                    timeStr = dialogTime,
                                    category = dialogCat
                                )
                            )
                            dialogTitle = ""
                            dialogDesc = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Add Event")
                }
            },
            dismissButton = {
                Button(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}


// ---------------- 14. EMAIL WRITER ----------------
@Composable
fun EmailWriterView(viewModel: AiViewModel, state: FeatureState, input: String) {
    var recipientType by remember { mutableStateOf("Manager") }
    var emailTone by remember { mutableStateOf("Formal") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Smart Mail Assembly", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Manager", "Client", "Friend").forEach { rep ->
                Button(
                    onClick = { recipientType = rep },
                    colors = ButtonDefaults.buttonColors(containerColor = if (recipientType == rep) SpacePrimary else SpaceCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(rep)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Formal", "Casual", "Urgent").forEach { tone ->
                Button(
                    onClick = { emailTone = tone },
                    colors = ButtonDefaults.buttonColors(containerColor = if (emailTone == tone) SpaceSecondary else SpaceCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tone)
                }
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("What are the key points / message content?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("email_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpacePrimary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Copywriter. Compose a highly polished email addressed to a $recipientType. Use a refined $emailTone tone. Ensure a clear subject line and professional signature."
                viewModel.generateAiFeatureContent("email", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_email_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary)
        ) {
            Text("Assemble Email Draft")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "email")
    }
}


// ---------------- 15. AI SEARCH ENGINE ----------------
@Composable
fun SearchEngineView(viewModel: AiViewModel, state: FeatureState, input: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("AI Web Synthesis Console", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Search query...") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_query_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceSecondary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = {
                val sysInst = "You are Relasc Search. Provide structured real-time-like web search results. Build a consolidated AI Answer card followed by 3 structured search snippets complete with mock urls and quick summaries."
                viewModel.generateAiFeatureContent("search", input, sysInst)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("search_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceSecondary)
        ) {
            Text("Query AI Search Network")
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "search")
    }
}


// ---------------- 16. DEEPSEARCH ANALYTICS ----------------
@Composable
fun DeepSearchView(viewModel: AiViewModel, state: FeatureState, input: String) {
    val trace by viewModel.deepSearchTrace.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("DeepSearch™ Analytic Engine 🕳️", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = SpacePrimary)

        OutlinedTextField(
            value = input,
            onValueChange = { viewModel.updateInputText(it) },
            label = { Text("Enter complex query for deep network reasoning...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .testTag("deep_search_query_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = SpaceTertiary,
                unfocusedBorderColor = TextSecondary
            )
        )

        Button(
            onClick = { viewModel.performDeepSearch(input) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("deep_search_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SpaceTertiary)
        ) {
            Text("Activate DeepSearch")
        }

        // Trace Render
        if (trace.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SpaceBackground),
                border = BorderStroke(1.dp, SpaceTertiary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Deep Reasoning Log Trace", style = TextStyle(fontWeight = FontWeight.Bold, color = SpaceTertiary, fontSize = 12.sp))
                    Spacer(modifier = Modifier.height(8.dp))
                    trace.forEach { step ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Icon(Icons.Default.Adjust, contentDescription = "Dot", tint = SpaceSecondary, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(step, style = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace), color = Color.White)
                        }
                    }
                }
            }
        }

        ResponseOutputCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
        SavedHistorySection(viewModel = viewModel, featureId = "deep_search")
    }
}


// ---------------- REUSABLE UI CARD WRAPPERS ----------------
@Composable
fun ResponseOutputCard(state: FeatureState) {
    when (state) {
        is FeatureState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SpaceSecondary)
            }
        }
        is FeatureState.Success -> {
            val clipboard = LocalClipboardManager.current
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, SpaceSecondary.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Response", style = TextStyle(fontWeight = FontWeight.Bold, color = SpaceSecondary))
                        IconButton(onClick = { clipboard.setText(AnnotatedString(state.result)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = SpaceSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.result,
                        style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
                        color = Color.White
                    )
                }
            }
        }
        is FeatureState.Error -> {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, SpaceTertiary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SpaceCardBg)
            ) {
                Text(
                    text = state.message,
                    color = SpaceTertiary,
                    modifier = Modifier.padding(16.dp),
                    style = TextStyle(fontWeight = FontWeight.Bold)
                )
            }
        }
        else -> {}
    }
}

@Composable
fun SavedHistorySection(viewModel: AiViewModel, featureId: String) {
    val historyList by viewModel.allHistory.collectAsStateWithLifecycle()
    val filteredHistory = remember(historyList, featureId) {
        historyList.filter { it.featureId == featureId }
    }

    if (filteredHistory.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Records (${filteredHistory.size})", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SpacePrimary))
                IconButton(onClick = { viewModel.clearHistoryOfFeature(featureId) }) {
                    Icon(Icons.Default.ClearAll, contentDescription = "Clear All", tint = SpaceTertiary)
                }
            }
            filteredHistory.forEach { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                    border = BorderStroke(1.dp, SpacePrimary.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(record.title, style = TextStyle(fontWeight = FontWeight.Bold, color = SpaceSecondary, fontSize = 12.sp))
                            IconButton(onClick = { viewModel.deleteHistoryById(record.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete record", tint = SpaceTertiary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Prompt: ${record.input}", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(record.output, fontSize = 12.sp, color = Color.White, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
