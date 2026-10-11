package com.sabrina.gooline.features.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.wallet.data.mapper.toDomain
import com.sabrina.gooline.features.wallet.domain.TransactionType
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(WalletState())
    val state: StateFlow<WalletState> = _state.asStateFlow()

    private val _eventChannel = Channel<WalletEvent>()
    val events = _eventChannel.receiveAsFlow()

    private var currentPage = 1
    private val pageSize = 20

    init {
        // Step 1: Start listening to Room local cache stream (Single Source of Truth)
        observeBankCards()

        // Step 2: Fetch remote wallet data and sync cards
        onIntent(WalletIntent.LoadWalletData)
    }

    /**
     * Continuously collects card list updates from Room DB.
     * Whenever AddCardViewModel saves a newly verified card to Room,
     * this stream automatically triggers and recomposes the UI in real time.
     */
    private fun observeBankCards() {
        repository.getCardsStream()
            .onEach { cardList ->
                _state.update { currentState ->
                    // If there are no cards left in the wallet, reset balance to 0.0
                    // Otherwise, keep/use the main fetched wallet balance
                    val updatedBalance = if (cardList.isEmpty()) 0.0 else currentState.balance

                    currentState.copy(
                        cards = cardList,
                        balance = updatedBalance
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: WalletIntent) {
        when (intent) {
            is WalletIntent.LoadWalletData -> loadWalletData()
            is WalletIntent.RefreshWalletData -> refreshWalletData()
            is WalletIntent.SelectedTab -> handleTabSelect(intent.tab)
            is WalletIntent.Withdraw -> executeWithdraw(intent.amount, intent.cardNumber)
            is WalletIntent.LoadMoreTransactions -> loadNextTransactionsPage()
            is WalletIntent.DeleteCard -> handleDeleteCard(intent.cardId)
            is WalletIntent.SetPrimaryCard -> handleSetPrimaryCard(intent.cardId)
        }
    }

    fun handleTabSelect(tab: WalletTab) {
        _state.update { it.copy(selectionTab = tab) }
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            currentPage = 1

            // Sync remote bank cards into local Room DB cache
            repository.syncCards()

            val walletResult = repository.fetchWallet()
            val transactionResult = repository.fetchTransactions(page = currentPage, pageSize = pageSize)

            if (walletResult.isSuccess && transactionResult.isSuccess) {
                val wallet = walletResult.getOrThrow()
                val initialTransactions = transactionResult.getOrThrow().map { it.toDomain() }

                val incomeSum = initialTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val calculatedGrowth = if (wallet.balance > 0) ((incomeSum / wallet.balance) * 100).toInt().coerceIn(1, 99) else 12

                _state.update {
                    it.copy(
                        isLoading = false,
                        balance = wallet.balance,
                        currency = wallet.currency,
                        weeklyGrowthPercentage = calculatedGrowth,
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

    private fun refreshWalletData() {
        loadWalletData()
    }

    private fun executeWithdraw(amount: Double, cardNumber: String) {
        if (amount <= 0 || amount > _state.value.balance) {
            viewModelScope.launch {
                _eventChannel.send(WalletEvent.ShowError("Mablag' yetarli emas"))
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isWithdrawLoading = true) }

            repository.withdrawFunds(amount = amount, cardNumber = cardNumber)
                .onSuccess {
                    _state.update { it.copy(isWithdrawLoading = false) }
                    _eventChannel.send(WalletEvent.WithdrawSuccess)

                    loadWalletData()
                }
                .onFailure { error ->
                    _state.update { it.copy(isWithdrawLoading = false) }
                    _eventChannel.send(
                        WalletEvent.ShowError(error.localizedMessage ?: "Mablag' yechib olishda xatolik")
                    )
                }
        }
    }

    private fun loadNextTransactionsPage() {
        if (_state.value.isLoadingMoreTransactions || _state.value.isEndReached) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMoreTransactions = true) }

            val nextPage = currentPage + 1
            val result = repository.fetchTransactions(page = nextPage, pageSize = pageSize)
            result.onSuccess { dtoList ->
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

    private fun handleDeleteCard(cardId: String) {
        viewModelScope.launch {
            repository.deleteCard(cardId)
                .onFailure { error ->
                    _eventChannel.send(
                        WalletEvent.ShowError(error.localizedMessage ?: "Kartani o'chirishda xatolik yuz berdi")
                    )
                }
        }
    }

    private fun handleSetPrimaryCard(cardId: String) {
        viewModelScope.launch {
            repository.setPrimaryCard(cardId)
                .onFailure { error ->
                    _eventChannel.send(
                        WalletEvent.ShowError(error.localizedMessage ?: "Asosiy kartani o'zgartirishda xatolik yuz berdi")
                    )
                }
        }
    }
}