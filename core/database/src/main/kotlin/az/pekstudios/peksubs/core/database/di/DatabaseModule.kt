package az.pekstudios.peksubs.core.database.di

import android.content.Context
import androidx.room.Room
import az.pekstudios.peksubs.core.database.PaymentDao
import az.pekstudios.peksubs.core.database.PekSubsDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PekSubsDatabase =
        Room.databaseBuilder(context, PekSubsDatabase::class.java, "peksubs_db").build()

    @Provides
    fun providePaymentDao(database: PekSubsDatabase): PaymentDao = database.paymentDao()
}
