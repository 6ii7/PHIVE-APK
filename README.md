# PHive - College Freelance & Project Recruitment Platform (Android)

PHive is an Android application built with Kotlin and Jetpack Compose that connects university lecturers with passionate student talents for college freelance projects, research opportunities, and squad collaboration.

## Features

### Commons & Exploration
- **Project Discovery**: Browse published academic and freelance projects with real-time search, filters (Paid/Salary, Certificate, Roles: UI/UX, Frontend, Backend, Data, and Applicant Types: Individual/Team).
- **Project Details**: Complete project briefs including salary compensation, official certification, capacity limits, skill requirements, and direct chat channels with faculty leads.
- **Student Leaderboard**: Podium rankings (#1, #2, #3) and points breakdown by expertise (UI/UX Designer, Frontend Engineer, Data Expert, Backend).
- **User Profiles**: Detailed profile views with biographies, skill tag clouds, experience timelines, project history, and wishlists.
- **Direct Messaging & Inbox**: Real-time project invites, party applications, status notifications, and one-on-one direct message conversations.
- **Persona Switcher**: Seamlessly switch between Student and Lecturer perspectives from the top app bar for full workflow testing.

### Lecturer Capabilities
- **Publish & Manage Projects**: Create detailed project briefs with compensation types, team capacities, required skillsets, and requirements.
- **Project Box**: Group projects into Hiring, Ongoing, and Finished states.
- **Candidate Shortlisting & Hiring**: Review individual and team applications, read cover letters, shortlist promising students, and hire or reject candidates.
- **Project Completion & Reviews**: Conclude projects and leave star ratings and verified feedback for students.

### Student Capabilities
- **Apply to Projects**: Submit applications as an individual with chosen project role and cover letter, or bid together as a Party / Team.
- **Party System**: Create collaborative squads, specify looking-for roles, and invite classmates.
- **Project Box Tracking**: Track application progression across Applied (Waiting/Shortlisted), Accepted (Ready to Start), and Rejected statuses.
- **Wishlist**: Bookmark interesting projects for quick access.

## Tech Stack & Cloud Backend
- **Target OS**: Android (API 26+)
- **Language**: Kotlin 2.2.10
- **UI Framework**: Jetpack Compose with Material Design 3
- **Build System**: Gradle 9.3.1 with Android Gradle Plugin 9.1.1
- **Architecture**: MVVM with Kotlin Coroutines & reactive StateFlow repository
- **Cloud Backend**: **Supabase** (Superseding legacy AWS S3 and RDS)
  - **Database**: Supabase PostgreSQL (`projects`, `applications`, `teams`, `profiles`)
  - **Storage**: Supabase Storage bucket (`project-assets`) for documents, assets, and project files
  - **Auth**: Supabase GoTrue authentication
  - **Configuration**: Managed via `SUPABASE_URL` and `SUPABASE_ANON_KEY` in AI Studio Secrets panel / `.env`
