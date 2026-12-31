package az.pekstudios.peksubs.core.data.repository

import az.pekstudios.peksubs.core.database.PaymentDao
import az.pekstudios.peksubs.core.database.PaymentEntity
import az.pekstudios.peksubs.core.model.Currency
import az.pekstudios.peksubs.core.model.Money
import az.pekstudios.peksubs.core.model.Payment
import az.pekstudios.peksubs.core.model.Repeat
import az.pekstudios.peksubs.core.model.RepeatUnit
import az.pekstudios.peksubs.core.model.Schedule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.LocalDate

class PaymentRepositoryImplTest {

    private val repository = PaymentRepositoryImpl(FakePaymentDao())

    private val music = Payment(
        id = 1,
        name = "Music",
        price = Money(1250, checkNotNull(Currency.of("AZN"))),
        schedule = Schedule(LocalDate.of(2027, 2, 28), Repeat.Every(3, RepeatUnit.MONTH), dayOfMonth = 31),
    )
    private val bill = Payment(
        id = 2,
        name = "Bill",
        price = Money(300, checkNotNull(Currency.of("JPY"))),
        schedule = Schedule(LocalDate.of(2027, 3, 1), Repeat.Once),
    )

    @Test
    fun `payments come back exactly as they were saved`() = runTest {
        repository.save(music)
        repository.save(bill)

        assertThat(repository.payments.first()).containsExactly(music, bill).inOrder()
    }

    @Test
    fun `a deleted payment is gone`() = runTest {
        repository.save(music)
        repository.save(bill)
        repository.delete(music.id)

        assertThat(repository.payments.first()).containsExactly(bill)
    }

    private class FakePaymentDao : PaymentDao {
        private val rows = MutableStateFlow(emptyList<PaymentEntity>())

        override fun all() = rows

        override suspend fun save(payment: PaymentEntity) =
            rows.update { all -> all.filterNot { it.id == payment.id } + payment }

        override suspend fun delete(id: Long) = rows.update { all -> all.filterNot { it.id == id } }
    }
}
