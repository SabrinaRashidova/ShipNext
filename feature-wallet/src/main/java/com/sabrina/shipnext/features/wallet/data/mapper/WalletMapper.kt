package com.sabrina.shipnext.features.wallet.data.mapper

import com.sabrina.shipnext.features.wallet.data.dto.WalletDto
import com.sabrina.shipnext.features.wallet.domain.model.WalletAccount

//  translate transport DTOs at the data boundary instead of leaking them into domain.
fun WalletDto.toDomain() = WalletAccount(id = id, balance = balance, currency = currency)
