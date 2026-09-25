package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.model.*
import com.example.phive.ui.components.StatusBadge
import com.example.phive.ui.theme.*

@Composable
fun ProjectBoxScreen(
    currentUser: User,
    projects: List<Project>,
    individualApplicants: List<IndividualApplicant>,
    teamApplicants: List<TeamApplicant>,
    userTeams: List<Team>,
    onProjectClick: (Long) -> Unit,
    onReviewApplicantsClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentUser.role == UserRole.Lecturer) {
        LecturerProjectBox(
            lecturer = currentUser,
            projects = projects,
            individualApplicants = individualApplicants,
            teamApplicants = teamApplicants,
            onProjectClick = onProjectClick,
            onReviewApplicantsClick = onReviewApplicantsClick,
            modifier = modifier
        )
    } else {
        StudentProjectBox(
            student = currentUser,
            projects = projects,
            individualApplicants = individualApplicants,
            teamApplicants = teamApplicants,
            userTeams = userTeams,
            onProjectClick = onProjectClick,
            modifier = modifier
        )
    }
}

@Composable
fun LecturerProjectBox(
    lecturer: User,
    projects: List<Project>,
    individualApplicants: List<IndividualApplicant>,
    teamApplicants: List<TeamApplicant>,
    onProjectClick: (Long) -> Unit,
    onReviewApplicantsClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val myProjects = remember(projects, lecturer) {
        projects.filter { it.userId == lecturer.id }
    }

    val tabs = listOf("Hiring", "Ongoing", "Finished")
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val filteredProjects = remember(myProjects, selectedTabIndex) {
        when (selectedTabIndex) {
            0 -> myProjects.filter { it.status == ProjectStatus.Hiring }
            1 -> myProjects.filter { it.status == ProjectStatus.Ongoing }
            else -> myProjects.filter { it.status == ProjectStatus.Finished }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Section Header
        Surface(
            color = SurfaceCard,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "Lecturer Project Box",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = "Manage recruitment, review candidates & track projects",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )

                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = SurfaceCard,
                    contentColor = DarkBlue
                ) {
                    tabs.forEachIndexed { index, title ->
                        val count = when (index) {
                            0 -> myProjects.count { it.status == ProjectStatus.Hiring }
                            1 -> myProjects.count { it.status == ProjectStatus.Ongoing }
                            else -> myProjects.count { it.status == ProjectStatus.Finished }
                        }
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = "$title ($count)",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("lecturer_box_tab_$title")
                        )
                    }
                }
            }
        }

        // Projects List
        if (filteredProjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No projects in ${tabs[selectedTabIndex]}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProjects, key = { it.id }) { proj ->
                    val applicantCount = individualApplicants.count { it.projectId == proj.id } +
                            teamApplicants.count { it.projectId == proj.id }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("project_box_card_${proj.id}")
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
                                StatusBadge(status = proj.status.name)
                                Text(
                                    text = "$applicantCount applicants",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (applicantCount > 0) DarkBlue else TextMuted
                                )
                            }

                            Text(
                                text = proj.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            Text(
                                text = proj.description,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            HorizontalDivider(color = BorderLight)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onProjectClick(proj.id) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Details", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = { onReviewApplicantsClick(proj.id) },
                                    modifier = Modifier.weight(1.3f).testTag("box_review_button_${proj.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Candidates ($applicantCount)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentProjectBox(
    student: User,
    projects: List<Project>,
    individualApplicants: List<IndividualApplicant>,
    teamApplicants: List<TeamApplicant>,
    userTeams: List<Team>,
    onProjectClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val myIndivApps = individualApplicants.filter { it.user.id == student.id }
    val myTeamIds = userTeams.map { it.id }.toSet()
    val myTeamApps = teamApplicants.filter { myTeamIds.contains(it.team.id) }

    val tabs = listOf("Applied", "Accepted", "Rejected")
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Combined applications
    data class StudentAppItem(
        val projectId: Long,
        val projectTitle: String,
        val lecturerName: String,
        val isTeam: Boolean,
        val roleOrTeamName: String,
        val status: ApplicantStatus,
        val date: String
    )

    val allMyApps = remember(myIndivApps, myTeamApps, projects) {
        val list = mutableListOf<StudentAppItem>()
        myIndivApps.forEach { ia ->
            val p = projects.find { it.id == ia.projectId }
            list.add(
                StudentAppItem(
                    projectId = ia.projectId,
                    projectTitle = p?.title ?: "Project #${ia.projectId}",
                    lecturerName = p?.lecturerName ?: "Faculty",
                    isTeam = false,
                    roleOrTeamName = ia.appliedRole,
                    status = ia.status,
                    date = ia.appliedAt
                )
            )
        }
        myTeamApps.forEach { ta ->
            val p = projects.find { it.id == ta.projectId }
            list.add(
                StudentAppItem(
                    projectId = ta.projectId,
                    projectTitle = p?.title ?: "Project #${ta.projectId}",
                    lecturerName = p?.lecturerName ?: "Faculty",
                    isTeam = true,
                    roleOrTeamName = "Team ${ta.team.name}",
                    status = ta.status,
                    date = ta.appliedAt
                )
            )
        }
        list
    }

    val filteredApps = remember(allMyApps, selectedTabIndex) {
        when (selectedTabIndex) {
            0 -> allMyApps.filter { it.status == ApplicantStatus.Waiting || it.status == ApplicantStatus.Shortlisted }
            1 -> allMyApps.filter { it.status == ApplicantStatus.Accepted }
            else -> allMyApps.filter { it.status == ApplicantStatus.Rejected }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        Surface(
            color = SurfaceCard,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "My Project Applications",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = "Track your individual & party freelance submissions",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )

                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = SurfaceCard,
                    contentColor = DarkBlue
                ) {
                    tabs.forEachIndexed { index, title ->
                        val count = when (index) {
                            0 -> allMyApps.count { it.status == ApplicantStatus.Waiting || it.status == ApplicantStatus.Shortlisted }
                            1 -> allMyApps.count { it.status == ApplicantStatus.Accepted }
                            else -> allMyApps.count { it.status == ApplicantStatus.Rejected }
                        }
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = "$title ($count)",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("student_box_tab_$title")
                        )
                    }
                }
            }
        }

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No ${tabs[selectedTabIndex].lowercase()} projects found.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredApps, key = { "${it.projectId}_${it.roleOrTeamName}" }) { item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_app_card_${item.projectId}")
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
                                StatusBadge(status = item.status.name)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (item.isTeam) Icons.Default.Group else Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = TextSecondary
                                    )
                                    Text(
                                        text = item.roleOrTeamName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkBlue
                                    )
                                }
                            }

                            Text(
                                text = item.projectTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )

                            Text(
                                text = "Lecturer: ${item.lecturerName}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            Button(
                                onClick = { onProjectClick(item.projectId) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("View Project Details", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
