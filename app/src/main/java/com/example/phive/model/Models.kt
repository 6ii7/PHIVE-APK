package com.example.phive.model

enum class UserRole {
    Student,
    Lecturer
}

enum class ProjectStatus {
    Draft,
    Hiring,
    Ongoing,
    Finished
}

enum class ApplicantStatus {
    Waiting,
    Shortlisted,
    Accepted,
    Rejected
}

data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val tagname: String,
    val role: UserRole,
    val expertise: String,
    val identityNumber: String,
    val university: String,
    val faculty: String,
    val major: String,
    val location: String,
    val biography: String,
    val github: String = "",
    val linkedin: String = "",
    val website: String = "",
    val isOpenHired: Boolean = true,
    val avatarColorIndex: Int = 0
) {
    val fullName: String get() = "${firstName.trim()} ${lastName.trim()}"
}

data class Project(
    val id: Long,
    val userId: Long, // Lecturer id
    val lecturerName: String,
    val title: String,
    val description: String,
    val salary: Boolean,
    val currency: String = "IDR",
    val salaryAmount: Long = 0,
    val paymentType: String = "project", // "person" or "project"
    val certificate: Boolean = true,
    val uiUxDesigner: Boolean = true,
    val frontEndEngineer: Boolean = true,
    val backEndEngineer: Boolean = true,
    val dataExpert: Boolean = false,
    val maxPerson: Int = 3,
    val applicantType: String = "Individual & Team", // "Individual & Team", "Individual", "Team"
    val levelApplicant: String = "Medium", // "Easy", "Medium", "Hard", "Expert"
    val status: ProjectStatus = ProjectStatus.Hiring,
    val requirements: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val createdAt: String = "Recently",
    val acceptedApplicantCount: Int = 0
)

data class Team(
    val id: Long,
    val leaderId: Long,
    val leaderName: String,
    val name: String,
    val description: String,
    val lookingFor: String,
    val members: List<TeamMember> = emptyList()
)

data class TeamMember(
    val id: Long,
    val userId: Long,
    val userName: String,
    val userTagname: String,
    val roleInTeam: String,
    val status: String = "accepted" // "accepted", "pending"
)

data class IndividualApplicant(
    val id: Long,
    val projectId: Long,
    val user: User,
    val appliedRole: String,
    val coverLetter: String,
    val status: ApplicantStatus = ApplicantStatus.Waiting,
    val appliedAt: String = "Just now"
)

data class TeamApplicant(
    val id: Long,
    val projectId: Long,
    val team: Team,
    val coverLetter: String,
    val status: ApplicantStatus = ApplicantStatus.Waiting,
    val appliedAt: String = "Just now"
)

data class Experience(
    val id: Long,
    val userId: Long,
    val projectName: String,
    val projectRole: String,
    val period: String
)

data class ProjectReview(
    val id: Long,
    val projectId: Long,
    val projectTitle: String,
    val studentId: Long,
    val reviewerName: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val date: String
)

data class LeaderboardEntry(
    val user: User,
    val points: Int,
    val rank: Int,
    val expertise: String
)

data class ChatMessage(
    val id: Long,
    val senderId: Long,
    val receiverId: Long,
    val message: String,
    val timestamp: String,
    val isFromMe: Boolean
)

data class InboxNotification(
    val id: Long,
    val userId: Long,
    val title: String,
    val message: String,
    val type: String, // "invitation", "application", "system"
    val relatedProjectId: Long? = null,
    val relatedTeamId: Long? = null,
    val isRead: Boolean = false,
    val actionTaken: Boolean = false,
    val timestamp: String = "Today"
)
