package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.*
import org.junit.Test

class TermuxCommandPolicyTest {
    @Test fun externalCommandIsExactArgument() {
        val command = "printf '%s\\n' \"\$HOME\"; echo 'a,b'"
        val plan = TermuxCommandPolicy.external(command)
        assertEquals("\$PREFIX/bin/sh", plan.executable)
        assertEquals(listOf("-c", command), plan.arguments)
    }

    @Test fun rishPlanKeepsCommandOutOfWrapperAndSanitizesEnvironment() {
        val command = "echo a; echo '\$HOME'; printf b"
        val digest = "a".repeat(64)
        val plan = TermuxCommandPolicy.rish(command, digest, digest,
            mapOf("BOOTCLASSPATH" to "/system/framework/framework.jar", "LD_PRELOAD" to "/bad.so",
                "PATH" to "/bad", "BASH_ENV" to "/bad"))
        assertEquals(command, plan.arguments[3])
        assertFalse(plan.arguments[1].contains(command))
        assertTrue(plan.arguments[1].contains("/system/bin/id -u"))
        assertTrue(plan.arguments[1].contains("!= 2000"))
        assertTrue(plan.arguments[1].contains("/system/bin/toybox sha256sum"))
        assertTrue(plan.arguments[1].contains("/system/bin/env -i"))
        assertTrue(plan.arguments.contains("RISH_APPLICATION_ID=com.termux"))
        assertTrue(plan.arguments.contains("BOOTCLASSPATH=/system/framework/framework.jar"))
        assertFalse(plan.arguments.any { it.startsWith("LD_PRELOAD=") || it.startsWith("BASH_ENV=") || it == "PATH=/bad" })
    }

    @Test fun blankNulAndOversizedCommandsRejected() {
        assertFalse(TermuxCommandPolicy.valid(" "))
        assertFalse(TermuxCommandPolicy.valid("a\u0000b"))
        assertFalse(TermuxCommandPolicy.valid("x".repeat(TermuxCommandPolicy.MAX_COMMAND + 1)))
        assertTrue(TermuxCommandPolicy.valid("x".repeat(TermuxCommandPolicy.MAX_COMMAND)))
    }
}
