package com.l1kiiiiii.signzy.presentation.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l1kiiiiii.signzy.domain.model.AccountType
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.usecase.GetCustomersUseCase
import com.l1kiiiiii.signzy.domain.usecase.SearchCustomersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val getCustomersUseCase: GetCustomersUseCase,
    private val searchCustomersUseCase: SearchCustomersUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow<AccountType?>(null)
    val selectedFilter = _selectedFilter.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: VERIFIED, 1: PENDING
    val selectedTab = _selectedTab.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline = _isOffline.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)

    @OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customersState: StateFlow<Resource<List<Customer>>> = combine(
        _searchQuery.debounce(300),
        _selectedFilter,
        _refreshTrigger
    ) { query, filter, _ ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        searchCustomersUseCase(query, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Resource.Loading
    )

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: AccountType?) {
        _selectedFilter.value = filter
    }

    fun onTabChange(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun refresh() {
        viewModelScope.launch {
            getCustomersUseCase().collect { resource ->
                if (resource is Resource.Error) {
                    _isOffline.value = true
                } else if (resource is Resource.Success) {
                    _isOffline.value = false
                }
            }
            _refreshTrigger.value += 1
        }
    }
}
