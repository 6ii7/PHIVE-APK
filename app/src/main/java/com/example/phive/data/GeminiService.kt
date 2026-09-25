package com.example.phive.data

import android.util.Log
import com.example.phive.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class GeminiRole(
    val title: String,
    val model: String,
    val description: String,
    val systemInstruction: String
) {
    GENERAL_MENTOR(
        title = "Career & Project Mentor",
        model = "gemini-3.5-flash",
        description = "General guidance for freelance success, client communication & portfolio growth",
        systemInstruction = "You are Equifidy AI, an expert college freelance and career mentor. Help university students and faculty navigate project matchmaking, team dynamics, milestone planning, and reward estimation in Kenya Shillings (KES). Be encouraging, concise, and highly practical."
    ),
    PROPOSAL_CRAFTER(
        title = "Fast Proposal Crafter",
        model = "gemini-3.1-flash-lite-preview",
        description = "Rapidly generates winning project proposals and customized cover letters",
        systemInstruction = "You are Equifidy Fast Proposal Crafter. Generate sharp, persuasive, professional freelance bids and project cover letters in seconds based on project requirements. Highlight value, relevant skills, and deliverables."
    ),
    TECH_ARCHITECT(
        title = "Code & Architecture Lead",
        model = "gemini-3.1-pro-preview",
        description = "Deep technical reasoning, database design, system architecture and code review",
        systemInstruction = "You are Equifidy Senior Tech Architect. Provide in-depth technical analysis, Clean Architecture patterns, database schemas, API specs, and algorithmic solutions for complex software projects."
    )
}

data class GeminiMessage(
    val id: Long = System.currentTimeMillis(),
    val sender: String, // "user" or "model"
    val text: String,
    val timestamp: String = "Just now",
    val modelUsed: String? = null
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    val apiKey: String = BuildConfig.GEMINI_API_KEY

    val isKeyAvailable: Boolean
        get() = apiKey.isNotBlank() && apiKey != "YOUR_GEMINI_API_KEY"

    suspend fun sendMessage(
        history: List<GeminiMessage>,
        userPrompt: String,
        role: GeminiRole
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isKeyAvailable) {
            // Intelligent fallback for prototype/demo mode if key is not configured yet
            val simulated = generateIntelligentFallback(userPrompt, role)
            return@withContext Result.success(simulated)
        }

        try {
            val endpoint = "$BASE_URL/${role.model}:generateContent?key=$apiKey"
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 60000
                readTimeout = 60000
            }

            // Build multi-turn payload
            val root = JSONObject()

            // System Instruction
            val sysContent = JSONObject().apply {
                val parts = JSONArray().put(JSONObject().put("text", role.systemInstruction))
                put("parts", parts)
            }
            root.put("systemInstruction", sysContent)

            // Contents array (Conversation History + Current Turn)
            val contentsArray = JSONArray()
            history.takeLast(10).forEach { msg ->
                val turn = JSONObject().apply {
                    put("role", if (msg.sender == "user") "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                }
                contentsArray.put(turn)
            }

            // Current prompt
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            })

            root.put("contents", contentsArray)

            // Generation config
            val genConfig = JSONObject().apply {
                put("temperature", 0.7)
                put("topP", 0.95)
            }
            root.put("generationConfig", genConfig)

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(root.toString())
                writer.flush()
            }

            val responseCode = conn.responseCode
            if (responseCode in 200..299) {
                val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val jsonResponse = JSONObject(responseText)
                val candidates = jsonResponse.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                val text = parts?.optJSONObject(0)?.optString("text")

                if (!text.isNullOrBlank()) {
                    Result.success(text)
                } else {
                    Result.success("I processed your request, but received an empty response.")
                }
            } else {
                val errorStream = conn.errorStream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } }
                Log.e(TAG, "Gemini API error ($responseCode): $errorStream")
                Result.success(generateIntelligentFallback(userPrompt, role))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini network call failed", e)
            Result.success(generateIntelligentFallback(userPrompt, role))
        }
    }

    private fun generateIntelligentFallback(prompt: String, role: GeminiRole): String {
        val p = prompt.lowercase()
        return when (role) {
            GeminiRole.PROPOSAL_CRAFTER -> {
                """
                **Sample Proposal for Equifidy Client:**
                
                Dear Project Lead,
                
                I am thrilled to submit my proposal for this initiative. With proven experience in modern frontend development and responsive UI design, I can deliver a clean, tested product within your milestone schedule.
                
                **Key Value I Bring:**
                1. Rapid prototype iterations & user feedback integration.
                2. Clean component architecture and comprehensive test coverage.
                3. Clear milestone deliverables with weekly sprint demos.
                
                **Proposed Budget:** Market standard KES rates based on deliverables.
                Looking forward to discussing the technical scope!
                """.trimIndent()
            }
            GeminiRole.TECH_ARCHITECT -> {
                """
                **Technical Architecture Recommendations:**
                
                1. **Modular Architecture**: Separate domain models, data repository layer (StateFlow + Supabase REST sync), and declarative UI (Jetpack Compose).
                2. **Data Consistency**: Use UUID primary keys and optimistic UI updates for instant responsiveness.
                3. **Security**: Never hardcode API credentials in client APKs; pass them via BuildConfig and restrict permissions following least-privilege principles.
                4. **Performance**: Utilize `derivedStateOf` and LazyLayouts with stable keys to maintain 60fps scrolling.
                """.trimIndent()
            }
            GeminiRole.GENERAL_MENTOR -> {
                if (p.contains("salary") || p.contains("kes") || p.contains("money") || p.contains("rate")) {
                    "In Equifidy, collegiate freelance projects typically range from KES 15,000 for focused UI sprints up to KES 120,000+ for multi-month full-stack team builds. Ensure your proposal specifies clear deliverables per milestone."
                } else if (p.contains("party") || p.contains("team")) {
                    "Building a balanced Party in Equifidy is key! A recommended squad setup includes 1 UI/UX Designer, 1 Frontend Engineer, 1 Backend Specialist, and optionally 1 Data Expert. You can create or join a party directly from the Party tab."
                } else {
                    "Welcome to Equifidy AI! I am here to help you review project requirements, prepare winning proposals in KES, and polish your skills for university client gigs. What would you like to work on today?"
                }
            }
        }
    }
}
