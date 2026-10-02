package com.sabrina.gooline.features.wallet.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.domain.TransactionInfo
import com.sabrina.gooline.features.wallet.domain.TransactionType
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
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
    private val repository: WalletRepository,
    private val supabaseClient: SupabaseClient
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

            if (walletResult.isSuccess && transactionResult.isSuccess) {
                val wallet = walletResult.getOrThrow()
                val initialTransactions = transactionResult.getOrThrow().map { it.toDomain() }

                val incomeSum = initialTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val calculatedGrowth = if (wallet.balance > 0) ((incomeSum / wallet.balance) * 100).toInt().coerceIn(1,99) else 12

                _state.update {
                    it.copy(
                        isLoading = false,
                        balance = wallet.balance,
                        currency = wallet.currency,
                        weeklyGrowthPercentage = 12,
                        transactions = initialTransactions,
                        isEndReached = initialTransactions.size < pageSize,
                        error = null
                    )
                }
            } else {
                val walletErr = walletResult.exceptionOrNull()?.message
                val txErr = transactionResult.exceptionOrNull()?.message

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = walletErr ?: txErr ?: "Ma'lumotlarni yuklashda xatolik yuz berdi"
                    )
                }
            }
        }
    }

    private fun refreshWalletData(){
        loadWalletData()
    }

    private fun executeWithdraw(amount: Double,cardNumber: String){
        viewModelScope.launch {
            _state.update { it.copy(isWithdrawLoading = true) }

            repository.withdrawFunds(amount,cardNumber)
                .onSuccess {
                    _state.update { it.copy(isWithdrawLoading = false) }
                    _eventChannel.send(WalletEvent.WithdrawSuccess)
                    loadWalletData()
                }
                .onFailure { error->
                    _state.update { it.copy(isWithdrawLoading = false) }
                    _eventChannel.send(WalletEvent.ShowError(error.localizedMessage ?: "O'tkazma amalga oshmadi"))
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






























