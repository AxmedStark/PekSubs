package az.pekstudios.peksubs.core.model

/** What a person typed in the amount field. */
sealed interface TypedAmount {

    data object Empty : TypedAmount

    data class Valid(val money: Money) : TypedAmount

    /** More digits after the point than the currency has. Nothing is cut off or guessed. */
    data class TooManyDigits(val allowed: Int) : TypedAmount

    data object TooLarge : TypedAmount

    data object NotANumber : TypedAmount
}

/**
 * Reads an amount typed or pasted by a person. A dot and a comma both work as the point.
 *
 * One dot or comma alone is always the point: "1,234" is not read as a thousand.
 */
fun readAmount(text: String, currency: Currency): TypedAmount {
    val typed = text.trim().map(::plain).joinToString("")
    if (typed.isEmpty()) return TypedAmount.Empty

    val point = pointIn(typed)
    val whole = if (point == null) typed else typed.substringBeforeLast(point)
    val cents = if (point == null) "" else typed.substringAfterLast(point)

    return when {
        whole.isEmpty() && cents.isEmpty() -> TypedAmount.NotANumber

        !WHOLE.matches(whole) || !cents.all { it in '0'..'9' } -> TypedAmount.NotANumber

        cents.length > currency.digits -> TypedAmount.TooManyDigits(currency.digits)

        else -> {
            val units = whole.filter { it in '0'..'9' } + cents.padEnd(currency.digits, '0')
            valid(units.trimStart('0'), currency)
        }
    }
}

private fun valid(units: String, currency: Currency) = if (units.length > MOST_DIGITS) {
    TypedAmount.TooLarge
} else {
    TypedAmount.Valid(Money(units.ifEmpty { "0" }.toLong(), currency))
}

/** The dot or comma that starts the cents: the last one, unless the same sign is there again and splits thousands. */
private fun pointIn(typed: String): Char? {
    val last = typed.lastOrNull { it == '.' || it == ',' } ?: return null
    val onlyThousands = typed.count { it == last } > 1 && typed.none { it != last && (it == '.' || it == ',') }
    return last.takeUnless { onlyThousands }
}

/** Changes digits of other alphabets to 0-9, and rare spaces and signs to the usual ones. */
private fun plain(char: Char): Char = when {
    char.isDigit() -> '0' + char.digitToInt()
    char.isWhitespace() -> ' '
    char == '\u2019' || char == '\u066C' -> '\''
    char == '\u066B' -> '.'
    else -> char
}

/** Nothing, digits only, or thousands split by one and the same sign. */
private val WHOLE = Regex("[0-9]*|[0-9]{1,3}([., '])[0-9]{3}(\\1[0-9]{3})*")

/** 15 digits: far more than any payment, and a thousand such payments still fit in a Long. */
private const val MOST_DIGITS = 15
