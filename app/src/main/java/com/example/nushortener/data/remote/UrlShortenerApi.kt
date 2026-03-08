package com.example.nushortener.data.remote

import com.example.nushortener.data.remote.dto.ShortenUrlRequest
import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UrlShortenerApi {

    @POST("api/alias")
    suspend fun shortenUrl(@Body request: ShortenUrlRequest): Response<ShortenUrlResponse>
}
