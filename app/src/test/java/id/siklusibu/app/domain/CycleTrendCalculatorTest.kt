package id.siklusibu.app.domain

import id.siklusibu.app.data.CycleEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CycleTrendCalculatorTest {
    @Test
    fun calculatesAverageAndRangeFromRecentCycleStarts() {
        val entries = listOf("2026-04-01", "2026-04-29", "2026-05-27", "2026-06-24")
            .map { CycleEntry(startDate = it, endDate = it.replace("-01", "-05")) }
        val trend = CycleTrendCalculator.calculate(entries, 6, LocalDate.parse("2026-06-30"))
        assertEquals(3, trend.sampleCount)
        assertEquals(28.0, trend.averageCycleDays!!, 0.01)
        assertEquals(28, trend.shortestCycleDays)
        assertEquals(28, trend.longestCycleDays)
    }

    @Test
    fun emptyHistoryHasNoEstimateOrTrend() {
        val trend = CycleTrendCalculator.calculate(emptyList(), 3, LocalDate.parse("2026-06-30"))
        val forecast = CycleForecastCalculator.calculate(emptyList(), LocalDate.parse("2026-06-30"))
        assertEquals(0, trend.sampleCount)
        assertNull(trend.averageCycleDays)
        assertNull(forecast.expectedNextStart)
    }

    @Test
    fun ignoresVeryLongIntervalsInIrregularHistory() {
        val entries = listOf("2025-01-01", "2025-06-01", "2025-06-29")
            .map { CycleEntry(startDate = it) }
        val trend = CycleTrendCalculator.calculate(entries, 6, LocalDate.parse("2025-07-01"))
        val forecast = CycleForecastCalculator.calculate(entries, LocalDate.parse("2025-07-01"))
        assertEquals(1, trend.sampleCount)
        assertEquals(28.0, trend.averageCycleDays!!, 0.01)
        assertEquals(28, forecast.averageCycleDays)
    }
}
