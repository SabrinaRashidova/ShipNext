package com.sabrina.gooline.features.wallet.presentation.tab.cards.addcard

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.core.common.util.CardValidationUtils
import com.sabrina.gooline.features.wallet.domain.repository.PaymentGatewayRepository
import com.sabrina.gooline.features.wallet.domain.repository.BankCardRepository
import com.sabrina.gooline.features.wallet.domain.result.OtpResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCardViewModel @Inject constructor(
    private val paymentGatewayRepository: PaymentGatewayRepository,
    // card binding/saving now depends on the card-specific repository boundary.
    private val bankCardRepository: BankCardRepository
) : ViewModel(){

    private val _state = MutableStateFlow<AddCardUiState>(AddCardUiState.Idle)
    val state: StateFlow<AddCardUiState> = _state.asStateFlow()

    @RequiresApi(Build.VERSION_CODES.O)
    fun submitCard(cardNumber: String, expiryDate: String, cardHolderName: String) {
        val cleanPan = cardNumber.replace(" ","")

        // Format raw digits "1029" into "10/29"
        val cleanExpiry = expiryDate.filter { it.isDigit() }
        val formattedExpiry = if (cleanExpiry.length == 4) {
            "${cleanExpiry.substring(0, 2)}/${cleanExpiry.substring(2, 4)}"
        } else {
            expiryDate
        }

        if (!CardValidationUtils.isValidLuhn(cleanPan)){
            _state.value = AddCardUiState.Error("Karta raqami noto'g'ri")
            return
        }

        if (!CardValidationUtils.isValidExpiry(expiryDate)) {
            _state.value = AddCardUiState.Error("Amal qilish muddati noto'g'ri")
            return
        }

        viewModelScope.launch {
            _state.value = AddCardUiState.SubmittingCard
            paymentGatewayRepository.requestCardBindingOtp(cleanPan,formattedExpiry)
                .onSuccess { txId ->
                    _state.value = AddCardUiState.AwaitingOtp(transactionId = txId)
                }
                .onFailure { error->
                    _state.value = AddCardUiState.Error(error.localizedMessage ?: "SMS yuborishda xatolik")
                }
        }
    }

    fun verifyOtpAndSave(
        transactionId: String,
        otpCode: String,
        cardNumber: String,
        expiryDate: String,
        cardholderName: String
    ){
        // Format expiry date with slash before saving to Room/Repository
        val cleanExpiry = expiryDate.filter { it.isDigit() }
        val formattedExpiry = if (cleanExpiry.length == 4) {
            "${cleanExpiry.substring(0, 2)}/${cleanExpiry.substring(2, 4)}"
        } else {
            expiryDate
        }

        viewModelScope.launch {
            _state.value = AddCardUiState.VerifyingOtp
            when(val result = paymentGatewayRepository.verifyCardBindingOtp(transactionId,otpCode)) {
                is OtpResult.Error -> _state.value = AddCardUiState.Error(result.message)
                is OtpResult.InvalidOtp -> _state.value = AddCardUiState.Error("SMS kod noto'g'ri (Demo: 123456)")
                is OtpResult.Success -> {
                    bankCardRepository.addCard(cardNumber,formattedExpiry,cardholderName)
                        .onSuccess { _state.value = AddCardUiState.Success }
                        .onFailure { error-> _state.value = AddCardUiState.Error(error.localizedMessage ?: "Kartani saqlashda xatolik") }
                }
            }
        }
    }

    fun resetState() {
        _state.value = AddCardUiState.Idle
    }
}

























