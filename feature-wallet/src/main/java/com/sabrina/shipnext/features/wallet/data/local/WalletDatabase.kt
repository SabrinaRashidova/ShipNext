package com.sabrina.shipnext.features.wallet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sabrina.shipnext.features.wallet.data.local.dao.BankCardDao
import com.sabrina.shipnext.features.wallet.data.local.entity.BankCardEntity

@Database(entities = [BankCardEntity::class], version = 2, exportSchema = false)
abstract class WalletDatabase : RoomDatabase() {
    abstract fun bankCardDao(): BankCardDao

    companion object {
        //  keep the wallet's Room schema beside its feature and add account-scoped rows safely.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bank_cards ADD COLUMN userId TEXT NOT NULL DEFAULT ''")
                db.execSQL("DELETE FROM bank_cards WHERE userId = ''")
            }
        }
    }
}
