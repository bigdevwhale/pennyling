package app.pennyling.domain

import app.pennyling.data.Bill
import app.pennyling.data.Cat
import app.pennyling.data.Tx
import java.time.LocalDate
import kotlin.math.max

/** Built-in categories: the key, names, and for spending ones the keeper is found by the key. */
data class CatSeed(val key: String, val ru: String, val en: String, val income: Boolean = false, val icon: String = "")

object Cats {
    val seeds = listOf(
        CatSeed("food", "Продукты", "Groceries"), CatSeed("cafe", "Кафе и доставка", "Cafés & delivery"),
        CatSeed("home", "Дом и коммуналка", "Home & utilities"), CatSeed("transport", "Транспорт", "Transport"),
        CatSeed("health", "Здоровье", "Health"), CatSeed("shopping", "Покупки и одежда", "Shopping & clothes"),
        CatSeed("fun", "Развлечения", "Fun"), CatSeed("hobby", "Хобби", "Hobbies"), CatSeed("connect", "Связь и подписки", "Phone & subscriptions"),
        CatSeed("family", "Семья и дети", "Family & kids"), CatSeed("gifts", "Подарки", "Gifts"),
        CatSeed("travel", "Путешествия", "Travel"), CatSeed("care", "Уход за собой", "Self-care"),
        CatSeed("learn", "Учёба и книги", "Learning & books"), CatSeed("other", "Разное", "Other"),
        CatSeed("salary", "Зарплата", "Salary", true, "WALLET"), CatSeed("side", "Подработка", "Side work", true, "SPARK"),
        CatSeed("gift_in", "Подарили", "Gifts received", true, "GIFT"), CatSeed("back", "Возвраты и кешбэк", "Refunds & cashback", true, "SWAP"),
        CatSeed("other_in", "Другое", "Other income", true, "COIN"),
    )

    fun defaults(): List<Cat> = seeds.mapIndexed { i, s ->
        Cat(name = tr(s.ru, s.en), income = s.income, keeper = Pets.keeperOf(s.key)?.id.orEmpty(), icon = s.icon, order = i, key = s.key)
    }

    /**
     * Built-in categories added in later versions, for a burrow set up before them. Each goes in right after the
     * built-in one before it in [seeds]. A category of the user's own with the same name becomes the built-in one
     * (it keeps its records and gets the keeper, unless it already has one).
     * Returns the categories to update (with every order) or an empty list when nothing is missing.
     */
    fun missing(have: List<Cat>): List<Cat> {
        val out = have.sortedWith(compareBy({ it.order }, { it.id })).toMutableList()
        var changed = false
        seeds.forEachIndexed { i, s ->
            if (out.any { it.key == s.key }) return@forEachIndexed
            val keeper = Pets.keeperOf(s.key)?.id.orEmpty()
            val own = out.indexOfFirst { it.key.isEmpty() && it.income == s.income && it.name.trim().lowercase() in setOf(s.ru.lowercase(), s.en.lowercase()) }
            if (own >= 0) out[own] = out[own].copy(key = s.key, keeper = out[own].keeper.ifEmpty { keeper })
            else {
                val prev = seeds.subList(0, i).asReversed().firstNotNullOfOrNull { p -> out.indexOfFirst { it.key == p.key }.takeIf { it >= 0 } } ?: -1
                out.add(prev + 1, Cat(name = tr(s.ru, s.en), income = s.income, keeper = keeper, icon = s.icon, key = s.key))
            }
            changed = true
        }
        return if (changed) out.mapIndexed { i, c -> c.copy(order = i) } else emptyList()
    }

    /** [ids] in their new order, placed into the slots the same categories held among [all]; returns every category with its order. */
    fun reorder(all: List<Cat>, ids: List<Long>): List<Cat> {
        val sorted = all.sortedWith(compareBy({ it.order }, { it.id }))
        val moved = ids.mapNotNull { id -> sorted.firstOrNull { it.id == id } }.iterator()
        val set = ids.toSet()
        return sorted.map { if (it.id in set && moved.hasNext()) moved.next() else it }.mapIndexed { i, c -> c.copy(order = i) }
    }
}

/**
 * When money comes (#21): monthly on [day] of the month ([every] empty), or every N days, weeks or months
 * counted from [from] – a day it came. Several times a week is every 2–3 days; once in two months is "2m".
 */
data class Pay(val day: Int = 1, val every: String = "", val from: Long = 0) {
    val monthly get() = every.isEmpty() || from <= 0
}

/** The stretch money must last, after «на»: «месяц», «неделю», «2 недели», «3 дня» (#21). */
fun stretch(p: Pay): String {
    if (p.monthly) return tr("месяц", "a month")
    val e = Bills.every(p.every); val n = e.n.toLong()
    if (n == 1L) return when (e.unit) { 'd' -> tr("день", "a day"); 'w' -> tr("неделю", "a week"); 'y' -> tr("год", "a year"); else -> tr("месяц", "a month") }
    return when (e.unit) {
        'd' -> tr("$n ${plural(n, "день", "дня", "дней")}", "$n days")
        'w' -> tr("$n ${plural(n, "неделю", "недели", "недель")}", "$n weeks")
        'y' -> tr("$n ${plural(n, "год", "года", "лет")}", "$n years")
        else -> tr("$n ${plural(n, "месяц", "месяца", "месяцев")}", "$n months")
    }
}

/** The pay period: from payday to the day before the next one. Its days are «winter» counting down to spring. */
data class Period(val start: Long, val end: Long) {
    val days get() = (end - start + 1).toInt()
    fun has(day: Long) = day in start..end
    fun left(today: Long) = (end - today + 1).toInt().coerceAtLeast(1)
    /** 0 right after payday, 1 on its last day. */
    fun winter(today: Long) = ((today - start + .5f) / days).coerceIn(0f, 1f)
    fun prev(pay: Pay) = of(start - 1, pay)
    fun next(pay: Pay) = of(end + 1, pay)

    companion object {
        private fun payOn(year: Int, month: Int, payday: Int): LocalDate {
            val first = LocalDate.of(year, month, 1)
            return first.withDayOfMonth(minOf(payday.coerceIn(1, 31), first.lengthOfMonth()))
        }
        fun of(day: Long, pay: Pay): Period {
            if (!pay.monthly) {
                val e = Bills.every(pay.every); val n = e.n.coerceAtLeast(1).toLong()
                if (e.unit == 'd' || e.unit == 'w') {
                    val len = n * (if (e.unit == 'w') 7 else 1)
                    val s = pay.from + Math.floorDiv(day - pay.from, len) * len
                    return Period(s, s + len - 1)
                }
                val months = n * (if (e.unit == 'y') 12 else 1)
                val a = LocalDate.ofEpochDay(pay.from); val d = LocalDate.ofEpochDay(day)
                var k = Math.floorDiv(java.time.temporal.ChronoUnit.MONTHS.between(a, d), months)
                while (a.plusMonths(k * months).isAfter(d)) k--
                while (!a.plusMonths((k + 1) * months).isAfter(d)) k++
                return Period(a.plusMonths(k * months).toEpochDay(), a.plusMonths((k + 1) * months).toEpochDay() - 1)
            }
            val payday = pay.day
            val d = LocalDate.ofEpochDay(day)
            var s = payOn(d.year, d.monthValue, payday)
            if (s.isAfter(d)) { val p = d.minusMonths(1); s = payOn(p.year, p.monthValue, payday) }
            val n = s.plusMonths(1).let { payOn(it.year, it.monthValue, payday) }
            return Period(s.toEpochDay(), n.toEpochDay() - 1)
        }
    }
}

/**
 * Today's ration: what the rest of the budget allows per day, after the regular payments still to come.
 * [left] is what's left of it today; [pantry] what's left of the whole period's budget.
 */
data class Ration(
    val period: Period, val budget: Long, val spent: Long, val spentToday: Long, val reserved: Long,
    val perDay: Long, val left: Long, val pantry: Long, val daysLeft: Int, val stash: Long, val forecast: Long,
) {
    val over get() = left < 0
    /** How full today's acorns are, 0..1. */
    val acorns get() = if (perDay <= 0) 0f else (left.toFloat() / perDay).coerceIn(0f, 1f)

    companion object {
        /** [apart]: accounts whose spending has a budget of its own, the savings pots (#17, #12). */
        fun of(txs: List<Tx>, bills: List<Bill>, budget: Long, payday: Pay, today: Long, apart: Set<Long> = emptySet()): Ration {
            val p = Period.of(today, payday)
            val spends = txs.filter { it.kind == Tx.SPEND && p.has(it.day) && it.accountId !in apart }
            val before = spends.filter { it.day < today }.sumOf { it.amount }
            val todayAll = spends.filter { it.day == today }
            val billToday = todayAll.filter { it.billId != 0L }.sumOf { it.amount }
            val spentToday = todayAll.filter { it.billId == 0L }.sumOf { it.amount }
            val reserved = bills.filter { it.active && !it.income }.sumOf { b -> Bills.dueIn(b, today, p.end).size * b.amount }
            val daysLeft = p.left(today)
            val perDay = max(0, budget - before - billToday - reserved) / daysLeft / 100 * 100
            val spent = before + billToday + spentToday
            val elapsed = (today - p.start).toInt()
            // what was set aside versus an even share of the budget, up to yesterday
            val even = if (p.days > 0) budget * elapsed / p.days else 0
            val stash = max(0, even - before)
            // where the period will end at the pace so far
            val pace = if (elapsed > 0) before.toDouble() / elapsed else spentToday.toDouble()
            val forecast = (before + spentToday + billToday + reserved + pace * (daysLeft - 1)).toLong()
            return Ration(p, budget, spent, spentToday, reserved, perDay, perDay - spentToday, budget - spent - reserved, daysLeft, stash, forecast)
        }
    }
}

/** Regular payments: when they fall. */
object Bills {
    /** A bill's period: every [n] days ('d'), weeks ('w'), months ('m') or years ('y'). Stored as "m", "2m", "10d"… */
    data class Every(val n: Int, val unit: Char) { val code get() = if (n == 1) unit.toString() else "$n$unit" }

    fun every(code: String): Every {
        val unit = code.lastOrNull()?.takeIf { it in "dwmy" } ?: return Every(1, 'm')
        val n = code.dropLast(1).toIntOrNull() ?: 1
        return Every(n.coerceIn(1, 999), unit)
    }

    fun step(b: Bill, day: Long): Long {
        val d = LocalDate.ofEpochDay(day)
        val e = every(b.every)
        return when (e.unit) {
            'd' -> day + e.n
            'w' -> day + 7L * e.n
            'y' -> d.plusYears(e.n.toLong()).toEpochDay()
            else -> d.plusMonths(e.n.toLong()).toEpochDay()
        }
    }
    /** Whether a bill is to be posted now: a day gone by, or today once its time has come (#24). */
    fun due(b: Bill, today: Long, minute: Int): Boolean = b.next < today || b.next == today && (b.time < 0 || minute >= b.time)

    /** Days in from..to the bill falls on (from its next date on). */
    fun dueIn(b: Bill, from: Long, to: Long): List<Long> {
        val out = ArrayList<Long>(); var d = b.next; var guard = 0
        while (d <= to && guard++ < 60) { if (d >= from) out += d; d = step(b, d) }
        return out
    }
    /** What a bill costs a year. */
    fun yearly(b: Bill): Long {
        val e = every(b.every)
        return when (e.unit) { 'd' -> b.amount * 365; 'w' -> b.amount * 52; 'y' -> b.amount; else -> b.amount * 12 } / e.n
    }
    fun monthly(b: Bill): Long = yearly(b) / 12
}
