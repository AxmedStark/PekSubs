package az.pekstudios.peksubs.core.model

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** An amount in the smallest units of its currency: 1250 is 12.50 manat, but 1250 yen. */
data class Money(val units: Long, val currency: Currency) {

    /** Adds two amounts of one currency. Different currencies need a rate first, so they are refused here. */
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "$currency and ${other.currency} can't be added" }
        return copy(units = Math.addExact(units, other.units))
    }

    /**
     * The amount as people write it in [locale], with the code of the currency.
     * A code and not a sign, because one sign can mean many currencies: $ is used by more than twenty.
     */
    fun format(locale: Locale): String {
        val number = NumberFormat.getNumberInstance(locale)
        number.minimumFractionDigits = currency.digits
        number.maximumFractionDigits = currency.digits
        return number.format(BigDecimal.valueOf(units, currency.digits)) + NO_BREAK_SPACE + currency.code
    }

    private companion object {
        const val NO_BREAK_SPACE = '\u00A0'
    }
}
