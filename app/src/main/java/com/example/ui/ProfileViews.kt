package com.example.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserProfile
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileView(viewModel: AiViewModel) {
    val profileState by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Form inputs initialized from database or defaults
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var preferredModel by remember { mutableStateOf("gemini-3.5-flash") }
    var temperature by remember { mutableStateOf(0.7f) }
    var systemInstruction by remember { mutableStateOf("") }
    var avatarColorHex by remember { mutableStateOf("#6750A4") }

    // Sync form inputs when profile loads
    LaunchedEffect(profileState) {
        profileState?.let {
            name = it.name
            bio = it.bio
            preferredModel = it.preferredModel
            temperature = it.temperature
            systemInstruction = it.systemInstruction
            avatarColorHex = it.avatarColorHex
        }
    }

    val modelOptions = listOf("gemini-3.5-flash", "gemini-1.5-pro", "gemini-3.1-pro-preview")
    val avatarColors = listOf("#6750A4", "#041E49", "#31111D", "#00796B", "#D32F2F", "#E91E63")

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SpaceBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card Dashboard (Bento Style)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BentoDeepSearchBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(android.graphics.Color.parseColor(avatarColorHex)),
                                        Color(android.graphics.Color.parseColor(avatarColorHex)).copy(alpha = 0.5f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (name.isNotEmpty()) name.take(1).uppercase() else "K",
                            style = TextStyle(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = name.ifEmpty { "Khimran" },
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold),
                        color = BentoDeepSearchText
                    )
                    Text(
                        text = "khimrans1@gmail.com",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = BentoDeepSearchText.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.3f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = SpacePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Verified AI Architect",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepSearchText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = bio.ifEmpty { "AI Explorer & Relasc Lead Engineer" },
                        style = TextStyle(fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                        color = BentoDeepSearchText.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Quick Stats Row (Bento Grid Cells)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Stat 1
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = BentoCreativeBg),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Labs", fontSize = 11.sp, color = BentoCreativeText.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("2", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BentoCreativeText)
                    }
                }
                // Stat 2
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = BentoWriterBg),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Shared Items", fontSize = 11.sp, color = BentoWriterText.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("3", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BentoWriterText)
                    }
                }
                // Stat 3
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = BentoAcademicBg),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Engine Level", fontSize = 11.sp, color = BentoAcademicText.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Lvl 5", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BentoAcademicText)
                    }
                }
            }

            // Edit Profile Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BentoBorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Customize Profile & Settings",
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )

                    // Name Input
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Bio Input
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Profile Bio") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Select Avatar Color
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Avatar Theme Color", fontSize = 12.sp, color = TextSecondary)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            avatarColors.forEach { hex ->
                                val color = Color(android.graphics.Color.parseColor(hex))
                                val isSelected = avatarColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = if (isSelected) TextPrimary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { avatarColorHex = hex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    // AI MODEL PREFERENCES SECTION
                    Text(
                        text = "Engine Co-processor Settings",
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        color = SpacePrimary
                    )

                    // Preferred Model Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Default Co-processor Model", fontSize = 12.sp, color = TextSecondary)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            modelOptions.forEach { model ->
                                val isSelected = preferredModel == model
                                val chipBg = if (isSelected) SpacePrimary else SpaceSurface
                                val chipText = if (isSelected) Color.White else TextSecondary
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(chipBg)
                                        .clickable { preferredModel = model }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = model.replace("gemini-", ""),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = chipText
                                    )
                                }
                            }
                        }
                    }

                    // Temperature Slider
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val tempDescription = when {
                            temperature < 0.35f -> "Precise / Analytical / Structured"
                            temperature < 0.75f -> "Balanced / Logical"
                            else -> "Creative / Abstract / Artistic"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Creativity Index (Temp)", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                text = String.format("%.2f", temperature),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpacePrimary
                            )
                        }
                        Slider(
                            value = temperature,
                            onValueChange = { temperature = it },
                            valueRange = 0.0f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = SpacePrimary,
                                activeTrackColor = SpacePrimary
                            )
                        )
                        Text(
                            text = "Mode: $tempDescription",
                            fontSize = 11.sp,
                            color = SpaceSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Custom System Instruction Prompt
                    OutlinedTextField(
                        value = systemInstruction,
                        onValueChange = { systemInstruction = it },
                        label = { Text("Core System Instruction") },
                        placeholder = { Text("e.g. Speak like a cyber-tech consultant...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Save Action Button
                    Button(
                        onClick = {
                            val updatedProfile = UserProfile(
                                email = "khimrans1@gmail.com",
                                name = name,
                                preferredModel = preferredModel,
                                temperature = temperature,
                                systemInstruction = systemInstruction,
                                avatarColorHex = avatarColorHex,
                                bio = bio
                            )
                            viewModel.saveUserProfile(updatedProfile)
                            scope.launch {
                                snackbarHostState.showSnackbar("Relasc Neural settings synchronized successfully!")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SpacePrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Sync settings")
                            Text("Synchronize Settings", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}
