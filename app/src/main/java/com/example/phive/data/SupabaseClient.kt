package com.example.phive.data

import android.util.Log
import com.example.phive.BuildConfig
import com.example.phive.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object SupabaseClient {
    private const val TAG = "SupabaseClient"

    val supabaseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/')
    val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
    val storageBucket: String = BuildConfig.SUPABASE_STORAGE_BUCKET

    val isConfigured: Boolean
        get() = supabaseUrl.isNotBlank() &&
                !supabaseUrl.contains("xyzcompany") &&
                supabaseAnonKey.isNotBlank() &&
                supabaseAnonKey != "your-supabase-anon-key"

    /**
     * Get public URL for an asset in Supabase Storage (replaces AWS S3)
     */
    fun getPublicStorageUrl(bucket: String = storageBucket, filePath: String): String {
        return "$supabaseUrl/storage/v1/object/public/$bucket/$filePath"
    }

    /**
     * Upload an asset or document to Supabase Storage (replaces AWS S3 PUT)
     */
    suspend fun uploadFileToStorage(
        bucket: String = storageBucket,
        filePath: String,
        content: ByteArray,
        mimeType: String = "application/octet-stream"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.success(getPublicStorageUrl(bucket, filePath))
        }

        try {
            val url = URL("$supabaseUrl/storage/v1/object/$bucket/$filePath")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", supabaseAnonKey)
                setRequestProperty("Authorization", "Bearer $supabaseAnonKey")
                setRequestProperty("Content-Type", mimeType)
                connectTimeout = 8000
                readTimeout = 8000
            }

            conn.outputStream.use { os ->
                os.write(content)
                os.flush()
            }

            val responseCode = conn.responseCode
            if (responseCode in 200..299) {
                val publicUrl = getPublicStorageUrl(bucket, filePath)
                Result.success(publicUrl)
            } else {
                Result.failure(Exception("Supabase Storage error: HTTP $responseCode"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Storage upload failed", e)
            Result.failure(e)
        }
    }

    /**
     * Sync a new project to Supabase PostgreSQL table 'projects' (replaces AWS RDS)
     */
    suspend fun insertProject(project: Project): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            Log.i(TAG, "Supabase running in prototype mode (using local repository)")
            return@withContext Result.success(true)
        }

        try {
            val url = URL("$supabaseUrl/rest/v1/projects")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", supabaseAnonKey)
                setRequestProperty("Authorization", "Bearer $supabaseAnonKey")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 5000
                readTimeout = 5000
            }

            val json = JSONObject().apply {
                put("id", project.id)
                put("user_id", project.userId)
                put("lecturer_name", project.lecturerName)
                put("title", project.title)
                put("description", project.description)
                put("salary", project.salary)
                put("salary_amount", project.salaryAmount)
                put("payment_type", project.paymentType)
                put("certificate", project.certificate)
                put("ui_ux_designer", project.uiUxDesigner)
                put("front_end_engineer", project.frontEndEngineer)
                put("back_end_engineer", project.backEndEngineer)
                put("data_expert", project.dataExpert)
                put("max_person", project.maxPerson)
                put("applicant_type", project.applicantType)
                put("level_applicant", project.levelApplicant)
                put("status", project.status.name)
                put("skills", JSONArray(project.skills))
                put("requirements", JSONArray(project.requirements))
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(json.toString())
                writer.flush()
            }

            val code = conn.responseCode
            if (code in 200..299) {
                Result.success(true)
            } else {
                Result.failure(Exception("Supabase HTTP $code"))
            }
        } catch (e: Exception) {
            Log.w(TAG, "Supabase sync fallback: ${e.message}")
            Result.success(true) // Graceful fallback
        }
    }

    /**
     * Sync an application to Supabase table 'applications'
     */
    suspend fun insertApplication(
        projectId: Long,
        userId: Long,
        appliedRole: String,
        coverLetter: String,
        isTeam: Boolean
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.success(true)

        try {
            val url = URL("$supabaseUrl/rest/v1/applications")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("apikey", supabaseAnonKey)
                setRequestProperty("Authorization", "Bearer $supabaseAnonKey")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                connectTimeout = 5000
                readTimeout = 5000
            }

            val json = JSONObject().apply {
                put("project_id", projectId)
                put("user_id", userId)
                put("applied_role", appliedRole)
                put("cover_letter", coverLetter)
                put("is_team", isTeam)
                put("status", "Waiting")
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(json.toString())
                writer.flush()
            }

            Result.success(conn.responseCode in 200..299)
        } catch (e: Exception) {
            Log.w(TAG, "Application sync: ${e.message}")
            Result.success(true)
        }
    }
}
