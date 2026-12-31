package az.pekstudios.peksubs.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TypedAmountTest {

    private val manat = checkNotNull(Currency.of("AZN"))
    private val yen = checkNotNull(Currency.of("JPY"))
    private val dinar = checkNotNull(Currency.of("KWD"))

    @Test
    fun `a dot and a comma both start the cents`() {
        assertThat(readAmount("12.50", manat)).isEqualTo(valid(1250))
        assertThat(readAmount("12,50", manat)).isEqualTo(valid(1250))
    }

    @Test
    fun `missing cents are added`() {
        assertThat(readAmount("12", manat)).isEqualTo(valid(1200))
        assertThat(readAmount("12.5", manat)).isEqualTo(valid(1250))
        assertThat(readAmount("12.", manat)).isEqualTo(valid(1200))
        assertThat(readAmount(".5", manat)).isEqualTo(valid(50))
    }

    @Test
    fun `the digits of the currency count`() {
        assertThat(readAmount("1250", yen)).isEqualTo(valid(1250, yen))
        assertThat(readAmount("1,250", dinar)).isEqualTo(valid(1250, dinar))
    }

    @Test
    fun `a copied amount with thousands is read`() {
        assertThat(readAmount("1,234.50", manat)).isEqualTo(valid(123_450))
        assertThat(readAmount("1.234,50", manat)).isEqualTo(valid(123_450))
        assertThat(readAmount("1 234,50", manat)).isEqualTo(valid(123_450))
        assertThat(readAmount("1\u00A0234,50", manat)).isEqualTo(valid(123_450))
        assertThat(readAmount("1'234.50", manat)).isEqualTo(valid(123_450))
        assertThat(readAmount("1,234,567", manat)).isEqualTo(valid(123_456_700))
    }

    /** It could be a thousand or a typing mistake. A guess could be wrong a thousand times. */
    @Test
    fun `more digits than the currency has are not guessed or cut off`() {
        assertThat(readAmount("1,234", manat)).isEqualTo(TypedAmount.TooManyDigits(allowed = 2))
        assertThat(readAmount("12.505", manat)).isEqualTo(TypedAmount.TooManyDigits(allowed = 2))
        assertThat(readAmount("12.5", yen)).isEqualTo(TypedAmount.TooManyDigits(allowed = 0))
    }

    @Test
    fun `digits of other alphabets are read`() {
        assertThat(readAmount("١٢.٥", manat)).isEqualTo(valid(1250))
    }

    @Test
    fun `nothing typed is not a mistake`() {
        assertThat(readAmount("", manat)).isEqualTo(TypedAmount.Empty)
        assertThat(readAmount("  ", manat)).isEqualTo(TypedAmount.Empty)
    }

    @Test
    fun `everything else is not a number`() {
        listOf("abc", "-5", "12 AZN", ".", "1e5", "12,34,56", "1,23.45", "1.234,567.89", "1,234.567,89", ",234.50")
            .forEach { assertThat(readAmount(it, manat)).isEqualTo(TypedAmount.NotANumber) }
    }

    @Test
    fun `an impossible amount is refused before it can break the totals`() {
        assertThat(readAmount("9999999999999.99", manat)).isEqualTo(valid(999_999_999_999_999))
        assertThat(readAmount("10000000000000", manat)).isEqualTo(TypedAmount.TooLarge)
        assertThat(readAmount("9".repeat(500), manat)).isEqualTo(TypedAmount.TooLarge)
        assertThat(readAmount("0".repeat(500) + "5", manat)).isEqualTo(valid(500))
    }

    private fun valid(units: Long, currency: Currency = manat) = TypedAmount.Valid(Money(units, currency))
}
