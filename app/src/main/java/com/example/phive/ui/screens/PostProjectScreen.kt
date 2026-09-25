package com.example.phive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phive.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostProjectScreen(
    onBackClick: () -> Unit,
    onSubmitProject: (
        title: String,
        description: String,
        salary: Boolean,
        salaryAmount: Long,
        paymentType: String,
        certificate: Boolean,
        uiUx: Boolean,
        frontend: Boolean,
        backend: Boolean,
        dataExpert: Boolean,
        maxPerson: Int,
        applicantType: String,
        level: String,
        requirements: List<String>,
        skills: List<String>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hasSalary by remember { mutableStateOf(true) }
    var salaryAmountText by remember { mutableStateOf("1000000") }
    var paymentType by remember { mutableStateOf("project") } // "project" or "person"
    var certificate by remember { mutableStateOf(true) }

    var uiUx by remember { mutableStateOf(true) }
    var frontend by remember { mutableStateOf(true) }
    var backend by remember { mutableStateOf(true) }
    var dataExpert by remember { mutableStateOf(false) }

    var maxPersonText by remember { mutableStateOf("4") }
    var applicantType by remember { mutableStateOf("Individual & Team") }
    var level by remember { mutableStateOf("Medium") }

    var requirementsText by remember { mutableStateOf("Familiar with responsive design\nAble to attend weekly syncs\nStrong communication") }
    var skillsText by remember { mutableStateOf("Figma, Vue.js, Kotlin, Git") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Publish New Project", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("post_project_back")) {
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project Title") },
                        placeholder = { Text("e.g. Research Lab Management System") },
                        modifier = Modifier.fillMaxWidth().testTag("post_title_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Project Overview / Description") },
                        modifier = Modifier.fillMaxWidth().height(120.dp).testTag("post_desc_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Compensation
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Reward & Certification", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Has Salary / Monetary Reward", fontSize = 14.sp)
                        Switch(checked = hasSalary, onCheckedChange = { hasSalary = it })
                    }

                    if (hasSalary) {
                        OutlinedTextField(
                            value = salaryAmountText,
                            onValueChange = { salaryAmountText = it },
                            label = { Text("Salary Amount (IDR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("post_salary_input"),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilterChip(
                                selected = paymentType == "project",
                                onClick = { paymentType = "project" },
                                label = { Text("Total per Project") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = paymentType == "person",
                                onClick = { paymentType = "person" },
                                label = { Text("Per Person") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Provides Official Certificate", fontSize = 14.sp)
                        Switch(checked = certificate, onCheckedChange = { certificate = it })
                    }
                }
            }

            // Roles & Capacity
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Target Roles & Capacity", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = uiUx, onCheckedChange = { uiUx = it })
                            Text("UI/UX", fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = frontend, onCheckedChange = { frontend = it })
                            Text("Frontend", fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = backend, onCheckedChange = { backend = it })
                            Text("Backend", fontSize = 13.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = dataExpert, onCheckedChange = { dataExpert = it })
                            Text("Data", fontSize = 13.sp)
                        }
                    }

                    OutlinedTextField(
                        value = maxPersonText,
                        onValueChange = { maxPersonText = it },
                        label = { Text("Max Persons / Team Capacity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Text("Allowed Applicant Type", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Individual & Team", "Individual", "Team").forEach { type ->
                            FilterChip(
                                selected = applicantType == type,
                                onClick = { applicantType = type },
                                label = { Text(type, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Requirements & Skills
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Requirements & Skills", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    OutlinedTextField(
                        value = requirementsText,
                        onValueChange = { requirementsText = it },
                        label = { Text("Requirements (One per line)") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = skillsText,
                        onValueChange = { skillsText = it },
                        label = { Text("Skills Required (Comma separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedReqs = requirementsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        val parsedSkills = skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val salaryNum = salaryAmountText.toLongOrNull() ?: 0L
                        val maxPersons = maxPersonText.toIntOrNull() ?: 3

                        onSubmitProject(
                            title,
                            description.ifBlank { "Exciting university collaborative project." },
                            hasSalary,
                            if (hasSalary) salaryNum else 0L,
                            paymentType,
                            certificate,
                            uiUx,
                            frontend,
                            backend,
                            dataExpert,
                            maxPersons,
                            applicantType,
                            level,
                            parsedReqs,
                            parsedSkills
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_publish_project_button"),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish Project", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
