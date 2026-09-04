package com.sabrina.gooline.features.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.domain.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.TransactionType
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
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
class WalletViewModel @Inject constructor(
    private val repository: WalletRepository
): ViewModel() {

    private val _state = MutableStateFlow(WalletState())
    val state: StateFlow<WalletState> = _state.asStateFlow()

    private val _eventChannel = Channel<WalletEvent>()
    val events = _eventChannel.receiveAsFlow()

    private var currentPage = 1
    private val pageSize = 20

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
            currentPage = 1
            val walletResult = repository.fetchWallet()
            val transactionResult = repository.fetchTransactions(page = currentPage, pageSize = pageSize)

            if (walletResult.isSuccess && transactionResult.isSuccess){
                val wallet = walletResult.getOrThrow()
                val initialTransactions = transactionResult.getOrThrow().map { it.toDomain() }

                _state.update {
                    it.copy(
                        isLoading = false,
                        balance = wallet.balance,
                        weeklyGrowthPercentage = 12,
                        transactions = initialTransactions,
                        isEndReached = initialTransactions.size < pageSize,
                        error = null
                    )
                }
            } else {
                val errorMessage = walletResult.exceptionOrNull()?.localizedMessage
                    ?: transactionResult.exceptionOrNull()?.localizedMessage
                    ?: "Ma'lumotlarni yuklashda xatolik yuz berdi"
                _state.update { it.copy(isLoading = false, error =  errorMessage) }
            }
        }
    }

    private fun refreshWalletData(){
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

            val nextPage = currentPage + 1
            val result = repository.fetchTransactions(page = nextPage,pageSize = pageSize)
            result.onSuccess { dtoList->
                val nextItems = dtoList.map { it.toDomain() }
                currentPage = nextPage
                _state.update {
                    it.copy(
                        transactions = it.transactions + nextItems,
                        isLoadingMoreTransactions = false,
                        isEndReached = nextItems.size < pageSize
                    )
                }
            }.onFailure {
                _state.update { it.copy(isLoadingMoreTransactions = false) }
            }
        }
    }
}






























