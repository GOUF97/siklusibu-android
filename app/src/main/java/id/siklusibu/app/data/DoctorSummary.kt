package id.siklusibu.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DoctorSummary {
    fun create(cycles: List<CycleEntry>, logs: List<DailyLog>, today: LocalDate = LocalDate.now()): String {
        val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID"))
        val cutoff = today.minusMonths(6)
        val recentCycles = cycles.filter { runCatching { !LocalDate.parse(it.startDate).isBefore(cutoff) }.getOrDefault(false) }
            .sortedBy { it.startDate }
        val recentLogs = logs.filter { runCatching { !LocalDate.parse(it.date).isBefore(cutoff) }.getOrDefault(false) }
            .sortedBy { it.date }
        val cycleLengths = recentCycles.zipWithNext().mapNotNull { (first, second) ->
            runCatching { java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(first.startDate), LocalDate.parse(second.startDate)).toInt() }.getOrNull()
        }.filter { it in 1..90 }
        val average = cycleLengths.takeIf { it.isNotEmpty() }?.average()?.let { "%.1f".format(Locale("id", "ID"), it) } ?: "Belum cukup data"
        return buildString {
            appendLine("SIAP KE DOKTER — SiklusIbu")
            appendLine("Dibuat: ${today.format(formatter)}")
            appendLine("Periode ringkasan: enam bulan terakhir")
            appendLine("Rata-rata panjang siklus: $average hari")
            appendLine("")
            appendLine("CATATAN HAID")
            if (recentCycles.isEmpty()) appendLine("Belum ada catatan.")
            recentCycles.forEach { cycle ->
                val start = runCatching { LocalDate.parse(cycle.startDate).format(formatter) }.getOrDefault(cycle.startDate)
                val end = cycle.endDate?.let { runCatching { LocalDate.parse(it).format(formatter) }.getOrDefault(it) } ?: "masih berlangsung"
                appendLine("• $start – $end")
            }
            appendLine("")
            appendLine("CATATAN HARIAN")
            if (recentLogs.isEmpty()) appendLine("Belum ada catatan gejala.")
            recentLogs.forEach { log ->
                val date = runCatching { LocalDate.parse(log.date).format(formatter) }.getOrDefault(log.date)
                val details = listOfNotNull(
                    log.flow?.let { "aliran $it/5" }, log.pain?.let { "nyeri $it/5" },
                    log.mood?.let { "mood $it" }, log.energy?.let { "energi $it/5" },
                    log.sleepHours?.let { "tidur ${it} jam" }, log.note,
                ).joinToString("; ")
                appendLine("• $date${if (details.isNotBlank()) ": $details" else ""}")
            }
            appendLine("")
            appendLine("Catatan ini membantu percakapan dengan tenaga kesehatan dan bukan diagnosis medis.")
        }
    }
}
