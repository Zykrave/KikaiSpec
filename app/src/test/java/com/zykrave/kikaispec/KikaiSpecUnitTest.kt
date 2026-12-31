package com.zykrave.kikaispec

import com.zykrave.kikaispec.core.common.CpuDeltaCalculator
import com.zykrave.kikaispec.core.common.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KikaiSpecUnitTest {

    @Test
    fun cpuDelta_computesAccurateUtilization() {
        val prev = CpuDeltaCalculator.parseStatLine("cpu  1000 100 500 8000 400 0 0 0 0 0")
        val curr = CpuDeltaCalculator.parseStatLine("cpu  1300 100 700 8400 500 0 0 0 0 0")
        assertNotNull(prev)
        assertNotNull(curr)
        // delta total = 1000, delta idle = 500 => active = 500 => 50.0%
        val util = CpuDeltaCalculator.computeUtilizationPercent(prev, curr)
        assertNotNull(util)
        assertEquals(50.0f, util!!, 0.01f)
    }

    @Test
    fun cpuDelta_handlesCounterResetGracefully() {
        val prev = CpuDeltaCalculator.StatSample(total = 5000L, idle = 4000L)
        val curr = CpuDeltaCalculator.StatSample(total = 200L, idle = 150L)
        assertNull(CpuDeltaCalculator.computeUtilizationPercent(prev, curr))
    }

    @Test
    fun cpuDelta_rejectsMalformedLine() {
        assertNull(CpuDeltaCalculator.parseStatLine("intr 123 456 789"))
        assertNull(CpuDeltaCalculator.parseStatLine("cpu bad data"))
    }

    @Test
    fun formatters_formatBytesAndFrequencies() {
        assertEquals("N/A", Formatters.formatBytes(-1L))
        assertEquals("512 B", Formatters.formatBytes(512L))
        assertEquals("2.00 GB", Formatters.formatBytes(2L * 1024L * 1024L * 1024L))
        assertEquals("2.40 GHz", Formatters.formatFrequencyKhz(2_400_000L))
        assertEquals("850 MHz", Formatters.formatFrequencyKhz(850_000L))
        assertEquals("N/A", Formatters.formatFrequencyKhz(null))
    }

    @Test
    fun formatters_escapeCsvProperly() {
        assertEquals("plain", Formatters.escapeCsv("plain"))
        assertEquals("\"hello, world\"", Formatters.escapeCsv("hello, world"))
        assertEquals("\"say \"\"hi\"\"\"", Formatters.escapeCsv("say \"hi\""))
    }

    @Test
    fun formatters_formatSpeedAndWatts() {
        assertTrue(Formatters.formatSpeedBps(2L * 1024L * 1024L).contains("MB/s"))
        assertEquals("5.00 W", Formatters.formatWatts(-5.0f))
        assertEquals("N/A", Formatters.formatWatts(null))
    }
}
