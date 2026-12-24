package com.sabrina.shipnext.features.wallet.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import android.os.Build
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextBackgroundDarker
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.ShipNextWarningAmber
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.features.wallet.presentation.tab.TabButton
import com.sabrina.shipnext.features.wallet.presentation.tab.WithdrawBottomSheet
import com.sabrina.shipnext.features.wallet.presentation.tab.cards.CardsTabContent
import com.sabrina.shipnext.features.wallet.presentation.tab.cards.addcard.AddCardBottomSheet
import com.sabrina.shipnext.features.wallet.presentation.tab.history.HistoryTabContent
import com.sabrina.shipnext.features.wallet.presentation.tab.main.MainWalletTabContent

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreenRoot(
    viewModel: WalletViewModel = hiltViewModel(),
    isDemoPayment: Boolean,
    onContactOperatorClick: () -> Unit = {},
    onTopUpClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val withdrawRequestSent = stringResource(R.string.withdraw_request_sent)
    val walletErrorTranslations = mapOf(
        "Kartalarni sinxronlashda xatolik" to
                stringResource(R.string.wallet_cards_sync_error),
        "Summani to'g'ri kiriting" to
                stringResource(R.string.wallet_invalid_amount),
        "Mablag' yetarli emas" to
                stringResource(R.string.insufficient_funds),
        "Mablag' yechib olishda xatolik" to
                stringResource(R.string.wallet_withdraw_error),
        "Tarixni yuklab bo'lmadi" to
                stringResource(R.string.wallet_history_load_error),
        "Kartani o'chirishda xatolik yuz berdi" to
                stringResource(R.string.wallet_card_delete_error),
        "Asosiy kartani o'zgartirishda xatolik yuz berdi" to
                stringResource(R.string.wallet_primary_card_error),
        "Ma'lumotlarni yuklashda xatolik yuz berdi" to
                stringResource(R.string.wallet_data_load_error)
    )

    DisposableEffect(lifecycleOwner,viewModel) {
        val observer = LifecycleEventObserver{_,event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(WalletIntent.RefreshWalletData)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is WalletEvent.WithdrawRequestCreated -> {
                    // report the actual pending state instead of claiming a payout completed.
                    makeText(context, withdrawRequestSent, Toast.LENGTH_SHORT).show()
                }
                is WalletEvent.ShowError -> {
                    val message = walletErrorTranslations[event.message]
                        ?: context.getString(R.string.error_unknown)
                    makeText(context, message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ShipNextBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ShipNextSecondary)
        }
    } else {
        WalletScreen(
            state = state,
            onIntent = viewModel::onIntent,
            isDemoPayment = isDemoPayment,
            onTopUpClick = onTopUpClick,
            onContactOperatorClick = onContactOperatorClick
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    state: WalletState,
    onIntent: (WalletIntent) -> Unit,
    isDemoPayment: Boolean,
    onTopUpClick: () -> Unit = {},
    onContactOperatorClick: () -> Unit = {}
) {
    val decimalFormatter = remember {
        DecimalFormat("#,###", DecimalFormatSymbols().apply { groupingSeparator = ',' })
    }

    var showWithdrawSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val pullToRefreshState = rememberPullToRefreshState()

    var showAddCardSheet by remember { mutableStateOf(false) }
    val addCardSheetState = rememberModalBottomSheetState()

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { onIntent(WalletIntent.RefreshWalletData) },
        state = pullToRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .background(ShipNextBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.finance_label),
                        color = ShipNextWarningAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.wallet_title),
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ShipNextBackgroundDarker)
                        .clickable {},
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = stringResource(R.string.wallet_statement_desc),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Tab Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabButton(
                    title = stringResource(id = R.string.tab_main),
                    isSelected = state.selectionTab == WalletTab.MAIN,
                    onClick = { onIntent(WalletIntent.SelectedTab(WalletTab.MAIN)) },
                    modifier = Modifier.weight(1f)
                )
                TabButton(
                    title = stringResource(id = R.string.tab_history),
                    isSelected = state.selectionTab == WalletTab.HISTORY,
                    icon = Icons.Default.History,
                    onClick = { onIntent(WalletIntent.SelectedTab(WalletTab.HISTORY)) },
                    modifier = Modifier.weight(1f)
                )
                TabButton(
                    title = stringResource(id = R.string.tab_cards),
                    isSelected = state.selectionTab == WalletTab.CARDS,
                    icon = Icons.Default.CreditCard,
                    onClick = { onIntent(WalletIntent.SelectedTab(WalletTab.CARDS)) },
                    modifier = Modifier.weight(1f)
                )
            }

            // DEDICATED SCREEN VIEW SWAPPING
            when (state.selectionTab) {
                WalletTab.MAIN -> MainWalletTabContent(
                    state = state,
                    decimalFormatter = decimalFormatter,
                    onWithdrawClick = { showWithdrawSheet = true },
                    onTopUpClick = onTopUpClick,
                    onContactOperatorClick = onContactOperatorClick,
                    onLoadMore = { onIntent(WalletIntent.LoadMoreTransactions) }
                )

                WalletTab.HISTORY -> HistoryTabContent(
                    transactions = state.transactions,
                    decimalFormatter = decimalFormatter
                )

                WalletTab.CARDS -> CardsTabContent(
                    cards = state.cards,
                    onAddCardClick = { showAddCardSheet = true },
                    onSetPrimaryClick = { cardId -> onIntent(WalletIntent.SetPrimaryCard(cardId)) },
                    onDeleteCardClick = { cardId -> onIntent(WalletIntent.DeleteCard(cardId)) }
                )
            }
        }
    }

    if (showAddCardSheet) {
        AddCardBottomSheet(
            onDismiss = { showAddCardSheet = false },
            isDemoPayment =isDemoPayment
        )
    }

    if (showWithdrawSheet) {
        WithdrawBottomSheet(
            sheetState = sheetState,
            currentBalance = state.balance,
            cards = state.cards,
            currency = state.currency,
            onDismiss = { showWithdrawSheet = false },
            onConfirmWithdraw = { amount, cardId ->
                onIntent(WalletIntent.Withdraw(amount, cardId))
                showWithdrawSheet = false
            }
        )
    }
}
