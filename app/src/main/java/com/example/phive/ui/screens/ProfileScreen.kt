package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.phive.model.*
import com.example.phive.ui.components.ProjectCard
import com.example.phive.ui.components.SkillChip
import com.example.phive.ui.components.StatusBadge
import com.example.phive.ui.components.UserAvatar
import com.example.phive.ui.theme.*

@Composable
fun ProfileScreen(
    user: User,
    skills: List<String>,
    experiences: List<Experience>,
    reviews: List<ProjectReview>,
    projects: List<Project>,
    wishlistIds: Set<Long>,
    onProjectClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onUpdateProfile: (
        firstName: String,
        lastName: String,
        expertise: String,
        university: String,
        faculty: String,
        major: String,
        location: String,
        bio: String,
        isOpenHired: Boolean,
        skills: List<String>
    ) -> Unit,
    onAddExperience: (projectName: String, role: String, period: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddExpDialog by remember { mutableStateOf(false) }

    val userReviews = remember(reviews, user) {
        reviews.filter { it.studentId == user.id }
    }

    val wishlistedProjects = remember(projects, wishlistIds) {
        projects.filter { wishlistIds.contains(it.id) }
    }

    val userProjects = remember(projects, user) {
        if (user.role == UserRole.Lecturer) {
            projects.filter { it.userId == user.id }
        } else {
            projects.filter { it.id == 1L || it.id == 3L || it.id == 6L }
        }
    }

    val tabs = if (user.role == UserRole.Student) {
        listOf("About & Skills", "Projects", "Wishlist (${wishlistedProjects.size})", "Reviews (${userReviews.size})")
    } else {
        listOf("About", "My Projects (${userProjects.size})")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // User Profile Header Card
        Surface(
            color = SurfaceCard,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            name = user.fullName,
                            size = 64,
                            colorIndex = user.avatarColorIndex
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = user.fullName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "@${user.tagname}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(status = user.role.name)
                                if (user.isOpenHired && user.role == UserRole.Student) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(GreenSuccessBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Open for Hire",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreenSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("edit_profile_button"),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }
                }

                // University & Faculty meta
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightBackground)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(user.university, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${user.faculty} • ${user.major}", fontSize = 11.sp, color = TextSecondary)
                    }
                    Text(user.location, fontSize = 11.sp, color = TextMuted)
                }

                // Tabs Navigation
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SurfaceCard,
                    contentColor = DarkBlue,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("profile_tab_$index")
                        )
                    }
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                // About & Skills & Experiences
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Bio
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("About", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    text = user.biography.ifBlank { "No biography added yet." },
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }

                    // Cloud Backend Status (Supabase replaces AWS)
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            modifier = Modifier.fillMaxWidth().testTag("supabase_status_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF3ECF8E)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("S", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                        }
                                        Text(
                                            text = "Cloud Backend: Supabase",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFE8F8F0))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (com.example.phive.data.SupabaseClient.isConfigured) "Connected" else "Supabase Ready",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E824C)
                                        )
                                    }
                                }

                                Text(
                                    text = "Supabase PostgreSQL & Storage are active (superseding legacy AWS S3 and RDS).",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    lineHeight = 17.sp
                                )

                                Surface(
                                    color = LightBackground,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Endpoint: ${com.example.phive.data.SupabaseClient.supabaseUrl}",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Storage: ${com.example.phive.data.SupabaseClient.storageBucket} (replaces AWS S3)",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Currency: KES (Kenya Shillings)",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Production Security: HTTPS enforced, allowBackup=false, R8 protected",
                                            fontSize = 10.sp,
                                            color = GreenSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Skills
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Skills & Expertise", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    skills.forEach { skill ->
                                        SkillChip(text = skill)
                                    }
                                }
                            }
                        }
                    }

                    // Experience
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Experience & Projects", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    IconButton(
                                        onClick = { showAddExpDialog = true },
                                        modifier = Modifier.size(28.dp).testTag("add_experience_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = DarkBlue)
                                    }
                                }

                                if (experiences.isEmpty()) {
                                    Text("No experiences listed.", fontSize = 12.sp, color = TextMuted)
                                } else {
                                    experiences.forEach { exp ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .padding(top = 6.dp)
                                                    .clip(CircleShape)
                                                    .background(DarkBlue)
                                            )
                                            Column {
                                                Text(exp.projectName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text(exp.projectRole, fontSize = 12.sp, color = TextSecondary)
                                                Text(exp.period, fontSize = 11.sp, color = TextMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Projects List
                if (userProjects.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No projects yet", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(userProjects, key = { it.id }) { proj ->
                            ProjectCard(
                                project = proj,
                                isWishlisted = wishlistIds.contains(proj.id),
                                onProjectClick = onProjectClick,
                                onWishlistToggle = onWishlistToggle
                            )
                        }
                    }
                }
            }
            2 -> {
                // Wishlist (Students)
                if (wishlistedProjects.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No wishlisted projects yet", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(wishlistedProjects, key = { it.id }) { proj ->
                            ProjectCard(
                                project = proj,
                                isWishlisted = true,
                                onProjectClick = onProjectClick,
                                onWishlistToggle = onWishlistToggle
                            )
                        }
                    }
                }
            }
            3 -> {
                // Reviews
                if (userReviews.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No reviews yet", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(userReviews, key = { it.id }) { rev ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(rev.projectTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Row {
                                            (1..rev.rating).forEach {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = GoldLeaderboard,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(rev.comment, fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp)
                                    Text("Reviewed by ${rev.reviewerName} • ${rev.date}", fontSize = 11.sp, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        var firstName by remember { mutableStateOf(user.firstName) }
        var lastName by remember { mutableStateOf(user.lastName) }
        var expertise by remember { mutableStateOf(user.expertise) }
        var university by remember { mutableStateOf(user.university) }
        var faculty by remember { mutableStateOf(user.faculty) }
        var major by remember { mutableStateOf(user.major) }
        var location by remember { mutableStateOf(user.location) }
        var bio by remember { mutableStateOf(user.biography) }
        var isOpenHired by remember { mutableStateOf(user.isOpenHired) }
        var skillsText by remember { mutableStateOf(skills.joinToString(", ")) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("First Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text("Last Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expertise,
                        onValueChange = { expertise = it },
                        label = { Text("Expertise (e.g. Frontend Engineer)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = university,
                        onValueChange = { university = it },
                        label = { Text("University") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = faculty,
                        onValueChange = { faculty = it },
                        label = { Text("Faculty") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = major,
                        onValueChange = { major = it },
                        label = { Text("Major") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Biography") },
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                    OutlinedTextField(
                        value = skillsText,
                        onValueChange = { skillsText = it },
                        label = { Text("Skills (comma-separated)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (user.role == UserRole.Student) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(checked = isOpenHired, onCheckedChange = { isOpenHired = it })
                            Text("Open for Hire", fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedSkills = skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        onUpdateProfile(
                            firstName,
                            lastName,
                            expertise,
                            university,
                            faculty,
                            major,
                            location,
                            bio,
                            isOpenHired,
                            parsedSkills
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Experience Dialog
    if (showAddExpDialog) {
        var expProjectName by remember { mutableStateOf("") }
        var expRole by remember { mutableStateOf("") }
        var expPeriod by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddExpDialog = false },
            title = { Text("Add Experience") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expProjectName,
                        onValueChange = { expProjectName = it },
                        label = { Text("Project / Company Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expRole,
                        onValueChange = { expRole = it },
                        label = { Text("Role (e.g. Lead Designer)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expPeriod,
                        onValueChange = { expPeriod = it },
                        label = { Text("Period (e.g. Jan 2023 - Present)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (expProjectName.isNotBlank()) {
                            onAddExperience(expProjectName, expRole, expPeriod)
                            showAddExpDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue)
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddExpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
