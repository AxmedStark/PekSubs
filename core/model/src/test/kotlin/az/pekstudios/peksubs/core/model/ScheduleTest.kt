package az.pekstudios.peksubs.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class ScheduleTest {

    @Test
    fun `the 31st comes back after a short month`() {
        val schedule = Schedule(date("2027-01-31"), Repeat.Every(1, RepeatUnit.MONTH))

        assertThat(schedule.firstDates(4)).containsExactly(
            date("2027-01-31"),
            date("2027-02-28"),
            date("2027-03-31"),
            date("2027-04-30"),
        ).inOrder()
    }

    @Test
    fun `a payment on the 31st can be added in February`() {
        val schedule = Schedule(date("2027-02-28"), Repeat.Every(1, RepeatUnit.MONTH), dayOfMonth = 31)

        assertThat(schedule.firstDates(3))
            .containsExactly(date("2027-02-28"), date("2027-03-31"), date("2027-04-30")).inOrder()
    }

    @Test
    fun `29 February comes back in the next leap year`() {
        val schedule = Schedule(date("2028-02-29"), Repeat.Every(1, RepeatUnit.YEAR))

        assertThat(schedule.firstDates(5)).containsExactly(
            date("2028-02-29"),
            date("2029-02-28"),
            date("2030-02-28"),
            date("2031-02-28"),
            date("2032-02-29"),
        ).inOrder()
    }

    @Test
    fun `days and weeks are counted one by one`() {
        assertThat(Schedule(date("2027-02-20"), Repeat.Every(10, RepeatUnit.DAY)).firstDates(3))
            .containsExactly(date("2027-02-20"), date("2027-03-02"), date("2027-03-12")).inOrder()
        assertThat(Schedule(date("2026-12-28"), Repeat.Every(2, RepeatUnit.WEEK)).firstDates(3))
            .containsExactly(date("2026-12-28"), date("2027-01-11"), date("2027-01-25")).inOrder()
    }

    @Test
    fun `every three months goes over the new year`() {
        assertThat(Schedule(date("2026-11-30"), Repeat.Every(3, RepeatUnit.MONTH)).firstDates(3))
            .containsExactly(date("2026-11-30"), date("2027-02-28"), date("2027-05-30")).inOrder()
    }

    @Test
    fun `the next date can be today`() {
        val schedule = Schedule(date("2027-01-15"), Repeat.Every(1, RepeatUnit.MONTH))

        assertThat(schedule.nextFrom(date("2027-03-15"))).isEqualTo(date("2027-03-15"))
        assertThat(schedule.nextFrom(date("2027-03-16"))).isEqualTo(date("2027-04-15"))
    }

    @Test
    fun `before the start the next date is the first one`() {
        val schedule = Schedule(date("2027-01-15"), Repeat.Every(1, RepeatUnit.YEAR))

        assertThat(schedule.nextFrom(date("2020-01-01"))).isEqualTo(date("2027-01-15"))
    }

    @Test
    fun `a payment of one time has no next date after it`() {
        val schedule = Schedule(date("2027-01-15"), Repeat.Once)

        assertThat(schedule.nextFrom(date("2027-01-15"))).isEqualTo(date("2027-01-15"))
        assertThat(schedule.nextFrom(date("2027-01-16"))).isNull()
    }

    @Test
    fun `payments missed while the phone was off are all found, in order and once`() {
        val schedule = Schedule(date("2027-01-31"), Repeat.Every(1, RepeatUnit.MONTH))

        assertThat(schedule.between(date("2027-02-01"), date("2027-04-30")).toList())
            .containsExactly(date("2027-02-28"), date("2027-03-31"), date("2027-04-30")).inOrder()
        assertThat(schedule.between(date("2027-02-01"), date("2027-02-27")).toList()).isEmpty()
        assertThat(schedule.between(date("2027-05-01"), date("2027-04-01")).toList()).isEmpty()
    }

    /** Compares the quick way with simple counting from the start, for every day of four years. */
    @Test
    fun `the next date is always the same as when counted from the start`() {
        val units = mapOf(
            RepeatUnit.DAY to ChronoUnit.DAYS,
            RepeatUnit.WEEK to ChronoUnit.WEEKS,
            RepeatUnit.MONTH to ChronoUnit.MONTHS,
            RepeatUnit.YEAR to ChronoUnit.YEARS,
        )
        for (first in listOf(date("2027-10-31"), date("2028-02-29"))) {
            for ((unit, step) in units) {
                for (count in listOf(1, 2, 5, 13)) {
                    val schedule = Schedule(first, Repeat.Every(count, unit))
                    val counted = List(4 * 366 + 1) { first.plus(it.toLong() * count, step) }
                    repeat(4 * 366) { days ->
                        val day = first.plusDays(days.toLong())
                        assertThat(schedule.nextFrom(day)).isEqualTo(counted.first { it >= day })
                    }
                }
            }
        }
    }

    @Test
    fun `impossible schedules are refused`() {
        assertThrows(IllegalArgumentException::class.java) { Repeat.Every(0, RepeatUnit.MONTH) }
        assertThrows(IllegalArgumentException::class.java) { Repeat.Every(1000, RepeatUnit.YEAR) }
        assertThrows(IllegalArgumentException::class.java) {
            Schedule(date("2027-02-10"), Repeat.Every(1, RepeatUnit.MONTH), dayOfMonth = 31)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Schedule(date("2027-02-28"), Repeat.Every(1, RepeatUnit.MONTH), dayOfMonth = 32)
        }
    }

    private fun Schedule.firstDates(count: Int) = between(firstDate, LocalDate.of(2100, 1, 1)).take(count).toList()

    private fun date(text: String): LocalDate = LocalDate.parse(text)
}
