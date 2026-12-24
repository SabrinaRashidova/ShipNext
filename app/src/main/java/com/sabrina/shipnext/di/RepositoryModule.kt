package com.sabrina.shipnext.di

import com.sabrina.shipnext.features.active_orders.data.repository.SupabaseCargoIssueRepositoryImpl
import com.sabrina.shipnext.features.active_orders.domain.repository.CargoIssueRepository
import com.sabrina.shipnext.feature.auth.data.AuthRepositoryImpl
import com.sabrina.shipnext.feature.auth.data.DemoOtpRepository
import com.sabrina.shipnext.feature.auth.domain.AuthRepository
import com.sabrina.shipnext.feature.auth.domain.OtpRepository
import com.sabrina.shipnext.feature.auth.forgotpassword.data.DemoPasswordRecoveryRepository
import com.sabrina.shipnext.feature.auth.forgotpassword.domain.PasswordRecoveryRepository
import com.sabrina.shipnext.features.orders.data.SupabaseOrdersRepositoryImpl
import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
import com.sabrina.shipnext.feature.profile.data.ProfileRepositoryImpl
import com.sabrina.shipnext.feature.profile.domain.repository.ProfileRepository
import com.sabrina.shipnext.features.wallet.data.repository.BankCardRepositoryImpl
import com.sabrina.shipnext.features.wallet.data.repository.SupabaseDemoTopUpCheckoutRepository
import com.sabrina.shipnext.features.wallet.data.repository.WalletRepositoryImpl
import com.sabrina.shipnext.features.wallet.domain.repository.BankCardRepository
import com.sabrina.shipnext.features.wallet.domain.repository.WalletRepository
import com.sabrina.shipnext.features.wallet.domain.repository.TopUpCheckoutRepository
import com.sabrina.shipnext.notifications.data.SupabasePushTokenRepository
import com.sabrina.shipnext.notifications.domain.PushTokenRepository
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

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOtpRepository(
        demoOtpRepository: DemoOtpRepository
    ) : OtpRepository

    @Binds
    @Singleton
    abstract fun bindPasswordRecoveryRepository(
        demoPasswordRecoveryRepository: DemoPasswordRecoveryRepository
    ): PasswordRecoveryRepository

    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        walletRepositoryImpl: WalletRepositoryImpl
    ): WalletRepository

    @Binds
    @Singleton
    abstract fun bindBankCardRepository(
        bankCardRepositoryImpl: BankCardRepositoryImpl
    ): BankCardRepository

    @Binds
    @Singleton
    abstract fun bindTopUpCheckoutRepository(
        supabaseDemoTopUpCheckoutRepository: SupabaseDemoTopUpCheckoutRepository
    ): TopUpCheckoutRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        profileRepositoryImpl: ProfileRepositoryImpl
    ) : ProfileRepository

    @Binds
    @Singleton
    abstract fun bindCargoIssueRepository(
        repository: SupabaseCargoIssueRepositoryImpl
    ): CargoIssueRepository

    @Binds
    @Singleton
    abstract fun bindPushTokenRepository(
        pushTokenRepository: SupabasePushTokenRepository
    ) : PushTokenRepository
}



