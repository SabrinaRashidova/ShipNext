package com.sabrina.gooline.features.wallet.data.remote

import com.sabrina.gooline.features.wallet.data.remote.dto.AddCardRequestDto
import com.sabrina.gooline.features.wallet.data.remote.dto.BankCargoDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface WalletApiService {

    @GET("v1/wallet/cards")
    suspend fun getCards(): List<BankCargoDto>

    @POST("v1/wallet/cards/add")
    suspend fun addCard(@Body request: AddCardRequestDto): BankCargoDto

    @DELETE("v1/wallet/cards/{cardId}")
    suspend fun deleteCard(@Path("cardId") cardId: String)

    @PUT("v1/wallet/cards/{cardId}/primary")
    suspend fun setPrimaryCard(@Path("cardId") cardId: String)
}