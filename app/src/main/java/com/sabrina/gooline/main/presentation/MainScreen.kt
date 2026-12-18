package com.sabrina.gooline.main.presentation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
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
import com.sabrina.gooline.BuildConfig
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.feature.auth.navigation.LoginRoute
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersScreen
import com.sabrina.gooline.features.orders.presentation.OrdersIntent
import com.sabrina.gooline.features.orders.presentation.OrdersScreen
import com.sabrina.gooline.features.orders.presentation.OrdersViewModel
import com.sabrina.gooline.feature.profile.presentation.ProfileScreen
import com.sabrina.gooline.features.wallet.presentation.WalletIntent
import com.sabrina.gooline.features.wallet.presentation.WalletScreenRoot
import com.sabrina.gooline.features.wallet.presentation.WalletTab
import com.sabrina.gooline.features.wallet.presentation.WalletViewModel
import com.sabrina.gooline.navigation.CargoDetailsRoute
import com.sabrina.gooline.navigation.ChatRoute
import com.sabrina.gooline.navigation.MainGraph
import com.sabrina.gooline.navigation.MyCargosRoute
import com.sabrina.gooline.navigation.OrdersRoute
import com.sabrina.gooline.navigation.ProcessRoute
import com.sabrina.gooline.navigation.ProfileRoute
import com.sabrina.gooline.navigation.SettingsRoute
import com.sabrina.gooline.navigation.TopUpRoute
import com.sabrina.gooline.navigation.WalletRoute
import androidx.core.net.toUri
import com.sabrina.gooline.feature.chat.chat_list.presentation.ChatListScreen
import com.sabrina.gooline.navigation.ChatListRoute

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
            NavigationBar(
                containerColor = Color(0xFF0E1726),
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any{ it.hasRoute(item.route::class)} == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = stringResource(item.titleRes),
                                tint = if (isSelected) GooLineSecondary else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(item.titleRes),
                                color = if (isSelected) TextPrimary else TextSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        selected = isSelected,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFF1E293B)
                        ),
                        onClick = {
                                bottomNavController.navigate(item.route) {
                                    popUpTo(bottomNavController.graph.findStartDestination().id){
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                        }
                    )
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
























