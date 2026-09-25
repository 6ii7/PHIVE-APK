package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import com.example.phive.ui.components.SkillChip
import com.example.phive.ui.components.StatusBadge
import com.example.phive.ui.components.UserAvatar
import com.example.phive.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    project: Project,
    currentUser: User,
    isWishlisted: Boolean,
    userTeams: List<Team>,
    individualApplicants: List<IndividualApplicant>,
    teamApplicants: List<TeamApplicant>,
    onBackClick: () -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onApplyIndividual: (projectId: Long, role: String, coverLetter: String) -> Unit,
    onApplyTeam: (projectId: Long, teamId: Long, coverLetter: String) -> Unit,
    onReviewApplicantsClick: (Long) -> Unit,
    onStatusChange: (Long, ProjectStatus) -> Unit,
    onFinishWithReview: (Long, Long, Int, String) -> Unit,
    onChatWithLecturer: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showApplySheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }

    val isOwner = currentUser.id == project.userId
    val isStudent = currentUser.role == UserRole.Student

    val myIndividualApp = individualApplicants.find { it.projectId == project.id && it.user.id == currentUser.id }
    val myTeamApp = teamApplicants.find { it.projectId == project.id && userTeams.any { t -> t.id == it.team.id } }
    val hasApplied = myIndividualApp != null || myTeamApp != null

    val totalApplicants = individualApplicants.count { it.projectId == project.id } +
            teamApplicants.count { it.projectId == project.id }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Project Details", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onWishlistToggle(project.id) },
                        modifier = Modifier.testTag("detail_wishlist_button")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isWishlisted) RedGlow else TextPrimary
                        )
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (isStudent) {
                        if (hasApplied) {
                            val statusName = myIndividualApp?.status?.name ?: myTeamApp?.status?.name ?: "Applied"
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("apply_disabled_button"),
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = GreenSuccessBg,
                                    disabledContentColor = GreenSuccess
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Application Status: $statusName", fontWeight = FontWeight.Bold)
                            }
                        } else if (project.status == ProjectStatus.Hiring) {
                            Button(
                                onClick = { showApplySheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("open_apply_sheet_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = RedGlow),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Apply to Project", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Project is ${project.status.name}")
                            }
                        }
                    } else if (isOwner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onReviewApplicantsClick(project.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("owner_review_applicants_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Review Applicants ($totalApplicants)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            if (project.status == ProjectStatus.Ongoing) {
                                Button(
                                    onClick = { showFinishDialog = true },
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("finish_project_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Finish", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Title & Badges
            Card(
                shape = RoundedCornerShape(14.dp),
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
                        StatusBadge(status = project.status.name)
                        Text(
                            text = "Level: ${project.levelApplicant}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = project.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )

                    // Lecturer card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(LightBackground)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(name = project.lecturerName, size = 40, colorIndex = 1)
                            Column {
                                Text(
                                    text = project.lecturerName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Faculty Project Lead",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (!isOwner) {
                            OutlinedButton(
                                onClick = { onChatWithLecturer(project.userId) },
                                modifier = Modifier.testTag("chat_lecturer_button"),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Chat", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Compensation & Terms Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Compensation & Terms",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Salary Info
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (project.salary) GreenSuccessBg.copy(alpha = 0.4f) else LightBackground)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Reward / Salary", fontSize = 11.sp, color = TextSecondary)
                                if (project.salary && project.salaryAmount > 0) {
                                    Text(
                                        text = "Rp %,d".format(project.salaryAmount).replace(',', '.'),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GreenSuccess
                                    )
                                    Text("Per ${project.paymentType}", fontSize = 11.sp, color = TextSecondary)
                                } else {
                                    Text("Unpaid", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                            }
                        }

                        // Certificate Info
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (project.certificate) SoftBlue else LightBackground)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Certification", fontSize = 11.sp, color = TextSecondary)
                                Text(
                                    text = if (project.certificate) "Official Certificate" else "None",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (project.certificate) DarkBlue else TextSecondary
                                )
                                Text("For portfolio", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }

                    // Max Team & Application Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Applicant Type: ${project.applicantType}",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Max Capacity: ${project.maxPerson} persons",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Roles Needed
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Roles Required",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (project.uiUxDesigner) SkillChip("UI/UX Designer", isSelected = true)
                        if (project.frontEndEngineer) SkillChip("Frontend", isSelected = true)
                        if (project.backEndEngineer) SkillChip("Backend", isSelected = true)
                        if (project.dataExpert) SkillChip("Data Expert", isSelected = true)
                    }
                }
            }

            // Description
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "About the Project",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = project.description,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                }
            }

            // Requirements
            if (project.requirements.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Requirements",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        project.requirements.forEach { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = DarkBlue,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Text(
                                    text = req,
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Skills Needed
            if (project.skills.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Skills Needed",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            project.skills.forEach { skill ->
                                SkillChip(text = skill)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet for Applying
    if (showApplySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApplySheet = false }
        ) {
            var applyType by remember { mutableStateOf("Individual") }
            var selectedRole by remember { mutableStateOf(currentUser.expertise) }
            var coverLetter by remember { mutableStateOf("") }
            var selectedTeamId by remember { mutableStateOf(userTeams.firstOrNull()?.id ?: 0L) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Apply to ${project.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Select Application Type
                if (project.applicantType.contains("Team", ignoreCase = true) && userTeams.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = applyType == "Individual",
                            onClick = { applyType = "Individual" },
                            label = { Text("As Individual") },
                            modifier = Modifier.weight(1f).testTag("apply_as_individual_chip")
                        )
                        FilterChip(
                            selected = applyType == "Team",
                            onClick = { applyType = "Team" },
                            label = { Text("As Team / Party") },
                            modifier = Modifier.weight(1f).testTag("apply_as_team_chip")
                        )
                    }
                }

                if (applyType == "Individual") {
                    Text("Select Your Role for This Project", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    val availableRoles = listOf("UI/UX Designer", "Frontend Engineer", "Backend Engineer", "Data Expert")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableRoles.take(2).forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableRoles.drop(2).forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role, fontSize = 11.sp) }
                            )
                        }
                    }
                } else {
                    Text("Select Your Party", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    userTeams.forEach { t ->
                        FilterChip(
                            selected = selectedTeamId == t.id,
                            onClick = { selectedTeamId = t.id },
                            label = { Text("${t.name} (${t.members.size} members)") }
                        )
                    }
                }

                OutlinedTextField(
                    value = coverLetter,
                    onValueChange = { coverLetter = it },
                    label = { Text("Why are you a great fit? (Cover Letter)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("apply_cover_letter_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        if (applyType == "Individual") {
                            onApplyIndividual(
                                project.id,
                                selectedRole,
                                coverLetter.ifBlank { "Excited to collaborate on this project!" }
                            )
                        } else {
                            onApplyTeam(
                                project.id,
                                selectedTeamId,
                                coverLetter.ifBlank { "Our squad is ready to build this project!" }
                            )
                        }
                        showApplySheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_application_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RedGlow),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Submit Application", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Finish Project & Review Dialog
    if (showFinishDialog) {
        var rating by remember { mutableStateOf(5) }
        var reviewText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Complete Project & Review") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Review the participating student team performance:", fontSize = 13.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = GoldLeaderboard
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Feedback & Certificate Recommendation") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onFinishWithReview(project.id, 1L, rating, reviewText.ifBlank { "Excellent collaboration and high quality delivery." })
                        showFinishDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue)
                ) {
                    Text("Finish & Publish Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
