package com.l1kiiiiii.signzy.domain.usecase

import com.l1kiiiiii.signzy.domain.model.AccountType
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchCustomersUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    operator fun invoke(query: String, filter: AccountType?): Flow<Resource<List<Customer>>> {
        return repository.searchCustomers(query, filter)
    }
}
