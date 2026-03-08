package com.example.nushortener.data.remote.datasource

import com.example.nushortener.data.remote.UrlShortenerApi
import com.example.nushortener.data.remote.dto.ShortenUrlRequest
import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import com.example.nushortener.data.utils.safeCall
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShortenUrlRemoteDataSource @Inject constructor(
    private val api: UrlShortenerApi
) : ShortenUrlDataSource {

    override suspend fun shortenUrl(url: String): Result<ShortenUrlResponse> {
        val responseResult = safeCall { api.shortenUrl(ShortenUrlRequest(url)) }
        return responseResult.fold(
            onSuccess = { response -> mapResponseToResult(response) },
            onFailure = { Result.failure(it) }
        )
    }

    private fun mapResponseToResult(response: Response<ShortenUrlResponse>): Result<ShortenUrlResponse> {
        return when {
            response.isSuccessful && response.body() != null -> Result.success(response.body()!!)
            response.isSuccessful -> Result.failure(IllegalStateException("Empty response body"))
            else -> Result.failure(IOException("API error: ${response.code()} ${response.message().orEmpty()}".trim()))
        }
    }
}
