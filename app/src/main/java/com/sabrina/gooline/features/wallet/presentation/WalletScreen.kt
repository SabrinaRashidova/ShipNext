package com.sabrina.gooline.features.wallet.presentation

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import com.sabrina.gooline.core.theme.GooLineBadgeBgAmber
import com.sabrina.gooline.core.theme.GooLineButtonTextDark
import com.sabrina.gooline.core.theme.GooLineCardBorder
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.GooLineSupportIconTint
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.features.wallet.domain.TransactionType
import com.sabrina.gooline.features.wallet.presentation.components.DayEarning
import com.sabrina.gooline.features.wallet.presentation.components.TabButton
import com.sabrina.gooline.features.wallet.presentation.components.TransactionItemRow
import com.sabrina.gooline.features.wallet.presentation.components.WeeklyEarningsChart
import com.sabrina.gooline.features.wallet.presentation.components.WithdrawBottomSheet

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
    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItem >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !state.isLoadingMoreTransactions && !state.isEndReached) {
            onIntent(WalletIntent.LoadMoreTransactions)
        }
    }

    val filteredTransactions = remember(state.selectionTab, state.transactions) {
        when (state.selectionTab) {
            WalletTab.MAIN -> state.transactions.take(5)
            WalletTab.HISTORY -> state.transactions
            WalletTab.CARDS -> emptyList()
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { onIntent(WalletIntent.RefreshWalletData) },
        state = pullToRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .background(GooLineBackground)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(GooLineBackground)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Section
            item {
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
            }

            // Tab Selector with Icons
            item {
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
            }

            // Total Balance Card with Wallet Icon Watermark
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = GooLineBackgroundDarker)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = stringResource(id = R.string.total_balance_title),
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = decimalFormatter.format(state.balance),
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = state.currency,
                                        color = TextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showWithdrawSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GooLineSecondary)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.CallMade,
                                    contentDescription = null,
                                    tint = GooLineButtonTextDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(id = R.string.withdraw_button),
                                    color = GooLineButtonTextDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GooLineCardBorder)
                                    .clickable { onTopUpClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Weekly Earnings Chart Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = GooLineBackgroundDarker)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.weekly_earnings),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GooLineBadgeBgAmber)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+${state.weeklyGrowthPercentage}%",
                                    color = GooLineWarningAmber,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val dynamicChartData = listOf(
                            DayEarning("Du", 1200000.0),
                            DayEarning("Se", 800000.0),
                            DayEarning("Ch", 4200000.0, isToday = true),
                            DayEarning("Pa", 1500000.0),
                            DayEarning("Ju", 2100000.0),
                            DayEarning("Sha", 3000000.0),
                            DayEarning("Ya", 0.0)
                        )

                        WeeklyEarningsChart(weeklyData = dynamicChartData)
                    }
                }
            }

            // Recent Transactions Header
            item {
                val titlesRes = when(state.selectionTab) {
                    WalletTab.MAIN -> R.string.recent_transactions
                    WalletTab.HISTORY -> R.string.tab_history
                    WalletTab.CARDS -> R.string.tab_cards
                }
                Text(
                    text = stringResource(id = titlesRes),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (state.selectionTab == WalletTab.CARDS){
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GooLineBackgroundDarker)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ){
                            Text(
                                text = "Ulangan kartalar mavjud emas",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }else if (filteredTransactions.isEmpty()){
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GooLineBackgroundDarker)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Operatsiyalar topilmadi",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }else {
                items(filteredTransactions, key = { it.id }) { item ->
                    TransactionItemRow(transaction = item, decimalFormatter = decimalFormatter)
                }
            }

            if (state.isLoadingMoreTransactions) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = GooLineSecondary,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            // Support Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = GooLineBackgroundDarker)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.support_needed_title),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.support_needed_subtitle),
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onContactOperatorClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GooLineCardBorder)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.contact_operator),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = GooLineSupportIconTint,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }
            }
        }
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