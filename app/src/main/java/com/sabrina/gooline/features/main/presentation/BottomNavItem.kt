package com.sabrina.gooline.features.main.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector
import com.sabrina.gooline.navigation.OrdersRoute
import com.sabrina.gooline.navigation.ProcessRoute
import com.sabrina.gooline.navigation.ProfileRoute
import com.sabrina.gooline.navigation.WalletRoute

sealed class BottomNavItem(
    val route: Any,
    val title: String,
    val icon: ImageVector
){
    object Orders : BottomNavItem(OrdersRoute,"Yuklar", Icons.Outlined.LocalShipping)
    object Process : BottomNavItem(ProcessRoute,"Jarayon", Icons.Outlined.Map)
    object Wallet : BottomNavItem(WalletRoute,"Hamyon", Icons.Outlined.AccountBalanceWallet)
    object Profile :  BottomNavItem(ProfileRoute,"Profil", Icons.Outlined.AccountCircle)
}
