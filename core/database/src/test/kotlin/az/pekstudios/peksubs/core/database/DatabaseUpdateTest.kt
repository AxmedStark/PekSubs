package az.pekstudios.peksubs.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import az.pekstudios.peksubs.core.database.di.DatabaseModule
import az.pekstudios.peksubs.core.model.RepeatUnit
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** What the user has written down must not get lost when the app is updated. Every version gets its test here. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseUpdateTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `version 1 keeps its payments`() = runTest {
        createOldDatabase(
            context,
            version = 1,
            "INSERT INTO payment (id, name, units, currency, firstDate, dayOfMonth, repeat_count, repeat_unit) " +
                "VALUES (7, 'Music', 1250, 'AZN', '2027-02-28', 31, 1, 'MONTH')",
            "INSERT INTO payment (id, name, units, currency, firstDate, dayOfMonth) " +
                "VALUES (8, 'Bill', 300, 'JPY', '2027-03-01', 1)",
        )

        val database = DatabaseModule.provideDatabase(context)

        assertThat(database.paymentDao().all().first()).containsExactly(
            PaymentEntity(
                id = 7,
                name = "Music",
                units = 1250,
                currency = "AZN",
                firstDate = LocalDate.of(2027, 2, 28),
                dayOfMonth = 31,
                repeat = RepeatColumns(1, RepeatUnit.MONTH),
            ),
            PaymentEntity(
                id = 8,
                name = "Bill",
                units = 300,
                currency = "JPY",
                firstDate = LocalDate.of(2027, 3, 1),
                dayOfMonth = 1,
                repeat = null,
            ),
        ).inOrder()
        database.close()
    }
}
