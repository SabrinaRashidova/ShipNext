package com.sabrina.shipnext.di

import android.content.Context
import androidx.room.Room
import com.sabrina.shipnext.features.wallet.data.local.WalletDatabase
import com.sabrina.shipnext.features.wallet.data.local.dao.BankCardDao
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
    fun provideWalletDatabase(
        @ApplicationContext context: Context
    ): WalletDatabase {
        return Room.databaseBuilder(
            context,
            WalletDatabase::class.java,
            "shipnext_database.db"
        )
        // preserve existing installations while adding account-scoped card rows.
            .addMigrations(WalletDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideBankCardDao(database: WalletDatabase): BankCardDao {
        return database.bankCardDao()
    }
}
