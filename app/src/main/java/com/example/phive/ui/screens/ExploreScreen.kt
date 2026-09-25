package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.model.Project
import com.example.phive.model.UserRole
import com.example.phive.ui.components.ProjectCard
import com.example.phive.ui.theme.*

@Composable
fun ExploreScreen(
    projects: List<Project>,
    wishlistIds: Set<Long>,
    currentUserRole: UserRole,
    onProjectClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onPostProjectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filterOptions = listOf("All", "Paid / Salary", "Certificate", "Individual", "Team", "UI/UX", "Frontend", "Backend", "Data")

    val filteredProjects = remember(projects, searchQuery, selectedFilter) {
        projects.filter { proj ->
            val matchesSearch = searchQuery.isBlank() ||
                    proj.title.contains(searchQuery, ignoreCase = true) ||
                    proj.description.contains(searchQuery, ignoreCase = true) ||
                    proj.skills.any { it.contains(searchQuery, ignoreCase = true) } ||
                    proj.lecturerName.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Paid / Salary" -> proj.salary && proj.salaryAmount > 0
                "Certificate" -> proj.certificate
                "Individual" -> proj.applicantType.contains("Individual", ignoreCase = true)
                "Team" -> proj.applicantType.contains("Team", ignoreCase = true)
                "UI/UX" -> proj.uiUxDesigner
                "Frontend" -> proj.frontEndEngineer
                "Backend" -> proj.backEndEngineer
                "Data" -> proj.dataExpert
                else -> true
            }

            matchesSearch && matchesFilter
        }
    }

    Box(modifier = modifier.fillMaxSize().background(LightBackground)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("search_projects_input"),
                placeholder = { Text("Search projects, skills, lecturer...", color = TextMuted) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TextSecondary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = EquifidyPurple,
                    unfocusedBorderColor = BorderLight
                ),
                singleLine = true
            )

            // Horizontal Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 12.sp) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EquifidyPurple,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("filter_chip_$filter")
                    )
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No projects found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Try adjusting your search keywords or active filters.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        if (searchQuery.isNotEmpty() || selectedFilter != "All") {
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    selectedFilter = "All"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EquifidyPurple),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Available Projects (${filteredProjects.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                    items(filteredProjects, key = { it.id }) { project ->
                        ProjectCard(
                            project = project,
                            isWishlisted = wishlistIds.contains(project.id),
                            onProjectClick = onProjectClick,
                            onWishlistToggle = onWishlistToggle
                        )
                    }
                }
            }
        }

        // Lecturer Floating Action Button to Post Project
        if (currentUserRole == UserRole.Lecturer) {
            FloatingActionButton(
                onClick = onPostProjectClick,
                containerColor = EquifidyPurple,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 24.dp)
                    .testTag("fab_post_project")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Post Project")
                    Text("Post Project", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
