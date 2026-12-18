package com.sabrina.gooline.main.presentation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector
import com.sabrina.gooline.R
import com.sabrina.gooline.navigation.ChatListRoute
import com.sabrina.gooline.navigation.OrdersRoute
import com.sabrina.gooline.navigation.ProcessRoute
import com.sabrina.gooline.navigation.ProfileRoute
import com.sabrina.gooline.navigation.WalletRoute

sealed class BottomNavItem(
    val route: Any,
    @StringRes val titleRes: Int,
    val icon: ImageVector
){
    object Orders : BottomNavItem(OrdersRoute, R.string.nav_orders, Icons.Outlined.LocalShipping)
    object Process : BottomNavItem(ProcessRoute,R.string.nav_process, Icons.Outlined.Map)
    object Wallet : BottomNavItem(ChatListRoute,R.string.nav_chats, Icons.Outlined.ChatBubbleOutline)
    object Profile :  BottomNavItem(ProfileRoute,R.string.nav_profile, Icons.Outlined.AccountCircle)
}
