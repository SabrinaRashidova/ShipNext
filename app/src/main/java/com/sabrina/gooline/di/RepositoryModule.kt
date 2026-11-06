package com.sabrina.gooline.di

import com.sabrina.gooline.features.active_orders.data.domain.SupabaseCargoIssueRepositoryImpl
import com.sabrina.gooline.features.active_orders.domain.repository.CargoIssueRepository
import com.sabrina.gooline.features.auth.data.AuthRepositoryImpl
import com.sabrina.gooline.features.auth.data.DemoOtpRepository
import com.sabrina.gooline.features.auth.domain.AuthRepository
import com.sabrina.gooline.features.auth.domain.OtpRepository
import com.sabrina.gooline.features.auth.forgotpassword.data.DemoPasswordRecoveryRepository
import com.sabrina.gooline.features.auth.forgotpassword.domain.PasswordRecoveryRepository
import com.sabrina.gooline.features.orders.data.SupabaseOrdersRepositoryImpl
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import com.sabrina.gooline.features.profile.data.ProfileRepositoryImpl
import com.sabrina.gooline.features.profile.domain.repository.ProfileRepository
import com.sabrina.gooline.features.wallet.data.repository.FakePaymentGatewayImpl
import com.sabrina.gooline.features.wallet.data.repository.BankCardRepositoryImpl
import com.sabrina.gooline.features.wallet.data.repository.SupabaseDemoTopUpCheckoutRepository
import com.sabrina.gooline.features.wallet.data.repository.WalletRepositoryImpl
import com.sabrina.gooline.features.wallet.domain.repository.BankCardRepository
import com.sabrina.gooline.features.wallet.domain.repository.PaymentGatewayRepository
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import com.sabrina.gooline.features.wallet.domain.repository.TopUpCheckoutRepository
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

    //  keep saved-card persistence independent from wallet balance and ledger operations.
    @Binds
    @Singleton
    abstract fun bindBankCardRepository(
        bankCardRepositoryImpl: BankCardRepositoryImpl
    ): BankCardRepository

    //  keep checkout integration explicit and unavailable until a real provider is configured.
    @Binds
    @Singleton
    abstract fun bindTopUpCheckoutRepository(
        supabaseDemoTopUpCheckoutRepository: SupabaseDemoTopUpCheckoutRepository
    ): TopUpCheckoutRepository

    @Binds
    @Singleton
    abstract fun bindPaymentGatewayRepository(
        fakePaymentGatewayImpl: FakePaymentGatewayImpl
    ): PaymentGatewayRepository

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
}



