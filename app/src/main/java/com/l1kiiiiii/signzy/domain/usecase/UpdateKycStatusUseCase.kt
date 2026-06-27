package com.l1kiiiiii.signzy.domain.usecase

import com.l1kiiiiii.signzy.domain.model.KycStatus
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpdateKycStatusUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    operator fun invoke(customerId: Int, status: KycStatus, selfiePath: String?): Flow<Resource<Unit>> {
        return repository.updateKycStatus(customerId, status, selfiePath)
    }
}
