package com.sabrina.gooline.features.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
){
    object Orders : BottomNavItem("orders","Buyurtmalar", Icons.Default.LocalShipping)
    object MyTrips : BottomNavItem("my_trips","Reyislarim", Icons.Default.ListAlt)
    object Profile :  BottomNavItem("profile","Profil", Icons.Default.AccountCircle)
}
