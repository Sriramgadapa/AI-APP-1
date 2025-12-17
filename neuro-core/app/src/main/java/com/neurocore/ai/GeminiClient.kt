package com.neurocore.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

/**
 * GeminiClient: Wrapper for Google Gemini API
 * Provides easy access to Gemini AI capabilities for NeuroCore
 */
class GeminiClient(private val apiKey: String) {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    /**
     * Generate content from a text prompt
     * @param prompt The text prompt to send to Gemini
     * @return The generated text response
     */
    suspend fun generateContent(prompt: String): String {
        return try {
            Timber.d("Sending prompt to Gemini: $prompt")
            val response = generativeModel.generateContent(prompt)
            val text = response.text ?: "No response generated"
            Timber.d("Gemini response: $text")
            text
        } catch (e: Exception) {
            Timber.e(e, "Gemini API error")
            "Error: ${e.message}"
        }
    }

    /**
     * Generate content with streaming response
     * @param prompt The text prompt to send to Gemini
     * @return Flow of text chunks as they arrive
     */
    fun generateContentStream(prompt: String): Flow<String> {
        return generativeModel.generateContentStream(prompt)
            .map { chunk ->
                chunk.text ?: ""
            }
    }

    /**
     * Analyze user command and extract intent
     * Specialized for NeuroCore automation commands
     */
    suspend fun analyzeCommand(userCommand: String): CommandAnalysis {
        val prompt = """
            Analyze this automation command and extract the following:
            1. Primary intent (what the user wants to do)
            2. Target apps (which apps to use)
            3. Actions (what actions to perform)
            4. Parameters (any specific values like times, names, etc.)
            
            Command: "$userCommand"
            
            Respond in JSON format:
            {
              "intent": "description of intent",
              "apps": ["app1", "app2"],
              "actions": ["action1", "action2"],
              "parameters": {"key": "value"}
            }
        """.trimIndent()

        return try {
            val response = generateContent(prompt)
            parseCommandAnalysis(response)
        } catch (e: Exception) {
            Timber.e(e, "Failed to analyze command")
            CommandAnalysis(
                intent = "unknown",
                apps = emptyList(),
                actions = emptyList(),
                parameters = emptyMap()
            )
        }
    }

    /**
     * Generate natural language response for user
     */
    suspend fun generateResponse(context: String, query: String): String {
        val prompt = """
            Context: $context
            User query: $query
            
            Provide a helpful, concise response as the NeuroCore AI assistant.
        """.trimIndent()

        return generateContent(prompt)
    }

    /**
     * Correct logic errors in user input
     * Example: "16:60" -> "17:00"
     */
    suspend fun correctLogicErrors(input: String): String {
        val prompt = """
            Correct any logic errors in this input:
            "$input"
            
            Common errors to fix:
            - Invalid times (e.g., 16:60 -> 17:00)
            - Invalid dates (e.g., 32nd December -> 1st January)
            - Hour overflow (e.g., 25 hours -> 1 day 1 hour)
            
            Return only the corrected input, nothing else.
        """.trimIndent()

        return generateContent(prompt)
    }

    private fun parseCommandAnalysis(jsonResponse: String): CommandAnalysis {
        // Simple JSON parsing (in production, use a proper JSON library)
        return try {
            // This is a simplified parser - in production use Gson or kotlinx.serialization
            CommandAnalysis(
                intent = extractJsonValue(jsonResponse, "intent"),
                apps = extractJsonArray(jsonResponse, "apps"),
                actions = extractJsonArray(jsonResponse, "actions"),
                parameters = extractJsonMap(jsonResponse, "parameters")
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse command analysis")
            CommandAnalysis(
                intent = "unknown",
                apps = emptyList(),
                actions = emptyList(),
                parameters = emptyMap()
            )
        }
    }

    private fun extractJsonValue(json: String, key: String): String {
        val regex = """"$key"\s*:\s*"([^"]*)"""".toRegex()
        return regex.find(json)?.groupValues?.get(1) ?: ""
    }

    private fun extractJsonArray(json: String, key: String): List<String> {
        val regex = """"$key"\s*:\s*\[(.*?)\]""".toRegex()
        val match = regex.find(json)?.groupValues?.get(1) ?: return emptyList()
        return match.split(",")
            .map { it.trim().removeSurrounding("\"") }
            .filter { it.isNotEmpty() }
    }

    private fun extractJsonMap(json: String, key: String): Map<String, String> {
        val regex = """"$key"\s*:\s*\{(.*?)\}""".toRegex()
        val match = regex.find(json)?.groupValues?.get(1) ?: return emptyMap()
        return match.split(",")
            .mapNotNull { pair ->
                val parts = pair.split(":")
                if (parts.size == 2) {
                    val k = parts[0].trim().removeSurrounding("\"")
                    val v = parts[1].trim().removeSurrounding("\"")
                    k to v
                } else null
            }
            .toMap()
    }
}

/**
 * Data class for command analysis results
 */
data class CommandAnalysis(
    val intent: String,
    val apps: List<String>,
    val actions: List<String>,
    val parameters: Map<String, String>
)
