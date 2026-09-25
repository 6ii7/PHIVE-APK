package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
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
import com.example.phive.data.PhiveRepository
import com.example.phive.model.LeaderboardEntry
import com.example.phive.ui.components.UserAvatar
import com.example.phive.ui.theme.*

@Composable
fun LeaderboardScreen(
    onUserClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "UI/UX Designer", "Frontend Engineer", "Data Expert")

    val leaderboardEntries = remember(selectedCategory) {
        PhiveRepository.getLeaderboard(if (selectedCategory == "All") null else selectedCategory)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Hero Header
        Surface(
            color = DarkBlue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GoldLeaderboard,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Student Leaderboard",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
                Text(
                    text = "Rankings based on project completions, reviews & skill endorsements",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RedGlow,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White.copy(alpha = 0.15f),
                                labelColor = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp).testTag("leaderboard_cat_$cat")
                        )
                    }
                }
            }
        }

        // Leaderboard List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(leaderboardEntries, key = { it.user.id }) { entry ->
                val medalColor = when (entry.rank) {
                    1 -> GoldLeaderboard
                    2 -> SilverLeaderboard
                    3 -> BronzeLeaderboard
                    else -> DarkBlue
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (entry.rank <= 3) 3.dp else 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_entry_${entry.user.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Rank Badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.rank <= 3) medalColor.copy(alpha = 0.2f) else SoftBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (entry.rank <= 3) medalColor else DarkBlue
                                )
                            }

                            UserAvatar(name = entry.user.fullName, size = 42, colorIndex = entry.user.avatarColorIndex)

                            Column {
                                Text(
                                    text = entry.user.fullName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = entry.expertise,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = entry.user.university,
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        // Points
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = GoldLeaderboard,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "%,d".format(entry.points),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "points",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
