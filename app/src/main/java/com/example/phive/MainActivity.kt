package com.example.phive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.phive.data.PhiveRepository
import com.example.phive.model.UserRole
import com.example.phive.ui.components.PhiveTopBar
import com.example.phive.ui.screens.*
import com.example.phive.ui.theme.*

sealed interface Screen {
    data object Explore : Screen
    data object ProjectBox : Screen
    data object GeminiChat : Screen
    data object Party : Screen
    data object Leaderboard : Screen
    data object Profile : Screen
    data class ProjectDetail(val projectId: Long) : Screen
    data object PostProject : Screen
    data class Shortlist(val projectId: Long) : Screen
    data object Inbox : Screen
    data class Chat(val recipientId: Long) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EquifidyTheme {
                EquifidyApp()
            }
        }
    }
}

@Composable
fun EquifidyApp() {
    val currentUser by PhiveRepository.currentUser.collectAsStateWithLifecycle()
    val allUsers by PhiveRepository.users.collectAsStateWithLifecycle()
    val projects by PhiveRepository.projects.collectAsStateWithLifecycle()
    val teams by PhiveRepository.teams.collectAsStateWithLifecycle()
    val individualApplicants by PhiveRepository.individualApplicants.collectAsStateWithLifecycle()
    val teamApplicants by PhiveRepository.teamApplicants.collectAsStateWithLifecycle()
    val wishlistIds by PhiveRepository.wishlistIds.collectAsStateWithLifecycle()
    val userSkillsMap by PhiveRepository.userSkillsMap.collectAsStateWithLifecycle()
    val experiences by PhiveRepository.experiences.collectAsStateWithLifecycle()
    val reviews by PhiveRepository.reviews.collectAsStateWithLifecycle()
    val notifications by PhiveRepository.notifications.collectAsStateWithLifecycle()
    val chatMessages by PhiveRepository.chatMessages.collectAsStateWithLifecycle()

    var navigationStack by remember { mutableStateOf(listOf<Screen>(Screen.Explore)) }
    val currentScreen = navigationStack.lastOrNull() ?: Screen.Explore

    fun navigateTo(screen: Screen) {
        navigationStack = navigationStack + screen
    }

    fun popBack() {
        if (navigationStack.size > 1) {
            navigationStack = navigationStack.dropLast(1)
        }
    }

    fun switchTab(screen: Screen) {
        navigationStack = listOf(screen)
    }

    val unreadNotifs = remember(notifications, currentUser) {
        notifications.count { it.userId == currentUser.id && !it.isRead }
    }

    val currentSkills = userSkillsMap[currentUser.id] ?: emptyList()

    Scaffold(
        topBar = {
            if (currentScreen is Screen.Explore ||
                currentScreen is Screen.ProjectBox ||
                currentScreen is Screen.Party ||
                currentScreen is Screen.Leaderboard ||
                currentScreen is Screen.Profile
            ) {
                PhiveTopBar(
                    currentUser = currentUser,
                    allUsers = allUsers,
                    unreadNotifCount = unreadNotifs,
                    onUserSwitched = { user ->
                        PhiveRepository.switchUser(user)
                    },
                    onInboxClick = {
                        navigateTo(Screen.Inbox)
                    },
                    onGeminiClick = {
                        navigateTo(Screen.GeminiChat)
                    }
                )
            }
        },
        bottomBar = {
            if (currentScreen is Screen.Explore ||
                currentScreen is Screen.ProjectBox ||
                currentScreen is Screen.GeminiChat ||
                currentScreen is Screen.Party ||
                currentScreen is Screen.Leaderboard ||
                currentScreen is Screen.Profile
            ) {
                NavigationBar(
                    containerColor = SurfaceCard,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen is Screen.Explore,
                        onClick = { switchTab(Screen.Explore) },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen is Screen.Explore) Icons.Default.Explore else Icons.Outlined.Explore,
                                contentDescription = "Explore"
                            )
                        },
                        label = { Text("Explore", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EquifidyPurple,
                            selectedTextColor = EquifidyPurple,
                            indicatorColor = EquifidyPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_explore")
                    )

                    NavigationBarItem(
                        selected = currentScreen is Screen.ProjectBox,
                        onClick = { switchTab(Screen.ProjectBox) },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen is Screen.ProjectBox) Icons.Default.WorkOutline else Icons.Outlined.WorkOutline,
                                contentDescription = "Project Box"
                            )
                        },
                        label = { Text("Project Box", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EquifidyPurple,
                            selectedTextColor = EquifidyPurple,
                            indicatorColor = EquifidyPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_project_box")
                    )

                    // Equifidy AI Chatbot Tab
                    NavigationBarItem(
                        selected = currentScreen is Screen.GeminiChat,
                        onClick = { switchTab(Screen.GeminiChat) },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (currentScreen is Screen.GeminiChat) {
                                            Modifier.background(EquifidyGradient)
                                        } else {
                                            Modifier.background(EquifidyPurpleContainer)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Equifidy AI",
                                    tint = if (currentScreen is Screen.GeminiChat) Color.White else EquifidyPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        label = { Text("Equifidy AI", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EquifidyPurple,
                            selectedTextColor = EquifidyPurple,
                            indicatorColor = EquifidyPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_gemini_chat")
                    )

                    NavigationBarItem(
                        selected = currentScreen is Screen.Party,
                        onClick = {
                            if (currentUser.role == UserRole.Student) {
                                switchTab(Screen.Party)
                            } else {
                                navigateTo(Screen.PostProject)
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentUser.role == UserRole.Student) {
                                    if (currentScreen is Screen.Party) Icons.Default.Groups else Icons.Outlined.Groups
                                } else {
                                    Icons.Default.AddCircle
                                },
                                contentDescription = if (currentUser.role == UserRole.Student) "Party" else "Post Project",
                                tint = if (currentUser.role == UserRole.Lecturer) EquifidyPink else LocalContentColor.current
                            )
                        },
                        label = {
                            Text(
                                if (currentUser.role == UserRole.Student) "Party" else "Post",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EquifidyPurple,
                            selectedTextColor = EquifidyPurple,
                            indicatorColor = EquifidyPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_party_or_post")
                    )

                    NavigationBarItem(
                        selected = currentScreen is Screen.Profile,
                        onClick = { switchTab(Screen.Profile) },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen is Screen.Profile) Icons.Default.Person else Icons.Outlined.Person,
                                contentDescription = "Profile"
                            )
                        },
                        label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EquifidyPurple,
                            selectedTextColor = EquifidyPurple,
                            indicatorColor = EquifidyPurpleContainer
                        ),
                        modifier = Modifier.testTag("nav_profile")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is Screen.Explore -> {
                    ExploreScreen(
                        projects = projects,
                        wishlistIds = wishlistIds,
                        currentUserRole = currentUser.role,
                        onProjectClick = { pid -> navigateTo(Screen.ProjectDetail(pid)) },
                        onWishlistToggle = { pid -> PhiveRepository.toggleWishlist(pid) },
                        onPostProjectClick = { navigateTo(Screen.PostProject) }
                    )
                }

                is Screen.ProjectBox -> {
                    ProjectBoxScreen(
                        currentUser = currentUser,
                        projects = projects,
                        individualApplicants = individualApplicants,
                        teamApplicants = teamApplicants,
                        userTeams = teams,
                        onProjectClick = { pid -> navigateTo(Screen.ProjectDetail(pid)) },
                        onReviewApplicantsClick = { pid -> navigateTo(Screen.Shortlist(pid)) }
                    )
                }

                is Screen.GeminiChat -> {
                    BackHandler { popBack() }
                    GeminiChatScreen(
                        onBackClick = { popBack() }
                    )
                }

                is Screen.Party -> {
                    PartyScreen(
                        currentUser = currentUser,
                        allUsers = allUsers,
                        teams = teams,
                        onCreateTeam = { name, desc, lookingFor ->
                            PhiveRepository.createTeam(name, desc, lookingFor)
                        },
                        onInviteMember = { teamId, user, role ->
                            PhiveRepository.inviteToTeam(teamId, user, role)
                        }
                    )
                }

                is Screen.Leaderboard -> {
                    BackHandler { popBack() }
                    LeaderboardScreen(
                        onUserClick = { _ ->
                            switchTab(Screen.Profile)
                        }
                    )
                }

                is Screen.Profile -> {
                    ProfileScreen(
                        user = currentUser,
                        skills = currentSkills,
                        experiences = experiences.filter { it.userId == currentUser.id },
                        reviews = reviews,
                        projects = projects,
                        wishlistIds = wishlistIds,
                        onProjectClick = { pid -> navigateTo(Screen.ProjectDetail(pid)) },
                        onWishlistToggle = { pid -> PhiveRepository.toggleWishlist(pid) },
                        onUpdateProfile = { fn, ln, exp, uni, fac, maj, loc, bio, openHire, sk ->
                            PhiveRepository.updateProfile(fn, ln, exp, uni, fac, maj, loc, bio, openHire, sk)
                        },
                        onAddExperience = { pName, pRole, period ->
                            PhiveRepository.addExperience(pName, pRole, period)
                        }
                    )
                }

                is Screen.ProjectDetail -> {
                    BackHandler { popBack() }
                    val proj = projects.find { it.id == screen.projectId }
                    if (proj != null) {
                        ProjectDetailScreen(
                            project = proj,
                            currentUser = currentUser,
                            isWishlisted = wishlistIds.contains(proj.id),
                            userTeams = teams.filter { it.leaderId == currentUser.id || it.members.any { m -> m.userId == currentUser.id } },
                            individualApplicants = individualApplicants,
                            teamApplicants = teamApplicants,
                            onBackClick = { popBack() },
                            onWishlistToggle = { pid -> PhiveRepository.toggleWishlist(pid) },
                            onApplyIndividual = { pid, role, coverLetter ->
                                PhiveRepository.applyIndividual(pid, role, coverLetter)
                            },
                            onApplyTeam = { pid, teamId, coverLetter ->
                                PhiveRepository.applyTeam(pid, teamId, coverLetter)
                            },
                            onReviewApplicantsClick = { pid -> navigateTo(Screen.Shortlist(pid)) },
                            onStatusChange = { pid, status -> PhiveRepository.updateProjectStatus(pid, status) },
                            onFinishWithReview = { pid, studentId, rating, reviewText ->
                                PhiveRepository.finishProjectWithReview(pid, studentId, rating, reviewText)
                            },
                            onChatWithLecturer = { lecturerId ->
                                navigateTo(Screen.Chat(lecturerId))
                            }
                        )
                    }
                }

                is Screen.PostProject -> {
                    BackHandler { popBack() }
                    PostProjectScreen(
                        onBackClick = { popBack() },
                        onSubmitProject = { title, desc, salary, salaryAmount, paymentType, cert, uiUx, fe, be, data, maxP, appType, level, reqs, skills ->
                            PhiveRepository.addProject(
                                title = title,
                                description = desc,
                                salary = salary,
                                salaryAmount = salaryAmount,
                                paymentType = paymentType,
                                certificate = cert,
                                uiUx = uiUx,
                                frontend = fe,
                                backend = be,
                                dataExpert = data,
                                maxPerson = maxP,
                                applicantType = appType,
                                level = level,
                                requirements = reqs,
                                skills = skills
                            )
                            popBack()
                        }
                    )
                }

                is Screen.Shortlist -> {
                    BackHandler { popBack() }
                    val proj = projects.find { it.id == screen.projectId }
                    ShortlistScreen(
                        projectId = screen.projectId,
                        projectTitle = proj?.title ?: "Project Candidates",
                        individualApplicants = individualApplicants,
                        teamApplicants = teamApplicants,
                        onBackClick = { popBack() },
                        onUpdateStatus = { appId, isTeam, status ->
                            PhiveRepository.updateApplicantStatus(appId, isTeam, status)
                        }
                    )
                }

                is Screen.Inbox -> {
                    BackHandler { popBack() }
                    InboxScreen(
                        notifications = notifications.filter { it.userId == currentUser.id },
                        onBackClick = { popBack() },
                        onProjectClick = { pid ->
                            popBack()
                            navigateTo(Screen.ProjectDetail(pid))
                        },
                        onRespondTeamInvite = { notifId, teamId, accept ->
                            PhiveRepository.respondTeamInvitation(notifId, teamId, accept)
                        },
                        onMarkAsRead = { notifId ->
                            PhiveRepository.markNotificationAsRead(notifId)
                        }
                    )
                }

                is Screen.Chat -> {
                    BackHandler { popBack() }
                    val recipient = allUsers.find { it.id == screen.recipientId } ?: allUsers.first()
                    val threadMessages = chatMessages.filter {
                        (it.senderId == currentUser.id && it.receiverId == recipient.id) ||
                                (it.senderId == recipient.id && it.receiverId == currentUser.id)
                    }
                    ChatScreen(
                        recipient = recipient,
                        messages = threadMessages,
                        onBackClick = { popBack() },
                        onSendMessage = { text ->
                            PhiveRepository.sendMessage(recipient.id, text)
                        }
                    )
                }
            }
        }
    }
}
