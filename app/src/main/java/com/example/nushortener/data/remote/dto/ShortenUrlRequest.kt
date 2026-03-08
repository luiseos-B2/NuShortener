package com.example.nushortener.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ShortenUrlRequest(
    @SerializedName("url") val url: String
)
