package az.pekstudios.peksubs.core.domain.repository

import az.pekstudios.peksubs.core.model.Payment
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {

    /** All payments, and all of them again after every change. */
    val payments: Flow<List<Payment>>

    /** Adds a new payment, or replaces the saved one with the same id. */
    suspend fun save(payment: Payment)

    suspend fun delete(id: Long)
}
