package com.neurocore.security

import android.util.Log
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Advanced Network Firewall & Rate Limiter
 * - DDoS Protection
 * - Request Rate Limiting
 * - IP Blacklisting
 * - Anomaly Detection
 */
class NetworkFirewall {
    
    private val TAG = "NetworkFirewall"
    
    // Rate limiting: Max requests per IP per minute
    private val MAX_REQUESTS_PER_MINUTE = 60
    private val requestCounts = ConcurrentHashMap<String, AtomicInteger>()
    private val requestTimestamps = ConcurrentHashMap<String, Long>()
    
    // Blacklist
    private val blacklistedIPs = mutableSetOf<String>()
    private val suspiciousIPs = ConcurrentHashMap<String, Int>()
    
    // Anomaly detection
    private val normalRequestPattern = 10 // requests per minute
    private val anomalyThreshold = 3.0 // 3x normal = suspicious
    
    init {
        startCleanupTask()
        Log.d(TAG, "🛡️ Network Firewall initialized")
    }
    
    /**
     * Check if request should be allowed
     */
    fun isRequestAllowed(ipAddress: String, endpoint: String): Boolean {
        // 1. Check blacklist
        if (blacklistedIPs.contains(ipAddress)) {
            Log.w(TAG, "🚫 Blocked request from blacklisted IP: $ipAddress")
            return false
        }
        
        // 2. Rate limiting
        if (!checkRateLimit(ipAddress)) {
            Log.w(TAG, "⚠️ Rate limit exceeded for IP: $ipAddress")
            markSuspicious(ipAddress)
            return false
        }
        
        // 3. Anomaly detection
        if (detectAnomaly(ipAddress)) {
            Log.w(TAG, "🔍 Anomalous behavior detected from IP: $ipAddress")
            markSuspicious(ipAddress)
            return false
        }
        
        // Request allowed
        recordRequest(ipAddress)
        return true
    }
    
    /**
     * Rate limiting check
     */
    private fun checkRateLimit(ipAddress: String): Boolean {
        val now = System.currentTimeMillis()
        val lastTimestamp = requestTimestamps[ipAddress] ?: 0L
        
        // Reset counter if more than 1 minute has passed
        if (now - lastTimestamp > 60000) {
            requestCounts[ipAddress] = AtomicInteger(0)
            requestTimestamps[ipAddress] = now
        }
        
        val count = requestCounts.getOrPut(ipAddress) { AtomicInteger(0) }
        return count.incrementAndGet() <= MAX_REQUESTS_PER_MINUTE
    }
    
    /**
     * Detect anomalous request patterns
     */
    private fun detectAnomaly(ipAddress: String): Boolean {
        val count = requestCounts[ipAddress]?.get() ?: 0
        val timestamp = requestTimestamps[ipAddress] ?: System.currentTimeMillis()
        val elapsedMinutes = (System.currentTimeMillis() - timestamp) / 60000.0
        
        if (elapsedMinutes > 0) {
            val requestsPerMinute = count / elapsedMinutes
            return requestsPerMinute > (normalRequestPattern * anomalyThreshold)
        }
        
        return false
    }
    
    /**
     * Record successful request
     */
    private fun recordRequest(ipAddress: String) {
        val count = requestCounts.getOrPut(ipAddress) { AtomicInteger(0) }
        count.incrementAndGet()
        requestTimestamps[ipAddress] = System.currentTimeMillis()
    }
    
    /**
     * Mark IP as suspicious
     */
    private fun markSuspicious(ipAddress: String) {
        val violations = suspiciousIPs.getOrPut(ipAddress) { 0 } + 1
        suspiciousIPs[ipAddress] = violations
        
        // Auto-blacklist after 3 violations
        if (violations >= 3) {
            blacklistIP(ipAddress)
        }
    }
    
    /**
     * Add IP to blacklist
     */
    fun blacklistIP(ipAddress: String) {
        blacklistedIPs.add(ipAddress)
        Log.e(TAG, "🔥 IP BLACKLISTED: $ipAddress")
    }
    
    /**
     * Remove IP from blacklist
     */
    fun whitelistIP(ipAddress: String) {
        blacklistedIPs.remove(ipAddress)
        suspiciousIPs.remove(ipAddress)
        Log.d(TAG, "✅ IP whitelisted: $ipAddress")
    }
    
    /**
     * Periodic cleanup of old entries
     */
    private fun startCleanupTask() {
        CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                delay(300000) // 5 minutes
                cleanupOldEntries()
            }
        }
    }
    
    /**
     * Remove entries older than 1 hour
     */
    private fun cleanupOldEntries() {
        val now = System.currentTimeMillis()
        val oneHourAgo = now - 3600000
        
        requestTimestamps.entries.removeIf { it.value < oneHourAgo }
        requestCounts.keys.removeIf { !requestTimestamps.containsKey(it) }
        
        Log.d(TAG, "🧹 Cleanup completed. Active IPs: ${requestCounts.size}")
    }
    
    /**
     * Get firewall statistics
     */
    fun getStats(): Map<String, Any> {
        return mapOf(
            "active_ips" to requestCounts.size,
            "blacklisted_ips" to blacklistedIPs.size,
            "suspicious_ips" to suspiciousIPs.size,
            "total_requests" to requestCounts.values.sumOf { it.get() }
        )
    }
}
