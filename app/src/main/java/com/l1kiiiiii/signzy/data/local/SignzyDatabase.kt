package com.l1kiiiiii.signzy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomerEntity::class,
        BankInfoEntity::class,
        CacheMetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SignzyDatabase : RoomDatabase() {
    abstract val customerDao: CustomerDao
    abstract val bankInfoDao: BankInfoDao
    abstract val cacheMetadataDao: CacheMetadataDao
}
