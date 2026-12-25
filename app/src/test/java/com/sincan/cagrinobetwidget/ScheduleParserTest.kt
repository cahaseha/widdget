package com.sincan.cagrinobetwidget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ScheduleParserTest {

    @Test
    fun parsesRowspanTableAndFindsCagriTaspinar() {
        val sampleHtml = """
            <html><body>
            <table>
              <tr>
                <td>TARİH</td>
                <td>GÜN</td>
                <td>DR. İREM AYŞE ATASOY</td>
                <td>DR. ÇAĞRI<br/>TAŞPINAR</td>
                <td>DR. ÖZGE YANIK</td>
              </tr>
              <tr>
                <td>24.12.2026</td>
                <td>PERŞEMBE</td>
                <td rowspan="3">ÜCRETSİZ İZİN</td>
                <td>POL9</td>
                <td>YENİKENT POL1</td>
              </tr>
              <tr>
                <td>25.12.2026</td>
                <td>CUMA</td>
                <td>12.CADDE POL1</td>
                <td>NÖBET İZNİ</td>
              </tr>
              <tr>
                <td>26.12.2026</td>
                <td>CUMARTESİ</td>
                <td></td>
                <td>ACİL NÖBET</td>
              </tr>
            </table>
            </body></html>
        """.trimIndent()

        val friday = ScheduleParser.parseHtml(sampleHtml, "ÇAĞRI TAŞPINAR", LocalDate.of(2026, 12, 25))
        assertEquals(DutyResult.Assigned("12.CADDE POL1", "25.12.2026"), friday)
        assertEquals("Bugün '12.CADDE POL1' buradasın", ScheduleParser.formatWidgetText(friday))

        val saturday = ScheduleParser.parseHtml(sampleHtml, "ÇAĞRI TAŞPINAR", LocalDate.of(2026, 12, 26))
        assertEquals(DutyResult.DayOff("26.12.2026"), saturday)
        assertEquals("Bugün görev görünmüyor", ScheduleParser.formatWidgetText(saturday))
    }
}
