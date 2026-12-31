package az.pekstudios.peksubs.core.database

import androidx.room.TypeConverter
import java.time.LocalDate

/** Saves a date as 2027-01-31: without a clock time or a time zone, so it stays the same day when the user travels. */
internal class DateConverter {

    @TypeConverter
    fun toText(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toDate(text: String): LocalDate = LocalDate.parse(text)
}
