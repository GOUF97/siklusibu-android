package id.siklusibu.app.domain

import id.siklusibu.app.data.CycleEntry
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class CycleTrend(
    val sampleCount: Int,
    val averageCycleDays: Double?,
    val shortestCycleDays: Int?,
    val longestCycleDays: Int?,
    val averagePeriodDays: Double?,
)

object CycleTrendCalculator {
    fun calculate(entries: List<CycleEntry>, months: Int, today: LocalDate = LocalDate.now()): CycleTrend {
        val cutoff = today.minusMonths(months.toLong())
        val dated = entries.mapNotNull { entry ->
            runCatching { LocalDate.parse(entry.startDate) to entry }.getOrNull()
        }.sortedBy { it.first }
        val lengths = dated.zipWithNext().mapNotNull { (first, second) ->
            if (second.first.isBefore(cutoff)) return@mapNotNull null
            ChronoUnit.DAYS.between(first.first, second.first).toInt().takeIf { it in 1..90 }
        }
        val periodLengths = dated.mapNotNull { (start, entry) ->
            val end = entry.endDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return@mapNotNull null
            if (start.isBefore(cutoff)) return@mapNotNull null
            ChronoUnit.DAYS.between(start, end).toInt().plus(1).takeIf { it in 1..20 }
        }
        return CycleTrend(
            sampleCount = lengths.size,
            averageCycleDays = lengths.takeIf { it.isNotEmpty() }?.average(),
            shortestCycleDays = lengths.minOrNull(),
            longestCycleDays = lengths.maxOrNull(),
            averagePeriodDays = periodLengths.takeIf { it.isNotEmpty() }?.average(),
        )
    }
}

data class CycleForecast(
    val expectedNextStart: LocalDate?,
    val averageCycleDays: Int?,
    val sampleCount: Int,
)

object CycleForecastCalculator {
    fun calculate(entries: List<CycleEntry>, today: LocalDate = LocalDate.now()): CycleForecast {
        val starts = entries.mapNotNull { entry ->
            runCatching { LocalDate.parse(entry.startDate) }.getOrNull()
        }.filter { !it.isAfter(today) }.distinct().sorted()
        val lengths = starts.zipWithNext().mapNotNull { (start, next) ->
            ChronoUnit.DAYS.between(start, next).toInt().takeIf { it in 10..90 }
        }
        val latest = starts.lastOrNull() ?: return CycleForecast(null, null, 0)
        val average = lengths.takeIf { it.isNotEmpty() }?.average()?.toInt()
            ?: return CycleForecast(null, null, lengths.size)
        return CycleForecast(latest.plusDays(average.toLong()), average, lengths.size)
    }
}
