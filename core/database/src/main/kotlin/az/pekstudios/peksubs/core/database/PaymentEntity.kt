package az.pekstudios.peksubs.core.database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import az.pekstudios.peksubs.core.model.RepeatUnit
import java.time.LocalDate

@Entity(tableName = "payment")
data class PaymentEntity(
    /** 0 for a new payment: the database then gives it the next free number. */
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    /** In the smallest units of [currency], so no cents get lost. */
    val units: Long,
    val currency: String,
    val firstDate: LocalDate,
    /** Not always the day of [firstDate]: a payment of the 31st can start on 28 February. */
    val dayOfMonth: Int,
    /** Null for a bill that comes once. */
    @Embedded(prefix = "repeat_") val repeat: RepeatColumns?,
)

data class RepeatColumns(val count: Int, val unit: RepeatUnit)
