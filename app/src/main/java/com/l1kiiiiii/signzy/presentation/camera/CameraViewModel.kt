package com.l1kiiiiii.signzy.presentation.camera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.l1kiiiiii.signzy.domain.model.KycStatus
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.usecase.UpdateKycStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val updateKycStatusUseCase: UpdateKycStatusUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val customerId: Int = checkNotNull(savedStateHandle["customerId"]) {
        "customerId is required for CameraScreen"
    }

    private val _kycUpdateState = MutableStateFlow<Resource<Unit>?>(null)
    val kycUpdateState = _kycUpdateState.asStateFlow()

    fun confirmSelfie(selfiePath: String) {
        viewModelScope.launch {
            updateKycStatusUseCase(customerId, KycStatus.VERIFIED, selfiePath).collect { resource ->
                _kycUpdateState.value = resource
            }
        }
    }
}
