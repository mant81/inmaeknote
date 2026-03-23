package com.sschoi.inmaeknote.data.remote

import com.sschoi.inmaeknote.data.model.BusinessCard
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("sync/cards")
    suspend fun syncCard(@Body card: BusinessCard): Response<Unit>
}
