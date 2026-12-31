package az.pekstudios.peksubs.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import az.pekstudios.peksubs.core.model.RepeatUnit
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PaymentDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        PekSubsDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val dao = database.paymentDao()

    private val music = PaymentEntity(
        id = 0,
        name = "Music",
        units = 1250,
        currency = "AZN",
        firstDate = LocalDate.of(2027, 2, 28),
        dayOfMonth = 31,
        repeat = RepeatColumns(1, RepeatUnit.MONTH),
    )
    private val bill = music.copy(name = "Bill", repeat = null)

    @After
    fun tearDown() = database.close()

    @Test
    fun `every new payment gets its own number and keeps all it has`() = runTest {
        dao.save(music)
        dao.save(bill)

        assertThat(dao.all().first()).containsExactly(music.copy(id = 1), bill.copy(id = 2)).inOrder()
    }

    @Test
    fun `a changed payment replaces the old one`() = runTest {
        dao.save(music)
        dao.save(music.copy(id = 1, units = 1500))

        assertThat(dao.all().first()).containsExactly(music.copy(id = 1, units = 1500))
    }

    @Test
    fun `only the chosen payment is deleted, and its number is not used again`() = runTest {
        dao.save(music)
        dao.save(bill)
        dao.delete(2)
        dao.save(bill)

        assertThat(dao.all().first().map { it.id }).containsExactly(1L, 3L).inOrder()
    }
}
