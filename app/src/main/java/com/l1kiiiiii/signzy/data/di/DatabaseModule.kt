package com.l1kiiiiii.signzy.data.di

import android.content.Context
import androidx.room.Room
import com.l1kiiiiii.signzy.data.local.BankInfoDao
import com.l1kiiiiii.signzy.data.local.CacheMetadataDao
import com.l1kiiiiii.signzy.data.local.CustomerDao
import com.l1kiiiiii.signzy.data.local.SignzyDatabase
import com.l1kiiiiii.signzy.data.local.ThemePreferences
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
    fun provideDatabase(@ApplicationContext context: Context): SignzyDatabase {
        return Room.databaseBuilder(
            context,
            SignzyDatabase::class.java,
            "signzy_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideCustomerDao(database: SignzyDatabase): CustomerDao {
        return database.customerDao
    }

    @Provides
    fun provideBankInfoDao(database: SignzyDatabase): BankInfoDao {
        return database.bankInfoDao
    }

    @Provides
    fun provideCacheMetadataDao(database: SignzyDatabase): CacheMetadataDao {
        return database.cacheMetadataDao
    }

    @Provides
    @Singleton
    fun provideThemePreferences(@ApplicationContext context: Context): ThemePreferences {
        return ThemePreferences(context)
    }
}
