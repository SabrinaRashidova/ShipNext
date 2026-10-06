package com.sabrina.gooline.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sabrina.gooline.features.wallet.data.local.dao.BankCardDao
import com.sabrina.gooline.features.wallet.data.local.entity.BankCardEntity


@Database(
    entities = [
        BankCardEntity::class
    ],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase(){
    abstract fun bankCardDao(): BankCardDao
}