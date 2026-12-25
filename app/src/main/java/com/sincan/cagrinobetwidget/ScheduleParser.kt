package com.sincan.cagrinobetwidget

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed class DutyResult {
    data class Assigned(val place: String, val dateText: String) : DutyResult()
    data class DayOff(val dateText: String) : DutyResult()
    data class NotFound(val reason: String) : DutyResult()
}

object ScheduleParser {

    const val DEFAULT_URL = "https://sincaneah.saglik.gov.tr/TR-216563/cocuk-sagligi-ve--hastaliklari.html"
    const val DEFAULT_DOCTOR_NAME = "ÇAĞRI TAŞPINAR"

    private val TURKEY_ZONE: ZoneId = ZoneId.of("Europe/Istanbul")
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun fetchTodayDuty(
        url: String = DEFAULT_URL,
        doctorName: String = DEFAULT_DOCTOR_NAME,
        targetDate: LocalDate = LocalDate.now(TURKEY_ZONE)
    ): DutyResult {
        val doc = Jsoup.connect(url)
            .userAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36")
            .timeout(15_000)
            .get()

        return parseHtml(doc.html(), doctorName, targetDate)
    }

    fun parseHtml(
        html: String,
        doctorName: String = DEFAULT_DOCTOR_NAME,
        targetDate: LocalDate = LocalDate.now(TURKEY_ZONE)
    ): DutyResult {
        val doc = Jsoup.parse(html)
        val normalizedDoctor = normalizeForMatch(doctorName)
        val targetDateStr = targetDate.format(DATE_FORMATTER)

        val tables = doc.select("table")
        for (table in tables) {
            val grid = expandTableToGrid(table)
            if (grid.isEmpty()) continue

            // Doktor sütununu bul (genellikle ilk 1-3 satır içinde başlık yer alır)
            var doctorCol = -1
            var headerRowIndex = -1
            val maxHeaderScan = minOf(grid.size, 5)
            for (r in 0 until maxHeaderScan) {
                val row = grid[r]
                for (c in row.indices) {
                    if (normalizeForMatch(row[c]).contains(normalizedDoctor)) {
                        doctorCol = c
                        headerRowIndex = r
                        break
                    }
                }
                if (doctorCol != -1) break
            }

            if (doctorCol == -1) continue

            // Bugünün tarihini içeren satırı bul
            for (r in (headerRowIndex + 1) until grid.size) {
                val row = grid[r]
                val firstCell = row.firstOrNull()?.let { cleanText(it) } ?: continue
                if (matchesDate(firstCell, targetDate, targetDateStr)) {
                    val rawDuty = row.getOrNull(doctorCol)?.let { cleanText(it) }.orEmpty()
                    return if (rawDuty.isNotEmpty()) {
                        DutyResult.Assigned(place = rawDuty, dateText = targetDateStr)
                    } else {
                        DutyResult.DayOff(dateText = targetDateStr)
                    }
                }
            }

            return DutyResult.NotFound("Bugünün ($targetDateStr) listesi henüz yayınlanmamış")
        }

        return DutyResult.NotFound("Doktor listede bulunamadı")
    }

    fun formatWidgetText(result: DutyResult): String {
        return when (result) {
            is DutyResult.Assigned -> "Bugün '${result.place}' buradasın"
            is DutyResult.DayOff -> "Bugün görev görünmüyor"
            is DutyResult.NotFound -> "Bugün liste bulunamadı"
        }
    }

    /**
     * HTML tablosundaki rowspan ve colspan niteliklerini açarak
     * her satır/sütun indeksinin gerçek görsel konumla birebir eşleşmesini sağlar.
     * (Örneğin "ÜCRETSİZ İZİN" gibi birden fazla günü kapsayan birleştirilmiş hücreler
     * sağdaki doktor sütunlarının kaymasını önler.)
     */
    internal fun expandTableToGrid(table: Element): List<List<String>> {
        val rows = table.select("tr")
        val grid = mutableListOf<MutableList<String?>>()

        for (r in rows.indices) {
            while (grid.size <= r) {
                grid.add(mutableListOf())
            }
            val currentRow = grid[r]
            var colIndex = 0
            val cells = rows[r].select("> th, > td")

            for (cell in cells) {
                while (colIndex < currentRow.size && currentRow[colIndex] != null) {
                    colIndex++
                }

                val text = cleanText(cell.text())
                val rowspan = cell.attr("rowspan").toIntOrNull()?.coerceAtLeast(1) ?: 1
                val colspan = cell.attr("colspan").toIntOrNull()?.coerceAtLeast(1) ?: 1

                for (dr in 0 until rowspan) {
                    val targetRowIdx = r + dr
                    while (grid.size <= targetRowIdx) {
                        grid.add(mutableListOf())
                    }
                    val targetRow = grid[targetRowIdx]
                    while (targetRow.size < colIndex + colspan) {
                        targetRow.add(null)
                    }
                    for (dc in 0 until colspan) {
                        if (targetRow[colIndex + dc] == null) {
                            targetRow[colIndex + dc] = text
                        }
                    }
                }
                colIndex += colspan
            }
        }

        return grid.map { row -> row.map { it.orEmpty() } }
    }

    private fun matchesDate(cellText: String, targetDate: LocalDate, formattedTarget: String): Boolean {
        val normalized = cellText.replace('/', '.').replace('-', '.')
        if (normalized == formattedTarget || normalized.startsWith(formattedTarget)) {
            return true
        }
        // Tek haneli gün/ay ihtimali (örn: 5.12.2026)
        val parts = normalized.split('.')
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()
            val year = parts[2].toIntOrNull()
            if (day == targetDate.dayOfMonth && month == targetDate.monthValue && year == targetDate.year) {
                return true
            }
        }
        return false
    }

    private fun cleanText(raw: String): String {
        return raw.replace(' ', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    internal fun normalizeForMatch(raw: String): String {
        return cleanText(raw)
            .uppercase(Locale("tr", "TR"))
            .replace('İ', 'I')
            .replace('Ç', 'C')
            .replace('Ğ', 'G')
            .replace('Ö', 'O')
            .replace('Ş', 'S')
            .replace('Ü', 'U')
            .replace(Regex("[^A-Z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
