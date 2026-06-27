package com.l1kiiiiii.signzy.data.di

import com.l1kiiiiii.signzy.data.local.BankInfoDao
import com.l1kiiiiii.signzy.data.local.CacheMetadataDao
import com.l1kiiiiii.signzy.data.local.CustomerDao
import com.l1kiiiiii.signzy.data.remote.DummyJsonApi
import com.l1kiiiiii.signzy.data.remote.RazorpayIfscApi
import com.l1kiiiiii.signzy.data.repository.CustomerRepositoryImpl
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCustomerRepository(
        customerDao: CustomerDao,
        bankInfoDao: BankInfoDao,
        cacheMetadataDao: CacheMetadataDao,
        dummyJsonApi: DummyJsonApi,
        razorpayIfscApi: RazorpayIfscApi
    ): CustomerRepository {
        return CustomerRepositoryImpl(
            customerDao = customerDao,
            bankInfoDao = bankInfoDao,
            cacheMetadataDao = cacheMetadataDao,
            dummyJsonApi = dummyJsonApi,
            razorpayIfscApi = razorpayIfscApi
        )
    }
}
