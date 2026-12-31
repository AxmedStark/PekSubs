package az.pekstudios.peksubs.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Locale

class MoneyTest {

    private val manat = checkNotNull(Currency.of("AZN"))
    private val yen = checkNotNull(Currency.of("JPY"))
    private val dinar = checkNotNull(Currency.of("KWD"))

    @Test
    fun `ten times ten cents is exactly one`() {
        val sum = List(10) { Money(10, manat) }.reduce(Money::plus)

        assertThat(sum).isEqualTo(Money(100, manat))
    }

    @Test
    fun `different currencies are never added`() {
        assertThrows(IllegalArgumentException::class.java) { Money(100, manat) + Money(100, yen) }
    }

    @Test
    fun `a sum that is too big stops instead of becoming a wrong number`() {
        assertThrows(ArithmeticException::class.java) { Money(Long.MAX_VALUE, manat) + Money(1, manat) }
    }

    @Test
    fun `an amount is shown with the digits of its currency`() {
        assertThat(Money(1250, manat).format(Locale.US)).isEqualTo("12.50\u00A0AZN")
        assertThat(Money(1250, yen).format(Locale.US)).isEqualTo("1,250\u00A0JPY")
        assertThat(Money(1250, dinar).format(Locale.US)).isEqualTo("1.250\u00A0KWD")
    }

    @Test
    fun `an amount is written as people write it in their language`() {
        assertThat(Money(123_456_789, manat).format(Locale.GERMANY)).isEqualTo("1.234.567,89\u00A0AZN")
    }

    @Test
    fun `small and negative amounts keep their zeros`() {
        assertThat(Money(5, manat).format(Locale.US)).isEqualTo("0.05\u00A0AZN")
        assertThat(Money(-5, manat).format(Locale.US)).isEqualTo("-0.05\u00A0AZN")
    }

    @Test
    fun `the biggest number is shown exactly`() {
        assertThat(Money(Long.MAX_VALUE, manat).format(Locale.US)).isEqualTo("92,233,720,368,547,758.07\u00A0AZN")
    }
}
