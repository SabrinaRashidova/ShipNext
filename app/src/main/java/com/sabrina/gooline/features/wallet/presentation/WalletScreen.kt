package com.sabrina.gooline.features.wallet.presentation

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import android.widget.Toast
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.GooLineBackground
import com.sabrina.gooline.core.theme.GooLineBackgroundDarker
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.features.wallet.presentation.components.TabButton
import com.sabrina.gooline.features.wallet.presentation.components.WithdrawBottomSheet
import com.sabrina.gooline.features.wallet.presentation.components.cards.CardsTabContent
import com.sabrina.gooline.features.wallet.presentation.components.cards.addcard.AddCardBottomSheet
import com.sabrina.gooline.features.wallet.presentation.components.history.HistoryTabContent
import com.sabrina.gooline.features.wallet.presentation.components.main.MainWalletTabContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreenRoot(
    viewModel: WalletViewModel = hiltViewModel(),
    onContactOperatorClick: () -> Unit = {},
    onTopUpClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is WalletEvent.WithdrawSuccess -> {
                    Toast.makeText(context, "Mablag' muvaffaqiyatli yechib olindi", Toast.LENGTH_SHORT).show()
                }
                is WalletEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GooLineBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GooLineSecondary)
        }
    } else {
        WalletScreen(
            state = state,
            onIntent = viewModel::onIntent,
            onTopUpClick = onTopUpClick,
            onContactOperatorClick = onContactOperatorClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    state: WalletState,
    onIntent: (WalletIntent) -> Unit,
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
            .background(GooLineBackground)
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
                        color = GooLineWarningAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.wallet_title),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GooLineBackgroundDarker)
                        .clickable {},
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Statement",
                        tint = Color.White,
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
            sheetState = addCardSheetState,
            onDismiss = { showAddCardSheet = false },
            onAddCardConfirm = { cardNumber, expiry, cardholder ->
                onIntent(WalletIntent.AddCard(cardNumber, expiry, cardholder))
                showAddCardSheet = false
            }
        )
    }

    if (showWithdrawSheet) {
        WithdrawBottomSheet(
            sheetState = sheetState,
            currentBalance = state.balance,
            currency = state.currency,
            onDismiss = { showWithdrawSheet = false },
            onConfirmWithdraw = { amount, cardNumber ->
                onIntent(WalletIntent.Withdraw(amount, cardNumber))
                showWithdrawSheet = false
            }
        )
    }
}