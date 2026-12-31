package com.monetcarlos.monetsu.manager.starter

import com.monetcarlos.monetsu.manager.R
import org.junit.Assert.*
import org.junit.Test

class StartDiagnosisTest {
    @Test fun failureUsesStableCodesAndNeverIncludesRawOutput() {
        for (reason in StartFailure.entries) {
            val problem = StartProblem.from(StartException(reason, IllegalStateException("private report")))
            assertEquals(reason.message, problem.message)
            assertEquals(reason.name, problem.code)
            assertNotEquals(0, problem.advice(StartChecks(false)))
        }
        assertEquals(R.string.ms_lsposed_unavailable, StartProblem(null).message)
    }

    @Test fun fallbackRetainsTheUnderlyingFailureWithoutRepeatingAnAttempt() {
        val failure = StartException(StartFailure.ROOT_ADB_FALLBACK_FAILED, StartException(StartFailure.PAIR_REQUIRED))
        val problem = StartProblem.from(failure)
        assertEquals("ROOT_ADB_FALLBACK_FAILED → PAIR_REQUIRED", problem.code)
        assertTrue(problem.wireless(R.string.ms_root_start))
        assertEquals(R.string.ms_check_pair, problem.advice(StartChecks(true)))
        assertFalse(StartProblem(StartFailure.ROOT_DENIED).wireless(R.string.ms_root_start))
        assertFalse(StartProblem(StartFailure.TCP_UNAVAILABLE).wireless(R.string.ms_tcp_mode))
        assertFalse(StartProblem(null).wireless(R.string.ms_lsposed_start_title))
    }

    @Test fun unknownWirelessReadingsAreNotReportedAsOff() {
        val problem = StartProblem(StartFailure.DISCOVERY_TIMEOUT)
        val empty = StartChecks(wireless = true)
        assertEquals(R.string.ms_wireless_port_hint, problem.advice(empty))
        assertEquals(R.string.ms_local_network_needed, problem.advice(empty.copy(localAccess = false)))
        assertEquals(R.string.ms_pair_step_wifi, problem.advice(empty.copy(wifi = false)))
        assertEquals(R.string.ms_pair_step_wifi, problem.advice(empty.copy(debugging = false)))
        assertEquals(R.string.ms_check_timeout, StartProblem(StartFailure.SERVICE_TIMEOUT).advice(empty))
    }
}
