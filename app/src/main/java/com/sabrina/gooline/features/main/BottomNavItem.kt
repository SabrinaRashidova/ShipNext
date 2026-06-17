package com.sabrina.gooline.features.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
){
    object Orders : BottomNavItem("orders","Yuklar", Icons.Outlined.LocalShipping)
    object Process : BottomNavItem("process","Jarayon", Icons.Outlined.Map)
    object Wallet : BottomNavItem("wallet","Hamyon", Icons.Outlined.AccountBalanceWallet)
    object Profile :  BottomNavItem("profile","Profil", Icons.Outlined.AccountCircle)
}
