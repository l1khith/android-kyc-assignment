package com.l1kiiiiii.signzy.domain.usecase

import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCustomerByIdUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    operator fun invoke(id: Int): Flow<Resource<Customer>> {
        return repository.getCustomerById(id)
    }
}
