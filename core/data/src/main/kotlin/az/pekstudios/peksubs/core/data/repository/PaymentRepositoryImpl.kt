package az.pekstudios.peksubs.core.data.repository

import az.pekstudios.peksubs.core.database.PaymentDao
import az.pekstudios.peksubs.core.database.PaymentEntity
import az.pekstudios.peksubs.core.database.RepeatColumns
import az.pekstudios.peksubs.core.domain.repository.PaymentRepository
import az.pekstudios.peksubs.core.model.Currency
import az.pekstudios.peksubs.core.model.Money
import az.pekstudios.peksubs.core.model.Payment
import az.pekstudios.peksubs.core.model.Repeat
import az.pekstudios.peksubs.core.model.Schedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class PaymentRepositoryImpl @Inject constructor(private val dao: PaymentDao) : PaymentRepository {

    override val payments: Flow<List<Payment>> = dao.all().map { all -> all.map { it.toPayment() } }

    override suspend fun save(payment: Payment) = dao.save(payment.toEntity())

    override suspend fun delete(id: Long) = dao.delete(id)
}

private fun PaymentEntity.toPayment() = Payment(
    id = id,
    name = name,
    price = Money(units, checkNotNull(Currency.of(currency)) { "Saved with an unknown currency: $currency" }),
    schedule = Schedule(
        firstDate = firstDate,
        repeat = repeat?.let { Repeat.Every(it.count, it.unit) } ?: Repeat.Once,
        dayOfMonth = dayOfMonth,
    ),
)

private fun Payment.toEntity() = PaymentEntity(
    id = id,
    name = name,
    units = price.units,
    currency = price.currency.code,
    firstDate = schedule.firstDate,
    dayOfMonth = schedule.dayOfMonth,
    repeat = when (val repeat = schedule.repeat) {
        Repeat.Once -> null
        is Repeat.Every -> RepeatColumns(repeat.count, repeat.unit)
    },
)
