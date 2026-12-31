package az.pekstudios.peksubs.core.data.di

import az.pekstudios.peksubs.core.data.repository.PaymentRepositoryImpl
import az.pekstudios.peksubs.core.domain.repository.PaymentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

    @Binds
    @Singleton
    fun bindPaymentRepository(impl: PaymentRepositoryImpl): PaymentRepository
}
