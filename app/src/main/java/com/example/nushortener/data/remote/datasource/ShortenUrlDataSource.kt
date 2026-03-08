package com.example.nushortener.data.remote.datasource

import com.example.nushortener.data.remote.dto.ShortenUrlResponse

interface ShortenUrlDataSource {

    suspend fun shortenUrl(url: String): Result<ShortenUrlResponse>
}
