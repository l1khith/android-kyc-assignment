package com.l1kiiiiii.signzy.domain.repository

import com.l1kiiiiii.signzy.domain.model.AccountType
import com.l1kiiiiii.signzy.domain.model.BankInfo
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.KycStatus
import com.l1kiiiiii.signzy.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface CustomerRepository {
    fun getCustomers(): Flow<Resource<List<Customer>>>
    fun getCustomerById(id: Int): Flow<Resource<Customer>>
    fun searchCustomers(query: String, filter: AccountType?): Flow<Resource<List<Customer>>>
    fun updateKycStatus(customerId: Int, status: KycStatus, selfiePath: String?): Flow<Resource<Unit>>
    fun resolveBankInfo(ifscCode: String): Flow<Resource<BankInfo>>
}
