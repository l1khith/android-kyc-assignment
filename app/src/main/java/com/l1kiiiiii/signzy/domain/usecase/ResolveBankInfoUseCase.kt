package com.l1kiiiiii.signzy.domain.usecase

import com.l1kiiiiii.signzy.domain.model.BankInfo
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ResolveBankInfoUseCase @Inject constructor(
    private val repository: CustomerRepository
) {
    operator fun invoke(ifscCode: String): Flow<Resource<BankInfo>> {
        return repository.resolveBankInfo(ifscCode)
    }
}
