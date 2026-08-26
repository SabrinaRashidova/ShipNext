package com.sabrina.gooline.features.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.domain.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(

): ViewModel() {

    private val _state = MutableStateFlow(WalletState())
    val state: StateFlow<WalletState> = _state.asStateFlow()

    init {
        loadWalletData()
    }

    fun handleTabSelect(tab: WalletTab){
        _state.update { it.copy(selectionTab = tab) }
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val mockTransactions = listOf(
                TransactionInfo(
                    id = "1",
                    title = "Toshkent \u2192 Buxoro",
                    timestamp = "Bugun, 14:20",
                    amount = 4200000.0,
                    type = TransactionType.INCOME,
                    statusText = "Muvaffaqiyatli"
                ),
                TransactionInfo(
                    id = "2",
                    title = "Xizmat haqi",
                    timestamp = "Kecha, 09:15",
                    amount = -210000.0,
                    type = TransactionType.FEE,
                    statusText = "Komissiya"
                ),
                TransactionInfo(
                    id = "3",
                    title = "Namangan \u2192 Toshkent",
                    timestamp = "22 Okt, 18:45",
                    amount = 2800000.0,
                    type = TransactionType.INCOME,
                    statusText = "Muvaffaqiyatli"
                )
            )

            _state.update {
                it.copy(
                    isLoading = false,
                    balance = 12400000.0,
                    weeklyGrowthPercentage = 12,
                    transactions = mockTransactions
                )
            }
        }
    }
}






























