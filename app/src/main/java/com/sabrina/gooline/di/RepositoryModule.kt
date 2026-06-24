package com.sabrina.gooline.di

import com.sabrina.gooline.features.orders.data.SupabaseOrdersRepositoryImpl
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOrdersRepository(
        ordersRepositoryImpl: SupabaseOrdersRepositoryImpl
    ): OrdersRepository
}