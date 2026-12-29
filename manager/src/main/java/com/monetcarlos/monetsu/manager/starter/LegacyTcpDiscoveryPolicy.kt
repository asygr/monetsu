package com.monetcarlos.monetsu.manager.starter

/** Bounded candidates from user input, trusted local properties and remembered settings. */
internal object LegacyTcpDiscoveryPolicy {
    fun parseReportedPorts(output: String): List<Int> = output.lineSequence().take(2)
        .mapNotNull { it.trim().toIntOrNull()?.takeIf { port -> port in 1024..65535 } }.toList()

    fun candidates(current: Int?, entered: Int?, appReported: List<Int>, shellReported: List<Int>,
        remembered: Int?, persistent: Int?, configured: Int): List<Int> {
        // A recorded listener must be verified separately so discovery cannot silently replace ownership.
        if (current != null) return listOf(current).filter { it in 1024..65535 }
        return (listOfNotNull(entered) + appReported.take(2) + shellReported.take(2) +
            listOfNotNull(remembered, persistent, configured, 5555))
            .filter { it in 1024..65535 }.distinct().take(9)
    }
}
