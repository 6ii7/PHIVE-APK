package com.example.phive.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.R
import com.example.phive.model.*
import com.example.phive.ui.theme.*

@Composable
fun EquifidyLogo(
    modifier: Modifier = Modifier,
    iconSize: Int = 30,
    fontSize: Int = 19
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_equifidy_logo),
            contentDescription = "Equifidy",
            modifier = Modifier
                .size(iconSize.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Text(
            text = "equifidy",
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            fontSize = fontSize.sp,
            color = Color.White
        )
    }
}

@Composable
fun UserAvatar(
    name: String,
    modifier: Modifier = Modifier,
    colorIndex: Int = 0,
    size: Int = 40
) {
    val color = AvatarColors[colorIndex % AvatarColors.size]
    val initials = name.trim().split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercase() }
        .joinToString("")
        .ifEmpty { "U" }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.4).sp
        )
    }
}

@Composable
fun SkillChip(
    text: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val bg = if (isSelected) EquifidyPurple else EquifidyPurpleContainer
    val textColor = if (isSelected) Color.White else EquifidyPurple

    val baseModifier = modifier
        .clip(RoundedCornerShape(16.dp))
        .background(bg)

    val finalModifier = if (onClick != null) {
        baseModifier.clickable { onClick() }
    } else {
        baseModifier
    }

    Box(
        modifier = finalModifier.padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "hiring", "waiting" -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
        "ongoing", "shortlisted" -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        "accepted", "finished" -> Pair(GreenSuccessBg, GreenSuccess)
        "rejected", "bail out" -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
        else -> Pair(Color(0xFFEEEEEE), Color(0xFF424242))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhiveTopBar(
    currentUser: User,
    allUsers: List<User>,
    unreadNotifCount: Int,
    onUserSwitched: (User) -> Unit,
    onInboxClick: () -> Unit,
    onGeminiClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showUserMenu by remember { mutableStateOf(false) }

    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = EquifidyDark,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        title = {
            EquifidyLogo()
        },
        actions = {
            // Gemini AI Chatbot Launcher Icon
            if (onGeminiClick != null) {
                IconButton(
                    onClick = onGeminiClick,
                    modifier = Modifier.testTag("topbar_gemini_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(EquifidyGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Equifidy AI Chatbot",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // User Switcher Chip
            Box {
                FilterChip(
                    selected = true,
                    onClick = { showUserMenu = true },
                    modifier = Modifier.testTag("user_switcher_chip"),
                    label = {
                        Text(
                            text = "${currentUser.role.name}: ${currentUser.firstName}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    leadingIcon = {
                        UserAvatar(
                            name = currentUser.fullName,
                            size = 18,
                            colorIndex = currentUser.avatarColorIndex
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Switch Persona",
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White.copy(alpha = 0.15f),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        selectedTrailingIconColor = Color.White
                    )
                )

                DropdownMenu(
                    expanded = showUserMenu,
                    onDismissRequest = { showUserMenu = false },
                    modifier = Modifier.background(SurfaceCard)
                ) {
                    Text(
                        text = "Switch Demo Persona",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    HorizontalDivider()
                    allUsers.forEach { user ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = "${user.fullName} (${user.role.name})",
                                        fontWeight = if (user.id == currentUser.id) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = user.expertise,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            },
                            leadingIcon = {
                                UserAvatar(
                                    name = user.fullName,
                                    size = 28,
                                    colorIndex = user.avatarColorIndex
                                )
                            },
                            onClick = {
                                onUserSwitched(user)
                                showUserMenu = false
                            },
                            modifier = Modifier.testTag("switch_user_${user.id}")
                        )
                    }
                }
            }

            // Inbox Icon with Unread Badge
            IconButton(
                onClick = onInboxClick,
                modifier = Modifier.testTag("topbar_inbox_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotifCount > 0) {
                            Badge(
                                containerColor = EquifidyPink,
                                contentColor = Color.White
                            ) {
                                Text(unreadNotifCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Inbox Notifications"
                    )
                }
            }
        }
    )
}

@Composable
fun ProjectCard(
    project: Project,
    isWishlisted: Boolean,
    onProjectClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProjectClick(project.id) }
            .testTag("project_card_${project.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Lecturer & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserAvatar(name = project.lecturerName, size = 32, colorIndex = 1)
                    Column {
                        Text(
                            text = project.lecturerName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Text(
                            text = project.createdAt,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(status = project.status.name)
                    IconButton(
                        onClick = { onWishlistToggle(project.id) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("wishlist_button_${project.id}")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark Project",
                            tint = if (isWishlisted) EquifidyPink else TextMuted
                        )
                    }
                }
            }

            // Project Title
            Text(
                text = project.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Description snippet
            Text(
                text = project.description,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Compensation & Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Salary badge
                if (project.salary && project.salaryAmount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = GreenSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "KES %,d".format(project.salaryAmount),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenSuccess
                        )
                        Text(
                            text = "/ ${project.paymentType}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                } else if (project.certificate) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = EquifidyPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Certificate Included",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EquifidyPurple
                        )
                    }
                }

                // Type badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = project.applicantType,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }

            // Skills row
            if (project.skills.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    project.skills.take(3).forEach { skill ->
                        SkillChip(text = skill)
                    }
                    if (project.skills.size > 3) {
                        Text(
                            text = "+${project.skills.size - 3}",
                            fontSize = 11.sp,
                            color = TextMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}
