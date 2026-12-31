package az.pekstudios.peksubs.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CurrencyTest {

    @Test
    fun `most currencies have two digits`() {
        assertThat(Currency.of("AZN")?.digits).isEqualTo(2)
        assertThat(Currency.of("USD")?.digits).isEqualTo(2)
    }

    @Test
    fun `some currencies have no digits, and some have three`() {
        assertThat(Currency.of("JPY")?.digits).isEqualTo(0)
        assertThat(Currency.of("KWD")?.digits).isEqualTo(3)
    }

    @Test
    fun `an unknown currency is not guessed`() {
        assertThat(Currency.of("ABC")).isNull()
        assertThat(Currency.of("")).isNull()
        assertThat(Currency.of("azn")).isNull()
    }

    @Test
    fun `the list has every currency once, sorted by its code`() {
        val codes = Currency.all.map { it.code }

        assertThat(codes).containsNoDuplicates()
        assertThat(codes).isInOrder()
        assertThat(codes).containsAtLeast("AZN", "EUR", "GEL", "RUB", "TRY", "USD")
    }

    @Test
    fun `every code has three big letters`() {
        assertThat(Currency.all.filterNot { it.code.matches(Regex("[A-Z]{3}")) }).isEmpty()
    }
}
