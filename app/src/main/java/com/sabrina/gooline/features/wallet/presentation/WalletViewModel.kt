package com.sabrina.gooline.features.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.domain.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.lang.Exception
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(): ViewModel() {

    private val _state = MutableStateFlow(WalletState())
    val state: StateFlow<WalletState> = _state.asStateFlow()

    private val _eventChannel = Channel<WalletEvent>()
    val events = _eventChannel.receiveAsFlow()

    private var currentPage = 1

    init {
        onIntent(WalletIntent.LoadWalletData)
    }

    fun onIntent(intent: WalletIntent) {
        when (intent){
            is WalletIntent.LoadWalletData -> loadWalletData()
            is WalletIntent.RefreshWalletData -> refreshWalletData()
            is WalletIntent.SelectedTab -> handleTabSelect(intent.tab)
            is WalletIntent.Withdraw -> executeWithdraw(intent.amount,intent.cardNumber)
            is WalletIntent.LoadMoreTransactions -> loadNextTransactionsPage()
        }
    }


    fun handleTabSelect(tab: WalletTab){
        _state.update { it.copy(selectionTab = tab) }
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                currentPage = 1
                val mockTransactions = getMockTransactionsPage(currentPage)

                _state.update {
                    it.copy(
                        isLoading = false,
                        balance = 12400000.0,
                        weeklyGrowthPercentage = 12,
                        transactions = mockTransactions,
                        isEndReached = false
                    )
                }
            } catch (e: Exception){
                _state.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Xatolik yuz berdi") }
            }
        }
    }

    private fun refreshWalletData(){
        currentPage = 1
        loadWalletData()
    }

    private fun executeWithdraw(amount: Double,cardNumber: String){
        viewModelScope.launch {
            _state.update { it.copy(isWithdrawLoading = true) }
            try {
                _state.update {
                    it.copy(
                        balance = it.balance - amount,
                        isWithdrawLoading = false
                    )
                }
                _eventChannel.send(WalletEvent.WithdrawSuccess)
            }catch (e:Exception){
                _state.update { it.copy(isWithdrawLoading = false) }
                _eventChannel.send(WalletEvent.ShowError(e.localizedMessage ?: "O'tkazma amalga oshmadi"))
            }
        }
    }

    private fun loadNextTransactionsPage(){
        if (_state.value.isLoadingMoreTransactions || _state.value.isEndReached) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMoreTransactions = true) }
            try {
                currentPage++
                val nextItems = getMockTransactionsPage(currentPage)

                _state.update {
                    it.copy(
                        transactions = it.transactions + nextItems,
                        isLoadingMoreTransactions = false,
                        isEndReached = nextItems.isEmpty()
                    )
                }
            } catch (e: Exception){
                _state.update { it.copy(isLoadingMoreTransactions = false) }
            }
        }
    }


    private fun getMockTransactionsPage(page: Int): List<TransactionInfo>{
        return when(page){
            1 -> listOf(
                TransactionInfo("1", "Toshkent \u2192 Buxoro", "Bugun, 14:20", 4200000.0, TransactionType.INCOME, "Muvaffaqiyatli"),
                TransactionInfo("2", "Xizmat haqi", "Kecha, 09:15", -210000.0, TransactionType.FEE, "Komissiya"),
                TransactionInfo("3", "Namangan \u2192 Toshkent", "22 Okt, 18:45", 2800000.0, TransactionType.INCOME, "Muvaffaqiyatli")
            )
            2 -> listOf(
                TransactionInfo("4", "Samarqand \u2192 Toshkent", "20 Okt, 11:30", 3100000.0, TransactionType.INCOME, "Muvaffaqiyatli"),
                TransactionInfo("5", "Xizmat haqi", "19 Okt, 16:00", -150000.0, TransactionType.FEE, "Komissiya")
            )
            else -> emptyList()
        }
    }
}






























