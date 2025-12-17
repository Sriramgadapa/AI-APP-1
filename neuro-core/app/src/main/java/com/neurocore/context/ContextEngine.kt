package com.neurocore.context

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sqrt

/**
 * Context Engine - Local Vector Database for AI Memory
 * Stores and retrieves user context using semantic embeddings
 */
class ContextEngine(private val context: Context) {
    
    private val TAG = "ContextEngine"
    private val vectorDB = ConcurrentHashMap<String, VectorEntry>()
    private val dbFile = File(context.filesDir, "vector_db/context.db")
    
    // Embedding dimension (matching typical sentence transformers)
    private val EMBEDDING_DIM = 384
    
    init {
        initializeDatabase()
        Log.d(TAG, "🧠 Context Engine initialized")
    }
    
    private fun initializeDatabase() {
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) {
            loadFromDisk()
        }
    }
    
    /**
     * Store a memory with semantic embedding
     */
    fun storeMemory(
        text: String,
        type: MemoryType,
        metadata: Map<String, String> = emptyMap()
    ) {
        val embedding = generateEmbedding(text)
        val entry = VectorEntry(
            id = generateId(),
            text = text,
            embedding = embedding,
            type = type,
            timestamp = System.currentTimeMillis(),
            metadata = metadata
        )
        
        vectorDB[entry.id] = entry
        Log.d(TAG, "💾 Stored memory: ${type.name} - ${text.take(50)}...")
        
        // Persist to disk asynchronously
        CoroutineScope(Dispatchers.IO).launch {
            saveToDisk()
        }
    }
    
    /**
     * Semantic search - find similar memories
     */
    fun searchMemories(query: String, limit: Int = 5): List<VectorEntry> {
        val queryEmbedding = generateEmbedding(query)
        
        return vectorDB.values
            .map { entry ->
                val similarity = cosineSimilarity(queryEmbedding, entry.embedding)
                Pair(entry, similarity)
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }
    
    /**
     * Get recent memories by type
     */
    fun getRecentMemories(type: MemoryType, limit: Int = 10): List<VectorEntry> {
        return vectorDB.values
            .filter { it.type == type }
            .sortedByDescending { it.timestamp }
            .take(limit)
    }
    
    /**
     * Generate embedding vector (simplified - in production use SentenceTransformers)
     */
    private fun generateEmbedding(text: String): FloatArray {
        // Simplified embedding using character-based hashing
        // In production: Use MobileBERT or DistilBERT via TFLite
        val embedding = FloatArray(EMBEDDING_DIM)
        val words = text.lowercase().split(" ")
        
        words.forEachIndexed { index, word ->
            val hash = word.hashCode()
            val position = Math.abs(hash % EMBEDDING_DIM)
            embedding[position] += 1.0f / (index + 1)
        }
        
        // Normalize
        val magnitude = sqrt(embedding.sumOf { (it * it).toDouble() }).toFloat()
        if (magnitude > 0) {
            for (i in embedding.indices) {
                embedding[i] /= magnitude
            }
        }
        
        return embedding
    }
    
    /**
     * Calculate cosine similarity between vectors
     */
    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dotProduct = 0f
        var magnitudeA = 0f
        var magnitudeB = 0f
        
        for (i in a.indices) {
            dotProduct += a[i] * b[i]
            magnitudeA += a[i] * a[i]
            magnitudeB += b[i] * b[i]
        }
        
        val magnitude = sqrt(magnitudeA * magnitudeB)
        return if (magnitude > 0) dotProduct / magnitude else 0f
    }
    
    /**
     * Save database to disk
     */
    private fun saveToDisk() {
        try {
            dbFile.writeText(vectorDB.values.joinToString("\n") { entry ->
                "${entry.id}|${entry.text}|${entry.type}|${entry.timestamp}|${entry.embedding.joinToString(",")}"
            })
            Log.d(TAG, "💾 Database saved: ${vectorDB.size} entries")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save database: ${e.message}")
        }
    }
    
    /**
     * Load database from disk
     */
    private fun loadFromDisk() {
        try {
            dbFile.readLines().forEach { line ->
                val parts = line.split("|")
                if (parts.size >= 5) {
                    val entry = VectorEntry(
                        id = parts[0],
                        text = parts[1],
                        type = MemoryType.valueOf(parts[2]),
                        timestamp = parts[3].toLong(),
                        embedding = parts[4].split(",").map { it.toFloat() }.toFloatArray()
                    )
                    vectorDB[entry.id] = entry
                }
            }
            Log.d(TAG, "📂 Loaded ${vectorDB.size} memories from disk")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load database: ${e.message}")
        }
    }
    
    /**
     * Generate unique ID
     */
    private fun generateId(): String {
        return "mem_${System.currentTimeMillis()}_${(Math.random() * 10000).toInt()}"
    }
    
    /**
     * Get statistics
     */
    fun getStats(): Map<String, Any> {
        return mapOf(
            "total_memories" to vectorDB.size,
            "by_type" to MemoryType.values().associate { type ->
                type.name to vectorDB.values.count { it.type == type }
            },
            "storage_mb" to (dbFile.length() / 1024 / 1024)
        )
    }
}

/**
 * Vector Entry - A single memory with embedding
 */
data class VectorEntry(
    val id: String,
    val text: String,
    val embedding: FloatArray,
    val type: MemoryType,
    val timestamp: Long,
    val metadata: Map<String, String> = emptyMap()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as VectorEntry
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
}

/**
 * Memory Types
 */
enum class MemoryType {
    CONVERSATION,    // User chat history
    COMMAND,         // Executed commands
    LOCATION,        // Places visited
    CONTACT,         // People mentioned
    DOCUMENT,        // Files/articles read
    APP_USAGE,       // App interaction patterns
    PREFERENCE       // User preferences learned
}
