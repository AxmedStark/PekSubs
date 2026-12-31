package az.pekstudios.peksubs.core.model

/**
 * A currency and how many digits come after the point.
 *
 * The digits are written here and not asked from the phone: phones of different ages give different answers,
 * and then the same saved number would mean different money.
 *
 * Source: ISO 4217, list one, published 2026-09-17. Fund codes and metals are left out.
 */
class Currency private constructor(val code: String, val digits: Int) {

    override fun toString(): String = code

    companion object {

        private const val NO_DIGITS =
            "BIF CLP DJF GNF ISK JPY KMF KRW PYG RWF UGX VND VUV XAF XOF XPF"

        private const val THREE_DIGITS =
            "BHD IQD JOD KWD LYD OMR TND"

        private const val TWO_DIGITS =
            "AED AFN ALL AMD AOA ARS AUD AWG AZN BAM BBD BDT BMD BND BOB BRL BSD BTN BWP BYN BZD " +
                "CAD CDF CHF CNY COP CRC CUP CVE CZK DKK DOP DZD EGP ERN ETB EUR FJD FKP GBP GEL GHS " +
                "GIP GMD GTQ GYD HKD HNL HTG HUF IDR ILS INR IRR JMD KES KGS KHR KPW KYD KZT LAK LBP " +
                "LKR LRD LSL MAD MDL MGA MKD MMK MNT MOP MRU MUR MVR MWK MXN MYR MZN NAD NGN NIO NOK " +
                "NPR NZD PAB PEN PGK PHP PKR PLN QAR RON RSD RUB SAR SBD SCR SDG SEK SGD SHP SLE SOS " +
                "SRD SSP STN SVC SYP SZL THB TJS TMT TOP TRY TTD TWD TZS UAH USD UYU UZS VED VES WST " +
                "XCD XCG YER ZAR ZMW ZWG"

        /** Every currency the app knows, sorted by code. */
        val all: List<Currency> = (read(NO_DIGITS, 0) + read(TWO_DIGITS, 2) + read(THREE_DIGITS, 3)).sortedBy {
            it.code
        }

        private val byCode = all.associateBy { it.code }

        /** The currency with this code, or null when the app does not know it. */
        fun of(code: String): Currency? = byCode[code]

        private fun read(codes: String, digits: Int) = codes.split(' ').map { Currency(it, digits) }
    }
}
