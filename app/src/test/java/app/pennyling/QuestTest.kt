package app.pennyling

import app.pennyling.data.Tx
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A note added when a record is edited completes the week's task just as one typed at once (#33). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class QuestTest {
    @Test fun notesAddedLaterCount() = runBlocking {
        val c = AppContainer(RuntimeEnvironment.getApplication())
        c.begin("RUB", 1, 0, 0, 0, emptyList())
        c.settings.update { it.copy(quests = listOf("notes5")) }
        val cat = c.dao.catList().first().id; val acc = c.dao.accountList().first().id; val day = c.clock()
        repeat(5) { c.addTx(Tx(amount = 100, catId = cat, accountId = acc, day = day, at = it.toLong())) }
        assertFalse("notes5" in c.settings.now().questsDone)
        val txs = c.dao.txList()
        txs.take(4).forEach { c.updateTx(it.copy(note = "x")) }
        assertFalse("notes5" in c.settings.now().questsDone)
        val before = c.settings.now().crumbs
        c.updateTx(txs.last().copy(note = "x"))
        assertTrue("notes5" in c.settings.now().questsDone)
        val after = c.settings.now().crumbs
        assertTrue(after >= before + 15)
        // once only
        c.updateTx(txs.last().copy(note = "y"))
        assertEquals(after, c.settings.now().crumbs)
        c.db.close()
    }
}
