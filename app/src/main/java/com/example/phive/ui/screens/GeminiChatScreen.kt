package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.data.GeminiMessage
import com.example.phive.data.GeminiRole
import com.example.phive.data.GeminiService
import com.example.phive.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiChatScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRole by remember { mutableStateOf(GeminiRole.GENERAL_MENTOR) }
    var conversation by remember {
        mutableStateOf(
            listOf(
                GeminiMessage(
                    id = 1L,
                    sender = "model",
                    text = "Welcome to **Equifidy AI**! I'm your collegiate freelance advisor. Ask me to draft proposals, calculate fair KES rates, review system architecture, or optimize your party for projects.",
                    timestamp = "Now",
                    modelUsed = selectedRole.model
                )
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(conversation.size, isGenerating) {
        if (conversation.isNotEmpty()) {
            listState.animateScrollToItem(conversation.size - 1)
        }
    }

    val starterSuggestions = remember(selectedRole) {
        when (selectedRole) {
            GeminiRole.GENERAL_MENTOR -> listOf(
                "How do I price a mobile freelance project in KES?",
                "What skills are high in demand on Equifidy?",
                "How can our party win faculty projects?"
            )
            GeminiRole.PROPOSAL_CRAFTER -> listOf(
                "Write a winning cover letter for a Frontend Engineer gig",
                "Draft a team bid for KES 90,000 web redesign",
                "Create a pitch highlighting Figma & Vue experience"
            )
            GeminiRole.TECH_ARCHITECT -> listOf(
                "Design a clean Supabase schema for project tracking",
                "Review best practices for state management in Compose",
                "Recommend REST vs WebSocket for real-time monitoring"
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EquifidyGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text("Equifidy AI Chatbot", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Model: ${selectedRole.model}",
                                fontSize = 11.sp,
                                color = EquifidyPurpleLight
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("gemini_back")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            Surface(
                color = SurfaceCard,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Input Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Ask Gemini anything...", color = TextMuted) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gemini_input"),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = LightBackground,
                                unfocusedContainerColor = LightBackground,
                                focusedBorderColor = EquifidyPurple,
                                unfocusedBorderColor = BorderLight
                            ),
                            maxLines = 4,
                            enabled = !isGenerating
                        )

                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank() && !isGenerating) {
                                    val prompt = inputText.trim()
                                    inputText = ""
                                    val userMsg = GeminiMessage(
                                        id = System.currentTimeMillis(),
                                        sender = "user",
                                        text = prompt
                                    )
                                    val updatedHistory = conversation + userMsg
                                    conversation = updatedHistory
                                    isGenerating = true

                                    coroutineScope.launch {
                                        val result = GeminiService.sendMessage(
                                            history = updatedHistory,
                                            userPrompt = prompt,
                                            role = selectedRole
                                        )
                                        val responseText = result.getOrDefault("Sorry, I could not process that request.")
                                        conversation = conversation + GeminiMessage(
                                            id = System.currentTimeMillis(),
                                            sender = "model",
                                            text = responseText,
                                            modelUsed = selectedRole.model
                                        )
                                        isGenerating = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (inputText.isNotBlank() && !isGenerating) EquifidyPurple else Color(0xFFCBD5E1))
                                .testTag("gemini_send_button"),
                            enabled = inputText.isNotBlank() && !isGenerating
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            // Role Selector Chips
            Surface(
                color = SurfaceCard,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "SELECT AI SPECIALIST ROLE:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeminiRole.values().forEach { role ->
                            val isSelected = selectedRole == role
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedRole = role },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (role) {
                                            GeminiRole.GENERAL_MENTOR -> Icons.Default.Psychology
                                            GeminiRole.PROPOSAL_CRAFTER -> Icons.Default.Speed
                                            GeminiRole.TECH_ARCHITECT -> Icons.Default.Terminal
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Column {
                                        Text(role.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(role.model, fontSize = 9.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextMuted)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EquifidyPurple,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = LightBackground
                                ),
                                modifier = Modifier.testTag("gemini_role_${role.name}")
                            )
                        }
                    }
                }
            }

            // Quick Prompt Suggestions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                starterSuggestions.forEach { suggestion ->
                    SuggestionChip(
                        onClick = {
                            inputText = suggestion
                        },
                        label = { Text(suggestion, fontSize = 11.sp) },
                        shape = RoundedCornerShape(16.dp),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = SurfaceCard,
                            labelColor = EquifidyPurple
                        )
                    )
                }
            }

            // Conversation Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
            ) {
                items(conversation, key = { it.id }) { msg ->
                    val isUser = msg.sender == "user"

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        if (!isUser) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(EquifidyGradient),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                                Text(
                                    text = "Equifidy AI (${msg.modelUsed ?: selectedRole.model})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EquifidyPurple
                                )
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isUser) 16.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) EquifidyPurple else SurfaceCard
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 1.dp else 2.dp),
                            modifier = Modifier.widthIn(max = 320.dp).testTag("chat_bubble_${msg.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isUser) Color.White else TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Text(
                            text = msg.timestamp,
                            fontSize = 10.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                        )
                    }
                }

                if (isGenerating) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = EquifidyPurple
                            )
                            Text(
                                text = "Equifidy AI is thinking (${selectedRole.model})...",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }
    }
}
