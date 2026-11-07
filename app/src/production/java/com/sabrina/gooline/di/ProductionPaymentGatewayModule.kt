package com.sabrina.gooline.di

import com.sabrina.gooline.features.wallet.data.repository.UnconfiguredPaymentGatewayImpl
import com.sabrina.gooline.features.wallet.domain.repository.PaymentGatewayRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProductionPaymentGatewayModule {

    @Binds
    @Singleton
    abstract fun bindPaymentGatewayRepository(
        implementation: UnconfiguredPaymentGatewayImpl
    ): PaymentGatewayRepository
}