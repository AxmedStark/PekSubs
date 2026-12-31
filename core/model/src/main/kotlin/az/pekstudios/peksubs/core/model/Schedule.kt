package az.pekstudios.peksubs.core.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

enum class RepeatUnit { DAY, WEEK, MONTH, YEAR }

/** How often a payment comes. */
sealed interface Repeat {

    data object Once : Repeat

    data class Every(val count: Int, val unit: RepeatUnit) : Repeat {
        init {
            require(count in 1..MOST) { "Can't repeat every $count" }
        }
    }

    private companion object {
        const val MOST = 999
    }
}

/**
 * The dates of a payment.
 *
 * Every date is counted from [firstDate], never from the date before it. So the 31st becomes 28 February,
 * and then 31 March again.
 *
 * @property dayOfMonth the day the payment wants. It differs from the first date only when the first month is
 * too short for it: a payment of the 31st that starts on 28 February.
 */
data class Schedule(val firstDate: LocalDate, val repeat: Repeat, val dayOfMonth: Int = firstDate.dayOfMonth) {
    init {
        val startsOnLastDay = firstDate.dayOfMonth == firstDate.lengthOfMonth()
        require(
            dayOfMonth == firstDate.dayOfMonth ||
                (startsOnLastDay && dayOfMonth in firstDate.dayOfMonth..LONGEST_MONTH),
        ) { "A payment of day $dayOfMonth can't start on $firstDate" }
    }

    /** The first payment on [day] or after it, or null when there are no more. */
    fun nextFrom(day: LocalDate): LocalDate? = when {
        day <= firstDate -> firstDate
        repeat is Repeat.Every -> repeat.nextFrom(day)
        else -> null
    }

    /** All payments from [from] to [to], both days included. */
    fun between(from: LocalDate, to: LocalDate): Sequence<LocalDate> =
        generateSequence(nextFrom(from)) { nextFrom(it.plusDays(1)) }.takeWhile { it <= to }

    /** Jumps close to [day] and looks at two dates, so an old payment is as quick as a new one. */
    private fun Repeat.Every.nextFrom(day: LocalDate): LocalDate {
        val passed = when (unit) {
            RepeatUnit.DAY -> ChronoUnit.DAYS.between(firstDate, day)
            RepeatUnit.WEEK -> ChronoUnit.WEEKS.between(firstDate, day)
            RepeatUnit.MONTH -> ChronoUnit.MONTHS.between(YearMonth.from(firstDate), YearMonth.from(day))
            RepeatUnit.YEAR -> (day.year - firstDate.year).toLong()
        } / count
        return dateAt(passed).takeIf { it >= day } ?: dateAt(passed + 1)
    }

    private fun Repeat.Every.dateAt(index: Long): LocalDate = when (unit) {
        RepeatUnit.DAY -> firstDate.plusDays(index * count)
        RepeatUnit.WEEK -> firstDate.plusWeeks(index * count)
        RepeatUnit.MONTH -> onTheDay(YearMonth.from(firstDate).plusMonths(index * count))
        RepeatUnit.YEAR -> onTheDay(YearMonth.from(firstDate).plusYears(index * count))
    }

    private fun onTheDay(month: YearMonth) = month.atDay(minOf(dayOfMonth, month.lengthOfMonth()))

    private companion object {
        const val LONGEST_MONTH = 31
    }
}
