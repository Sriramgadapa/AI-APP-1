package com.neurocore.ai

import java.util.regex.Pattern
import kotlin.math.min

/**
 * Logic Parser: Corrects user input errors before task execution
 * Example: "16:60" -> "17:00", "25 hours" -> "1 day"
 */
class LogicParser {

    fun correctTimeLogic(rawInput: String): String {
        var corrected = rawInput

        // Pattern: HH:60 or HH:MM where MM >= 60
        val timePattern = Pattern.compile("(\\d{1,2}):(\\d{2})")
        val matcher = timePattern.matcher(corrected)

        while (matcher.find()) {
            val hourStr = matcher.group(1)
            val minStr = matcher.group(2)
            val hour = hourStr?.toIntOrNull() ?: 0
            val minutes = minStr?.toIntOrNull() ?: 0

            if (minutes >= 60) {
                val newHour = hour + (minutes / 60)
                val newMin = minutes % 60
                val correctedTime = String.format("%02d:%02d", newHour % 24, newMin)
                corrected = corrected.replaceFirst(
                    Pattern.quote(matcher.group(0)),
                    correctedTime
                )
            }
        }

        return corrected
    }

    /**
     * Validate and correct date/time strings
     * Examples:
     *   - "16:60" -> "17:00"
     *   - "25 hours" -> "1 day 1 hour"
     *   - "32nd of December" -> "1st of January (next year)"
     */
    fun validateAndCorrectDateTime(input: String): String {
        var result = correctTimeLogic(input)

        // Correct impossible days of month
        result = correctDayOfMonth(result)

        // Correct hour overflow
        result = correctHourOverflow(result)

        return result
    }

    private fun correctDayOfMonth(input: String): String {
        val dayPattern = Pattern.compile("(\\d{1,2})(st|nd|rd|th) of (\\w+)")
        val matcher = dayPattern.matcher(input)
        var result = input

        while (matcher.find()) {
            val day = matcher.group(1)?.toIntOrNull() ?: 1
            val month = matcher.group(3)

            if (day > 31) {
                // Overflow to next month
                result = result.replaceFirst(
                    Pattern.quote(matcher.group(0)),
                    "1st of next month"
                )
            }
        }

        return result
    }

    private fun correctHourOverflow(input: String): String {
        val hourPattern = Pattern.compile("(\\d{1,2}) hours?")
        val matcher = hourPattern.matcher(input)
        var result = input

        while (matcher.find()) {
            val hours = matcher.group(1)?.toIntOrNull() ?: 0

            if (hours >= 24) {
                val days = hours / 24
                val remainingHours = hours % 24
                val corrected = if (remainingHours > 0) {
                    "$days day(s) $remainingHours hour(s)"
                } else {
                    "$days day(s)"
                }
                result = result.replaceFirst(
                    Pattern.quote(matcher.group(0)),
                    corrected
                )
            }
        }

        return result
    }

    /**
     * Sanitize text before injecting into other apps
     */
    fun sanitizeTextForInjection(text: String): String {
        return text
            .replace("\n", " ")
            .replace("\"", "'")
            .take(500) // Cap at 500 chars
    }

    /**
     * Extract key information from user intent
     */
    fun extractTaskComponents(userInput: String): Map<String, String> {
        val components = mutableMapOf<String, String>()

        // Extract app names
        val appPattern = Pattern.compile("(open|launch|start)\\s+(\\w+)", Pattern.CASE_INSENSITIVE)
        val appMatcher = appPattern.matcher(userInput)
        val apps = mutableListOf<String>()

        while (appMatcher.find()) {
            apps.add(appMatcher.group(2).lowercase())
        }

        if (apps.isNotEmpty()) {
            components["apps"] = apps.joinToString(",")
        }

        // Extract message content
        val msgPattern = Pattern.compile("message\\s+(?:to|for)?\\s+(\\w+)\\s+(?:saying|that)\\s+(.+?)(?:\\s+and|\\s+then|\\s+also|$)", Pattern.CASE_INSENSITIVE)
        val msgMatcher = msgPattern.matcher(userInput)

        if (msgMatcher.find()) {
            components["recipient"] = msgMatcher.group(1)
            components["message"] = msgMatcher.group(2).trim()
        }

        // Extract time references
        if (userInput.contains(Regex("\\d{1,2}:\\d{2}|\\d{1,2}\\s*(?:am|pm|o'clock)", RegexOption.IGNORE_CASE))) {
            components["hasTime"] = "true"
        }

        return components
    }
}
