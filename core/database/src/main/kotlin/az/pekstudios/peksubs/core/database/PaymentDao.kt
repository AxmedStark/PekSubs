package az.pekstudios.peksubs.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payment ORDER BY id")
    fun all(): Flow<List<PaymentEntity>>

    @Upsert
    suspend fun save(payment: PaymentEntity)

    @Query("DELETE FROM payment WHERE id = :id")
    suspend fun delete(id: Long)
}
