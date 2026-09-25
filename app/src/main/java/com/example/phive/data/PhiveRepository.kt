package com.example.phive.data

import com.example.phive.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object PhiveRepository {

    // Pre-seeded Users (from Laravel UserSeeder)
    val defaultStudent = User(
        id = 1L,
        firstName = "Ivqonnada",
        lastName = "Al Mufarrih",
        email = "student@example.com",
        tagname = "ivqonsanada",
        role = UserRole.Student,
        expertise = "Frontend Engineer",
        identityNumber = "175150200111042",
        university = "University of Brawijaya",
        faculty = "Faculty of Computer Science",
        major = "Informatics Engineering",
        location = "Malang, Indonesia",
        biography = "Full Stack Engineer & UI Enthusiast. Interested in modern web technologies, responsive mobile layouts, and collaborative university projects.",
        github = "https://github.com/ivqonsanada",
        linkedin = "https://linkedin.com/in/ivqonnada",
        website = "https://ivqonsanada.com",
        isOpenHired = true,
        avatarColorIndex = 0
    )

    val defaultLecturer = User(
        id = 2L,
        firstName = "Stephen R.",
        lastName = "Covey, Ph.D.",
        email = "lecturer@example.ac.id",
        tagname = "covey",
        role = UserRole.Lecturer,
        expertise = "UI/UX Designer Specialist",
        identityNumber = "197408232000121002",
        university = "University of Brawijaya",
        faculty = "Faculty of Computer Science",
        major = "Informatics Engineering",
        location = "Malang, Indonesia",
        biography = "Senior Lecturer and Researcher in Human-Computer Interaction & User Interface Engineering. Mentoring collegiate freelance teams and university innovation products.",
        isOpenHired = false,
        avatarColorIndex = 1
    )

    val studentVerrel = User(
        id = 8L,
        firstName = "M. Verrel",
        lastName = "Radiman",
        email = "verrel@example.com",
        tagname = "verrelradiman",
        role = UserRole.Student,
        expertise = "UI/UX Designer",
        identityNumber = "175150200111051",
        university = "University of Brawijaya",
        faculty = "Faculty of Computer Science",
        major = "Informatics Engineering",
        location = "Malang, Indonesia",
        biography = "Passionate Product Designer with 2+ years designing design systems, low-to-high fidelity prototypes in Figma, and usability testings.",
        isOpenHired = true,
        avatarColorIndex = 2
    )

    val studentAji = User(
        id = 9L,
        firstName = "Rangga",
        lastName = "Aji Gumiwang",
        email = "aji@example.com",
        tagname = "ajigumiwang",
        role = UserRole.Student,
        expertise = "Data Expert",
        identityNumber = "175150200111091",
        university = "University of Brawijaya",
        faculty = "Faculty of Computer Science",
        major = "Informatics Engineering",
        location = "Malang, Indonesia",
        biography = "Data Science and Machine Learning student researcher with experience in Python, Pandas, NLP, and Predictive Modeling.",
        isOpenHired = true,
        avatarColorIndex = 3
    )

    val lecturerBambang = User(
        id = 3L,
        firstName = "Bambang",
        lastName = "Sutedjo, Ph.D.",
        email = "bambang@example.ac.id",
        tagname = "bambangsutedjo",
        role = UserRole.Lecturer,
        expertise = "Backend Engineer Specialist",
        identityNumber = "197298959619021001",
        university = "University of Brawijaya",
        faculty = "Faculty of Computer Science",
        major = "Computer Engineering",
        location = "Malang, Indonesia",
        biography = "Professor of Distributed Computing and Microservices Architecture.",
        isOpenHired = false,
        avatarColorIndex = 4
    )

    private val initialUsers = listOf(
        defaultStudent,
        defaultLecturer,
        studentVerrel,
        studentAji,
        lecturerBambang
    )

    // Initial Projects (from Laravel ProjectSeeder)
    private val initialProjects = listOf(
        Project(
            id = 1L,
            userId = 2L,
            lecturerName = "Dr. Stephen R. Covey",
            title = "Redesign FILKOM UB Website",
            description = "Complete redesign and revitalization of the Faculty of Computer Science web portal with modern accessibility, faculty research showcase, and mobile responsiveness.",
            salary = true,
            salaryAmount = 65000,
            paymentType = "project",
            certificate = true,
            uiUxDesigner = true,
            frontEndEngineer = true,
            backEndEngineer = true,
            dataExpert = false,
            maxPerson = 4,
            applicantType = "Individual & Team",
            levelApplicant = "Medium",
            status = ProjectStatus.Hiring,
            requirements = listOf(
                "Familiar with Figma or Adobe XD for high-fidelity interactive wireframes",
                "Strong understanding of responsive web development and Clean Architecture",
                "Able to coordinate with faculty committee for feedback iterations",
                "Self-motivated and able to meet weekly sprint deadlines"
            ),
            skills = listOf("UI/UX Design", "Figma", "Vue.js", "Design Thinking", "Communication"),
            createdAt = "2 days ago",
            acceptedApplicantCount = 1
        ),
        Project(
            id = 2L,
            userId = 2L,
            lecturerName = "Dr. Stephen R. Covey",
            title = "Financial Calculator Web App",
            description = "I need a group of students to design and implement a web-based financial calculator that calculates: Fund requirements, Financial check-up, Pension fund, and Education fund.",
            salary = true,
            salaryAmount = 35000,
            paymentType = "person",
            certificate = true,
            uiUxDesigner = true,
            frontEndEngineer = true,
            backEndEngineer = false,
            dataExpert = false,
            maxPerson = 3,
            applicantType = "Individual & Team",
            levelApplicant = "Medium",
            status = ProjectStatus.Hiring,
            requirements = listOf(
                "Good grasp of math formulas and compound interest calculations",
                "Clean UI components and responsive layout",
                "Good documentation of calculation formulas"
            ),
            skills = listOf("JavaScript", "Vue.js", "CSS3", "Design"),
            createdAt = "3 days ago"
        ),
        Project(
            id = 3L,
            userId = 3L,
            lecturerName = "Dr. Bambang Sutedjo",
            title = "Cloud Infrastructure Monitoring Dashboard",
            description = "Development of a unified real-time dashboard displaying memory, CPU utilization, network bandwidth, and alert logs across virtual research clusters.",
            salary = true,
            salaryAmount = 120000,
            paymentType = "project",
            certificate = true,
            uiUxDesigner = false,
            frontEndEngineer = true,
            backEndEngineer = true,
            dataExpert = true,
            maxPerson = 4,
            applicantType = "Team",
            levelApplicant = "Hard",
            status = ProjectStatus.Ongoing,
            requirements = listOf(
                "Experience with REST APIs and WebSocket stream consumption",
                "Understanding of metrics graphing and chart visualizations",
                "Team must have at least 1 backend developer and 1 data expert"
            ),
            skills = listOf("Docker", "Linux", "Node.js", "Charts", "Database"),
            createdAt = "1 week ago",
            acceptedApplicantCount = 3
        ),
        Project(
            id = 4L,
            userId = 2L,
            lecturerName = "Dr. Stephen R. Covey",
            title = "E-Catalogue for Pet Accessories",
            description = "Hey students, I need someone to make an e-catalogue for pet accessory products. The accessories consist of collars, leash, harness, and pet toys with clean filtering.",
            salary = true,
            salaryAmount = 25000,
            paymentType = "project",
            certificate = true,
            uiUxDesigner = true,
            frontEndEngineer = true,
            backEndEngineer = false,
            dataExpert = false,
            maxPerson = 2,
            applicantType = "Individual",
            levelApplicant = "Easy",
            status = ProjectStatus.Hiring,
            requirements = listOf(
                "Catalog filtering by category, pet size, and price",
                "Product photo presentation and light modal zoom",
                "Ready within 3 weeks"
            ),
            skills = listOf("Frontend", "UI Design", "Figma", "HTML5"),
            createdAt = "4 days ago"
        ),
        Project(
            id = 5L,
            userId = 3L,
            lecturerName = "Dr. Bambang Sutedjo",
            title = "Multi-Warehouse Inventory System",
            description = "Web-based multi warehouse management application to track stock levels, batch movements, and minimize redundant inventory across campus labs.",
            salary = true,
            salaryAmount = 85000,
            paymentType = "project",
            certificate = true,
            uiUxDesigner = false,
            frontEndEngineer = true,
            backEndEngineer = true,
            dataExpert = true,
            maxPerson = 3,
            applicantType = "Individual & Team",
            levelApplicant = "Hard",
            status = ProjectStatus.Hiring,
            requirements = listOf(
                "SQL database schema design for transactional ledger",
                "Barcode / QR code scanning integration",
                "Report generation to PDF and CSV"
            ),
            skills = listOf("MySQL", "Backend", "REST API", "Database"),
            createdAt = "5 days ago"
        ),
        Project(
            id = 6L,
            userId = 2L,
            lecturerName = "Dr. Stephen R. Covey",
            title = "College Freelance Mobile Experience Design",
            description = "Exploration and design sprint creating high-fidelity interactive prototypes for mobile freelance collaboration specifically tailored for campus life.",
            salary = false,
            salaryAmount = 0,
            paymentType = "project",
            certificate = true,
            uiUxDesigner = true,
            frontEndEngineer = false,
            backEndEngineer = false,
            dataExpert = false,
            maxPerson = 2,
            applicantType = "Individual",
            levelApplicant = "Medium",
            status = ProjectStatus.Finished,
            requirements = listOf(
                "User journey mapping and low-fi wireframing",
                "High fidelity design and interactive prototype"
            ),
            skills = listOf("UI/UX", "Figma", "Design Thinking", "User Research"),
            createdAt = "3 weeks ago",
            acceptedApplicantCount = 2
        )
    )

    // Initial Teams / Parties
    private val initialTeams = listOf(
        Team(
            id = 1L,
            leaderId = 1L,
            leaderName = "Ivqonnada Al Mufarrih",
            name = "ByteCrafters Squad",
            description = "Energetic college developer squad specializing in rapid frontend engineering and intuitive UX design.",
            lookingFor = "Backend Engineer & Data Expert",
            members = listOf(
                TeamMember(1L, 1L, "Ivqonnada Al Mufarrih", "ivqonsanada", "Leader / Frontend", "accepted"),
                TeamMember(2L, 8L, "M. Verrel Radiman", "verrelradiman", "UI/UX Designer", "accepted")
            )
        ),
        Team(
            id = 2L,
            leaderId = 9L,
            leaderName = "Rangga Aji Gumiwang",
            name = "DataInsight Guild",
            description = "Focusing on data pipelines, predictive models, and database design for academic research.",
            lookingFor = "UI/UX Designer",
            members = listOf(
                TeamMember(3L, 9L, "Rangga Aji Gumiwang", "ajigumiwang", "Leader / Data Expert", "accepted")
            )
        )
    )

    // Initial Individual Applicants
    private val initialIndividualApplicants = listOf(
        IndividualApplicant(
            id = 1L,
            projectId = 1L,
            user = studentVerrel,
            appliedRole = "UI/UX Designer",
            coverLetter = "I have reviewed the current FILKOM website design. I have 2 years experience building clean, accessible Figma component libraries and would love to spearhead the redesign.",
            status = ApplicantStatus.Accepted,
            appliedAt = "1 day ago"
        ),
        IndividualApplicant(
            id = 2L,
            projectId = 1L,
            user = studentAji,
            appliedRole = "Data Expert",
            coverLetter = "I can help structure the faculty research data schemas and faculty directory query optimization.",
            status = ApplicantStatus.Shortlisted,
            appliedAt = "2 days ago"
        ),
        IndividualApplicant(
            id = 3L,
            projectId = 2L,
            user = defaultStudent,
            appliedRole = "Frontend Engineer",
            coverLetter = "I have built multiple financial projection calculators with interactive sliders and charts. Eager to contribute!",
            status = ApplicantStatus.Waiting,
            appliedAt = "Yesterday"
        )
    )

    // Initial Team Applicants
    private val initialTeamApplicants = listOf(
        TeamApplicant(
            id = 1L,
            projectId = 3L,
            team = initialTeams[0],
            coverLetter = "ByteCrafters can handle the entire dashboard frontend interface and reactive event metrics in record time.",
            status = ApplicantStatus.Accepted,
            appliedAt = "5 days ago"
        )
    )

    // Initial Skills
    private val initialUserSkills = mutableMapOf(
        1L to listOf("Frontend", "Vue.js", "Kotlin", "HTML5/CSS3", "Git", "REST API"),
        2L to listOf("HCI", "UI/UX Mentorship", "Design Systems", "Curriculum Design"),
        8L to listOf("Figma", "UI/UX Design", "Adobe XD", "Design Thinking", "User Research", "Wireframing"),
        9L to listOf("Python", "Pandas", "Machine Learning", "Data Analysis", "SQL", "Data Expert"),
        3L to listOf("Microservices", "Docker", "Go", "Cloud Architecture", "Database Systems")
    )

    // Initial Experiences
    private val initialExperiences = listOf(
        Experience(1L, 1L, "Employee Monitoring Apps", "Frontend Developer", "May 2023 - Present"),
        Experience(2L, 1L, "Faculty Academic Portal", "Junior Web Engineer", "Jan 2022 - Dec 2022"),
        Experience(3L, 8L, "Campus Event Registration System", "UI/UX Designer", "Jun 2023 - Nov 2023"),
        Experience(4L, 9L, "Covid Symptoms Accuracy Model", "Machine Learning Lead", "Mar 2023 - Sep 2023")
    )

    // Initial Reviews
    private val initialReviews = listOf(
        ProjectReview(
            id = 1L,
            projectId = 6L,
            projectTitle = "College Freelance Mobile Experience Design",
            studentId = 8L,
            reviewerName = "Dr. Stephen R. Covey",
            rating = 5,
            comment = "Outstanding design execution! Verrel delivered high quality Figma mockups well ahead of schedule with exceptional attention to user flow.",
            date = "Sep 15, 2024"
        ),
        ProjectReview(
            id = 2L,
            projectId = 6L,
            projectTitle = "College Freelance Mobile Experience Design",
            studentId = 1L,
            reviewerName = "Dr. Stephen R. Covey",
            rating = 5,
            comment = "Great collaboration and proactive communication. Delivered clean interactive components.",
            date = "Sep 15, 2024"
        )
    )

    // Initial Notifications
    private val initialNotifications = listOf(
        InboxNotification(
            id = 1L,
            userId = 1L,
            title = "Application Accepted!",
            message = "Congratulations! Your team ByteCrafters has been accepted to 'Cloud Infrastructure Monitoring Dashboard'.",
            type = "application",
            relatedProjectId = 3L,
            timestamp = "2 hours ago"
        ),
        InboxNotification(
            id = 2L,
            userId = 1L,
            title = "New Project Invitation",
            message = "Dr. Stephen R. Covey invited you to apply for 'Redesign FILKOM UB Website'.",
            type = "invitation",
            relatedProjectId = 1L,
            timestamp = "1 day ago"
        ),
        InboxNotification(
            id = 3L,
            userId = 2L,
            title = "New Applicant",
            message = "Ivqonnada Al Mufarrih applied for 'Financial Calculator Web App'.",
            type = "application",
            relatedProjectId = 2L,
            timestamp = "Yesterday"
        )
    )

    // Reactive StateFlows
    private val _currentUser = MutableStateFlow<User>(defaultStudent)
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _users = MutableStateFlow(initialUsers)
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _projects = MutableStateFlow(initialProjects)
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _teams = MutableStateFlow(initialTeams)
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _individualApplicants = MutableStateFlow(initialIndividualApplicants)
    val individualApplicants: StateFlow<List<IndividualApplicant>> = _individualApplicants.asStateFlow()

    private val _teamApplicants = MutableStateFlow(initialTeamApplicants)
    val teamApplicants: StateFlow<List<TeamApplicant>> = _teamApplicants.asStateFlow()

    private val _wishlistIds = MutableStateFlow(setOf(1L, 4L))
    val wishlistIds: StateFlow<Set<Long>> = _wishlistIds.asStateFlow()

    private val _userSkillsMap = MutableStateFlow(initialUserSkills)
    val userSkillsMap: StateFlow<Map<Long, List<String>>> = _userSkillsMap.asStateFlow()

    private val _experiences = MutableStateFlow(initialExperiences)
    val experiences: StateFlow<List<Experience>> = _experiences.asStateFlow()

    private val _reviews = MutableStateFlow(initialReviews)
    val reviews: StateFlow<List<ProjectReview>> = _reviews.asStateFlow()

    private val _notifications = MutableStateFlow(initialNotifications)
    val notifications: StateFlow<List<InboxNotification>> = _notifications.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(1L, 2L, 1L, "Hello Ivqonnada! Please review the sprint board for FILKOM redesign.", "10:30 AM", false),
            ChatMessage(2L, 1L, 2L, "Hello Dr. Covey! I am finalizing the wireframe flow today and will post it on Project Box.", "10:32 AM", true),
            ChatMessage(3L, 2L, 1L, "Great! Looking forward to reviewing it.", "10:35 AM", false)
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Actions
    fun switchUser(user: User) {
        _currentUser.value = user
    }

    fun toggleWishlist(projectId: Long) {
        _wishlistIds.update { set ->
            if (set.contains(projectId)) set - projectId else set + projectId
        }
    }

    fun applyIndividual(projectId: Long, role: String, coverLetter: String) {
        val newApplicant = IndividualApplicant(
            id = System.currentTimeMillis(),
            projectId = projectId,
            user = _currentUser.value,
            appliedRole = role,
            coverLetter = coverLetter,
            status = ApplicantStatus.Waiting,
            appliedAt = "Just now"
        )
        _individualApplicants.update { listOf(newApplicant) + it }

        // Sync to Supabase cloud
        CoroutineScope(Dispatchers.IO).launch {
            SupabaseClient.insertApplication(
                projectId = projectId,
                userId = _currentUser.value.id,
                appliedRole = role,
                coverLetter = coverLetter,
                isTeam = false
            )
        }

        // Send notification to project lecturer
        val proj = _projects.value.find { it.id == projectId }
        if (proj != null) {
            val notif = InboxNotification(
                id = System.currentTimeMillis(),
                userId = proj.userId,
                title = "New Applicant: ${proj.title}",
                message = "${_currentUser.value.fullName} applied for role $role.",
                type = "application",
                relatedProjectId = projectId,
                timestamp = "Just now"
            )
            _notifications.update { listOf(notif) + it }
        }
    }

    fun applyTeam(projectId: Long, teamId: Long, coverLetter: String) {
        val team = _teams.value.find { it.id == teamId } ?: return
        val newApplicant = TeamApplicant(
            id = System.currentTimeMillis(),
            projectId = projectId,
            team = team,
            coverLetter = coverLetter,
            status = ApplicantStatus.Waiting,
            appliedAt = "Just now"
        )
        _teamApplicants.update { listOf(newApplicant) + it }

        CoroutineScope(Dispatchers.IO).launch {
            SupabaseClient.insertApplication(
                projectId = projectId,
                userId = team.leaderId,
                appliedRole = "Team ${team.name}",
                coverLetter = coverLetter,
                isTeam = true
            )
        }

        val proj = _projects.value.find { it.id == projectId }
        if (proj != null) {
            val notif = InboxNotification(
                id = System.currentTimeMillis(),
                userId = proj.userId,
                title = "New Team Applicant: ${proj.title}",
                message = "Team '${team.name}' applied to your project.",
                type = "application",
                relatedProjectId = projectId,
                relatedTeamId = teamId,
                timestamp = "Just now"
            )
            _notifications.update { listOf(notif) + it }
        }
    }

    fun updateApplicantStatus(applicantId: Long, isTeam: Boolean, newStatus: ApplicantStatus) {
        if (!isTeam) {
            _individualApplicants.update { list ->
                list.map { if (it.id == applicantId) it.copy(status = newStatus) else it }
            }
            val app = _individualApplicants.value.find { it.id == applicantId }
            if (app != null) {
                val proj = _projects.value.find { it.id == app.projectId }
                val notif = InboxNotification(
                    id = System.currentTimeMillis(),
                    userId = app.user.id,
                    title = "Application Update: ${newStatus.name}",
                    message = "Your application for '${proj?.title ?: "Project"}' was updated to ${newStatus.name}.",
                    type = "application",
                    relatedProjectId = app.projectId,
                    timestamp = "Just now"
                )
                _notifications.update { listOf(notif) + it }

                if (newStatus == ApplicantStatus.Accepted && proj != null) {
                    _projects.update { plist ->
                        plist.map { if (it.id == proj.id) it.copy(acceptedApplicantCount = it.acceptedApplicantCount + 1) else it }
                    }
                }
            }
        } else {
            _teamApplicants.update { list ->
                list.map { if (it.id == applicantId) it.copy(status = newStatus) else it }
            }
            val teamApp = _teamApplicants.value.find { it.id == applicantId }
            if (teamApp != null) {
                val proj = _projects.value.find { it.id == teamApp.projectId }
                val notif = InboxNotification(
                    id = System.currentTimeMillis(),
                    userId = teamApp.team.leaderId,
                    title = "Team Application: ${newStatus.name}",
                    message = "Your team '${teamApp.team.name}' application for '${proj?.title ?: "Project"}' is now ${newStatus.name}.",
                    type = "application",
                    relatedProjectId = teamApp.projectId,
                    timestamp = "Just now"
                )
                _notifications.update { listOf(notif) + it }
            }
        }
    }

    fun addProject(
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
    ) {
        val user = _currentUser.value
        val newProj = Project(
            id = System.currentTimeMillis(),
            userId = user.id,
            lecturerName = user.fullName,
            title = title,
            description = description,
            salary = salary,
            salaryAmount = salaryAmount,
            paymentType = paymentType,
            certificate = certificate,
            uiUxDesigner = uiUx,
            frontEndEngineer = frontend,
            backEndEngineer = backend,
            dataExpert = dataExpert,
            maxPerson = maxPerson,
            applicantType = applicantType,
            levelApplicant = level,
            status = ProjectStatus.Hiring,
            requirements = requirements,
            skills = skills,
            createdAt = "Just now"
        )
        _projects.update { listOf(newProj) + it }

        CoroutineScope(Dispatchers.IO).launch {
            SupabaseClient.insertProject(newProj)
        }
    }

    fun updateProjectStatus(projectId: Long, newStatus: ProjectStatus) {
        _projects.update { list ->
            list.map { if (it.id == projectId) it.copy(status = newStatus) else it }
        }
    }

    fun finishProjectWithReview(
        projectId: Long,
        studentId: Long,
        rating: Int,
        reviewText: String
    ) {
        val proj = _projects.value.find { it.id == projectId } ?: return
        val newReview = ProjectReview(
            id = System.currentTimeMillis(),
            projectId = projectId,
            projectTitle = proj.title,
            studentId = studentId,
            reviewerName = _currentUser.value.fullName,
            rating = rating,
            comment = reviewText,
            date = "Today"
        )
        _reviews.update { listOf(newReview) + it }
        updateProjectStatus(projectId, ProjectStatus.Finished)
    }

    fun createTeam(name: String, description: String, lookingFor: String) {
        val user = _currentUser.value
        val newTeam = Team(
            id = System.currentTimeMillis(),
            leaderId = user.id,
            leaderName = user.fullName,
            name = name,
            description = description,
            lookingFor = lookingFor,
            members = listOf(
                TeamMember(
                    id = System.currentTimeMillis(),
                    userId = user.id,
                    userName = user.fullName,
                    userTagname = user.tagname,
                    roleInTeam = "Leader / ${user.expertise}",
                    status = "accepted"
                )
            )
        )
        _teams.update { listOf(newTeam) + it }
    }

    fun inviteToTeam(teamId: Long, user: User, roleInTeam: String) {
        _teams.update { list ->
            list.map { t ->
                if (t.id == teamId) {
                    val newMember = TeamMember(
                        id = System.currentTimeMillis(),
                        userId = user.id,
                        userName = user.fullName,
                        userTagname = user.tagname,
                        roleInTeam = roleInTeam,
                        status = "pending"
                    )
                    t.copy(members = t.members + newMember)
                } else t
            }
        }
        val notif = InboxNotification(
            id = System.currentTimeMillis(),
            userId = user.id,
            title = "Party Invitation",
            message = "${_currentUser.value.fullName} invited you to join team for role '$roleInTeam'.",
            type = "invitation",
            relatedTeamId = teamId,
            timestamp = "Just now"
        )
        _notifications.update { listOf(notif) + it }
    }

    fun respondTeamInvitation(notificationId: Long, teamId: Long, accept: Boolean) {
        _notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(isRead = true, actionTaken = true) else it }
        }
        if (accept) {
            _teams.update { list ->
                list.map { t ->
                    if (t.id == teamId) {
                        t.copy(members = t.members.map { m ->
                            if (m.userId == _currentUser.value.id) m.copy(status = "accepted") else m
                        })
                    } else t
                }
            }
        } else {
            _teams.update { list ->
                list.map { t ->
                    if (t.id == teamId) {
                        t.copy(members = t.members.filterNot { it.userId == _currentUser.value.id })
                    } else t
                }
            }
        }
    }

    fun markNotificationAsRead(id: Long) {
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    fun sendMessage(receiverId: Long, text: String) {
        val newMsg = ChatMessage(
            id = System.currentTimeMillis(),
            senderId = _currentUser.value.id,
            receiverId = receiverId,
            message = text,
            timestamp = "Just now",
            isFromMe = true
        )
        _chatMessages.update { it + newMsg }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        expertise: String,
        university: String,
        faculty: String,
        major: String,
        location: String,
        biography: String,
        isOpenHired: Boolean,
        skills: List<String>
    ) {
        val current = _currentUser.value
        val updated = current.copy(
            firstName = firstName,
            lastName = lastName,
            expertise = expertise,
            university = university,
            faculty = faculty,
            major = major,
            location = location,
            biography = biography,
            isOpenHired = isOpenHired
        )
        _currentUser.value = updated
        _users.update { list ->
            list.map { if (it.id == updated.id) updated else it }
        }
        _userSkillsMap.update { map ->
            val mutable = map.toMutableMap()
            mutable[updated.id] = skills
            mutable
        }
    }

    fun addExperience(projectName: String, role: String, period: String) {
        val newExp = Experience(
            id = System.currentTimeMillis(),
            userId = _currentUser.value.id,
            projectName = projectName,
            projectRole = role,
            period = period
        )
        _experiences.update { listOf(newExp) + it }
    }

    fun getLeaderboard(filterExpertise: String? = null): List<LeaderboardEntry> {
        val studentList = _users.value.filter { it.role == UserRole.Student }
        val pointsMap = mapOf(
            8L to 9999,
            9L to 8500,
            1L to 7777
        )
        val filtered = if (filterExpertise.isNullOrEmpty() || filterExpertise == "All") {
            studentList
        } else {
            studentList.filter { it.expertise.equals(filterExpertise, ignoreCase = true) }
        }

        return filtered
            .map { student ->
                LeaderboardEntry(
                    user = student,
                    points = pointsMap[student.id] ?: 5000,
                    rank = 0,
                    expertise = student.expertise
                )
            }
            .sortedByDescending { it.points }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }
}
