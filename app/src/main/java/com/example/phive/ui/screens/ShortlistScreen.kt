package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.model.*
import com.example.phive.ui.components.StatusBadge
import com.example.phive.ui.components.UserAvatar
import com.example.phive.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortlistScreen(
    projectId: Long,
    projectTitle: String,
    individualApplicants: List<IndividualApplicant>,
    teamApplicants: List<TeamApplicant>,
    onBackClick: () -> Unit,
    onUpdateStatus: (applicantId: Long, isTeam: Boolean, status: ApplicantStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val indList = remember(individualApplicants, projectId) {
        individualApplicants.filter { it.projectId == projectId }
    }
    val teamList = remember(teamApplicants, projectId) {
        teamApplicants.filter { it.projectId == projectId }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Candidate Shortlist", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(projectTitle, fontSize = 12.sp, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("shortlist_back")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceCard,
                contentColor = DarkBlue
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Individual (${indList.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    modifier = Modifier.testTag("shortlist_indiv_tab")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Teams / Party (${teamList.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    modifier = Modifier.testTag("shortlist_team_tab")
                )
            }

            if (selectedTab == 0) {
                if (indList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No individual applicants yet.", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(indList, key = { it.id }) { app ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("indiv_applicant_${app.id}")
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            UserAvatar(name = app.user.fullName, size = 42, colorIndex = app.user.avatarColorIndex)
                                            Column {
                                                Text(app.user.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("Applied for: ${app.appliedRole}", fontSize = 12.sp, color = DarkBlue, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        StatusBadge(status = app.status.name)
                                    }

                                    Surface(
                                        color = LightBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Cover Letter:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                            Text(app.coverLetter, fontSize = 13.sp, color = TextPrimary, lineHeight = 18.sp)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(app.id, false, ApplicantStatus.Shortlisted) },
                                            modifier = Modifier.weight(1f).testTag("shortlist_action_${app.id}"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Shortlist", fontSize = 12.sp)
                                        }

                                        Button(
                                            onClick = { onUpdateStatus(app.id, false, ApplicantStatus.Accepted) },
                                            modifier = Modifier.weight(1.2f).testTag("accept_action_${app.id}"),
                                            colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Accept / Hire", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        TextButton(
                                            onClick = { onUpdateStatus(app.id, false, ApplicantStatus.Rejected) },
                                            modifier = Modifier.testTag("reject_action_${app.id}")
                                        ) {
                                            Text("Decline", fontSize = 12.sp, color = RedGlow)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (teamList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No team applications yet.", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(teamList, key = { it.id }) { teamApp ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("team_applicant_${teamApp.id}")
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
                                        Column {
                                            Text("Team: ${teamApp.team.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text("Leader: ${teamApp.team.leaderName} (${teamApp.team.members.size} members)", fontSize = 12.sp, color = TextSecondary)
                                        }
                                        StatusBadge(status = teamApp.status.name)
                                    }

                                    Surface(
                                        color = LightBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Team Proposal:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                            Text(teamApp.coverLetter, fontSize = 13.sp, color = TextPrimary, lineHeight = 18.sp)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(teamApp.id, true, ApplicantStatus.Shortlisted) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Shortlist", fontSize = 12.sp)
                                        }

                                        Button(
                                            onClick = { onUpdateStatus(teamApp.id, true, ApplicantStatus.Accepted) },
                                            modifier = Modifier.weight(1.2f),
                                            colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Hire Team", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        TextButton(
                                            onClick = { onUpdateStatus(teamApp.id, true, ApplicantStatus.Rejected) }
                                        ) {
                                            Text("Decline", fontSize = 12.sp, color = RedGlow)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
