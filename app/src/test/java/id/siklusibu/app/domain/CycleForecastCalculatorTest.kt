package id.siklusibu.app.domain

import id.siklusibu.app.data.CycleEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CycleForecastCalculatorTest {
    @Test
    fun averagesRecordedIntervalsAndProjectsFromLatestStart() {
        val entries = listOf("2026-05-01", "2026-05-29", "2026-06-26").map { CycleEntry(startDate = it) }
        val result = CycleForecastCalculator.calculate(entries, LocalDate.parse("2026-06-30"))
        assertEquals(28, result.averageCycleDays)
        assertEquals(LocalDate.parse("2026-07-24"), result.expectedNextStart)
        assertEquals(2, result.sampleCount)
    }

    @Test
    fun doesNotEstimateWithoutTwoPeriodStarts() {
        val result = CycleForecastCalculator.calculate(
            listOf(CycleEntry(startDate = "2026-06-01")), LocalDate.parse("2026-06-10"),
        )
        assertNull(result.expectedNextStart)
        assertNull(result.averageCycleDays)
    }

    @Test
    fun ignoresUnreasonableIntervals() {
        val entries = listOf("2025-01-01", "2025-07-01", "2025-07-29").map { CycleEntry(startDate = it) }
        val result = CycleForecastCalculator.calculate(entries, LocalDate.parse("2025-08-01"))
        assertEquals(28, result.averageCycleDays)
        assertEquals(LocalDate.parse("2025-08-26"), result.expectedNextStart)
    }
}
