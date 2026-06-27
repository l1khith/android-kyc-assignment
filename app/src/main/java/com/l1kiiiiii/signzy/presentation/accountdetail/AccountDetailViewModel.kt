package com.l1kiiiiii.signzy.presentation.accountdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l1kiiiiii.signzy.domain.model.BankInfo
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.usecase.GetCustomerByIdUseCase
import com.l1kiiiiii.signzy.domain.usecase.ResolveBankInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    private val getCustomerByIdUseCase: GetCustomerByIdUseCase,
    private val resolveBankInfoUseCase: ResolveBankInfoUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val customerId: Int = checkNotNull(savedStateHandle["customerId"]) {
        "customerId is required for AccountDetailScreen"
    }

    val customerState: StateFlow<Resource<Customer>> = getCustomerByIdUseCase(customerId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val bankInfoState: StateFlow<Resource<BankInfo>> = customerState
        .flatMapLatest { resource ->
            if (resource is Resource.Success) {
                resolveBankInfoUseCase(resource.data.ifscCode)
            } else {
                flowOf(Resource.Loading)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )
}
