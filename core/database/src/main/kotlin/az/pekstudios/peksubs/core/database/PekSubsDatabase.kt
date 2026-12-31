package az.pekstudios.peksubs.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [PaymentEntity::class], version = 1, exportSchema = true)
@TypeConverters(DateConverter::class)
abstract class PekSubsDatabase : RoomDatabase() {
    abstract fun paymentDao(): PaymentDao
}
