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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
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
import com.example.phive.model.Team
import com.example.phive.model.User
import com.example.phive.model.UserRole
import com.example.phive.ui.components.StatusBadge
import com.example.phive.ui.components.UserAvatar
import com.example.phive.ui.theme.*

@Composable
fun PartyScreen(
    currentUser: User,
    allUsers: List<User>,
    teams: List<Team>,
    onCreateTeam: (name: String, description: String, lookingFor: String) -> Unit,
    onInviteMember: (teamId: Long, user: User, roleInTeam: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf<Long?>(null) }

    val myTeam = teams.find { it.leaderId == currentUser.id || it.members.any { m -> m.userId == currentUser.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Top Header
        Surface(
            color = SurfaceCard,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Student Party & Teams",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Team up with peers to apply for multi-role projects",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                if (myTeam == null && currentUser.role == UserRole.Student) {
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RedGlow),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("create_party_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Party", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (myTeam == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SoftBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = DarkBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Text(
                        text = "You are not in a Party yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Create a Party to assemble designers, frontend engineers, backend devs, and data experts to bid on big projects.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    if (currentUser.role == UserRole.Student) {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Create Your First Party")
                        }
                    }
                }
            }
        } else {
            // My Party Details
            val isLeader = myTeam.leaderId == currentUser.id

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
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
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(DarkBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = myTeam.name.take(2).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = myTeam.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Leader: ${myTeam.leaderName}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                if (isLeader) {
                                    IconButton(
                                        onClick = { showInviteDialog = myTeam.id },
                                        modifier = Modifier.testTag("invite_member_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PersonAdd,
                                            contentDescription = "Invite Member",
                                            tint = RedGlow
                                        )
                                    }
                                }
                            }

                            Text(
                                text = myTeam.description,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )

                            Surface(
                                color = SoftBlue,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Looking for:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                                    Text(myTeam.lookingFor, fontSize = 11.sp, color = DarkBlue)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Party Members (${myTeam.members.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                items(myTeam.members, key = { it.id }) { member ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatar(name = member.userName, size = 38)
                                Column {
                                    Text(
                                        text = member.userName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = member.roleInTeam,
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            StatusBadge(status = member.status)
                        }
                    }
                }
            }
        }
    }

    // Create Team Dialog
    if (showCreateDialog) {
        var teamName by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var lookingFor by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create New Party") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = { Text("Party Name (e.g. CodeForge)") },
                        modifier = Modifier.fillMaxWidth().testTag("party_name_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Party Description") },
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                    OutlinedTextField(
                        value = lookingFor,
                        onValueChange = { lookingFor = it },
                        label = { Text("Looking for Roles (e.g. Backend Developer)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (teamName.isNotBlank()) {
                            onCreateTeam(
                                teamName,
                                description.ifBlank { "University collaboration squad" },
                                lookingFor.ifBlank { "Passionate teammates" }
                            )
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                    modifier = Modifier.testTag("submit_create_party_button")
                ) {
                    Text("Create Party")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Invite Member Dialog
    if (showInviteDialog != null) {
        val students = allUsers.filter { it.role == UserRole.Student && it.id != currentUser.id }
        var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
        var roleToAssign by remember { mutableStateOf("UI/UX Designer") }

        AlertDialog(
            onDismissRequest = { showInviteDialog = null },
            title = { Text("Invite to Party") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select a fellow student:", fontSize = 13.sp)
                    students.forEach { s ->
                        FilterChip(
                            selected = selectedStudent?.id == s.id,
                            onClick = {
                                selectedStudent = s
                                roleToAssign = s.expertise
                            },
                            label = { Text("${s.fullName} (${s.expertise})", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = roleToAssign,
                        onValueChange = { roleToAssign = it },
                        label = { Text("Assigned Role in Party") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedStudent?.let { s ->
                            onInviteMember(showInviteDialog!!, s, roleToAssign)
                        }
                        showInviteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedGlow),
                    modifier = Modifier.testTag("submit_invite_button")
                ) {
                    Text("Send Invite")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
