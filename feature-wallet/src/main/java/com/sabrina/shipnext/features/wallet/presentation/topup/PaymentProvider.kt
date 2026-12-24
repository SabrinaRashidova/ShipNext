package com.sabrina.shipnext.features.wallet.presentation.topup

import androidx.compose.ui.graphics.Color

enum class PaymentProvider(val displayName: String, val badgeColor: Color) {
    CLICK("Click Pass", Color(0xFF00A8FF)),
    PAYME("Payme", Color(0xFF00CCCC)),
    UZUM("Uzum Pay", Color(0xFF7B2CBF))
}