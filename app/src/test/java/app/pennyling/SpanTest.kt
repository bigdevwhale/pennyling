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
}
