package com.sabrina.shipnext.main.presentation


import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sabrina.shipnext.R
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.feature.auth.navigation.LoginRoute
import com.sabrina.shipnext.features.active_orders.presentation.ActiveOrdersScreen
import com.sabrina.shipnext.features.orders.presentation.OrdersIntent
import com.sabrina.shipnext.features.orders.presentation.OrdersScreen
import com.sabrina.shipnext.features.orders.presentation.OrdersViewModel
import com.sabrina.shipnext.feature.profile.presentation.ProfileScreen
import com.sabrina.shipnext.features.wallet.presentation.WalletIntent
import com.sabrina.shipnext.features.wallet.presentation.WalletScreenRoot
import com.sabrina.shipnext.features.wallet.presentation.WalletTab
import com.sabrina.shipnext.features.wallet.presentation.WalletViewModel
import com.sabrina.shipnext.navigation.CargoDetailsRoute
import com.sabrina.shipnext.navigation.ChatRoute
import com.sabrina.shipnext.navigation.MainGraph
import com.sabrina.shipnext.navigation.MyCargosRoute
import com.sabrina.shipnext.navigation.OrdersRoute
import com.sabrina.shipnext.navigation.ProcessRoute
import com.sabrina.shipnext.navigation.ProfileRoute
import com.sabrina.shipnext.navigation.SettingsRoute
import com.sabrina.shipnext.navigation.TopUpRoute
import com.sabrina.shipnext.navigation.WalletRoute
import androidx.core.net.toUri
import com.sabrina.shipnext.feature.chat.chat_list.presentation.ChatListScreen
import com.sabrina.shipnext.navigation.ChatListRoute
import com.sabrina.shipnext.BuildConfig

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(
    rootNavController: NavHostController,
) {
    val bottomNavController = rememberNavController()
    val items = listOf(
        BottomNavItem.Orders,
        BottomNavItem.Process,
        BottomNavItem.Wallet,
        BottomNavItem.Profile
    )

    val ordersViewModel: OrdersViewModel = hiltViewModel()
    val walletViewModel: WalletViewModel = hiltViewModel()

    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
            ) {
                androidx.compose.material3.HorizontalDivider(color = com.sabrina.shipnext.core.theme.ShipNextCardBorder)
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround
                ) {
                    items.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier.weight(1f)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                                .clickable {
                                    bottomNavController.navigate(item.route) {
                                        popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }.padding(vertical = 4.dp),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.size(width = 52.dp, height = 30.dp)
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        androidx.compose.foundation.shape.CircleShape),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else TextSecondary,
                                    modifier = Modifier.size(21.dp))
                            }
                            Text(stringResource(item.titleRes), style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else TextSecondary,
                                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium)
                        }
                    }
                }
            }
        }
    ) { innerPadding->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavItem.Orders.route,
            modifier = Modifier.padding(innerPadding)
        ){
            composable<OrdersRoute> {backStackEntry ->
                val state by ordersViewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    ordersViewModel.handleIntent(OrdersIntent.RefreshCargos)
                }
                OrdersScreen(
                    state = state,
                    onIntent = { intent -> ordersViewModel.handleIntent(intent)},
                    onCargoClick = { selectedCargo ->
                        selectedCargo.id.let {cargoId->
                            rootNavController.navigate(CargoDetailsRoute(cargoId = cargoId))
                        }
                    }
                )
            }
            composable<ProcessRoute> {
                ActiveOrdersScreen(
                    onCargoClick = {cargoId->
                        rootNavController.navigate(CargoDetailsRoute(cargoId = cargoId))
                    },
                    onChatClick = { cargoId->
                        rootNavController.navigate(ChatRoute(cargoId = cargoId))
                    }
                )
            }
            composable<WalletRoute> {
                WalletScreenRoot(
                    isDemoPayment = BuildConfig.IS_DEMO_PAYMENT,
                    viewModel = walletViewModel,
                    onTopUpClick = {
                        rootNavController.navigate(TopUpRoute)
                    },
                    onContactOperatorClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            "https://t.me/de_rinaa".toUri()
                        )

                        try {
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.main_telegram_unavailable),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            }

            composable<ChatListRoute> {
                ChatListScreen(
                    onConversationClick = { cargoId ->
                        rootNavController.navigate(ChatRoute(cargoId = cargoId))
                    }
                )
            }

            composable<ProfileRoute>{
                ProfileScreen(
                    onNavigateToMyCargo = {
                        rootNavController.navigate(MyCargosRoute)
                    },
                    onNavigateToHistory = {
                        walletViewModel.onIntent(
                            WalletIntent.SelectedTab(WalletTab.HISTORY)
                        )
                        bottomNavController.navigate(WalletRoute){
                            popUpTo(bottomNavController.graph.findStartDestination().id){
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onSettingsClick = {
                        rootNavController.navigate(SettingsRoute)
                    },
                    onLogoutClick = {
                        rootNavController.navigate(LoginRoute){
                            popUpTo<MainGraph> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
























