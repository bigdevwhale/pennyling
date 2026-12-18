package app.pennyling

import app.pennyling.domain.Spans
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** «С … по …» in the chronicle (#31): both ends count, the order doesn't matter. */
class SpanTest {
    @Test fun ownDaysBothEndsIn() {
        val a = LocalDate.of(2026, 12, 5).toEpochDay(); val b = LocalDate.of(2026, 12, 10).toEpochDay()
        val s = Spans.custom(b, a)
        assertEquals(a, s.from); assertEquals(b, s.to); assertEquals(6, s.days)
        assertEquals(1, Spans.custom(a, a).days)
    }

    /** Money that comes every N days, weeks or months, counted from a day it came (#21). */
    @Test fun flexiblePeriod() {
        fun day(m: Int, d: Int, y: Int = 2026) = LocalDate.of(y, m, d).toEpochDay()
        val P = app.pennyling.domain.Period
        val fri = app.pennyling.domain.Pay(every = "w", from = day(12, 4))
        assertEquals(day(12, 11), P.of(day(12, 16), fri).start); assertEquals(7, P.of(day(12, 16), fri).days)
        assertEquals(day(12, 18), P.of(day(12, 18), fri).start)
        assertEquals(day(11, 27), P.of(day(12, 3), fri).start)   // before the anchor too
        val three = app.pennyling.domain.Pay(every = "3d", from = day(12, 1))
        assertEquals(day(12, 16), P.of(day(12, 18), three).start); assertEquals(3, P.of(day(12, 18), three).days)
        val two = app.pennyling.domain.Pay(every = "2m", from = day(10, 15))
        assertEquals(day(12, 15), P.of(day(12, 18), two).start); assertEquals(day(2, 14, 2027), P.of(day(12, 18), two).end)
        assertEquals(day(10, 15), P.of(day(12, 14), two).start)
        assertEquals(day(8, 15), P.of(day(10, 1), two).start)
        assertEquals(true, app.pennyling.domain.Pay(day = 10).monthly)
        assertEquals(day(12, 10), P.of(day(12, 18), app.pennyling.domain.Pay(day = 10)).start)
    }

    /** A salary paid at noon isn't in the purse in the morning (#24). */
    @Test fun billTime() {
        val today = 20000L
        val b = app.pennyling.data.Bill(title = "Зарплата", amount = 100, next = today, income = true, time = 12 * 60)
        assertEquals(false, app.pennyling.domain.Bills.due(b, today, 9 * 60))
        assertEquals(true, app.pennyling.domain.Bills.due(b, today, 12 * 60))
        assertEquals(true, app.pennyling.domain.Bills.due(b, today + 1, 0))
        assertEquals(true, app.pennyling.domain.Bills.due(b.copy(time = -1), today, 0))
    }
}
