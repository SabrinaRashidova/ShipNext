package com.sabrina.shipnext.features.wallet.data.mapper

import com.sabrina.shipnext.features.wallet.data.dto.WalletTransactionDto
import com.sabrina.shipnext.features.wallet.domain.model.TransactionInfo
import com.sabrina.shipnext.features.wallet.domain.model.TransactionType


fun WalletTransactionDto.toDomain(): TransactionInfo {
    val transactionType = if (this.type.equals("INCOME", ignoreCase = true)){
        TransactionType.INCOME
    } else {
        TransactionType.FEE
    }

    return TransactionInfo(
        id = this.id,
        title = this.title,
        timestamp = this.createdAt,
        amount = this.amount,
        type = transactionType,
        statusText = this.status
    )
}