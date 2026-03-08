package com.example.nushortener.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ShortenUrlResponse(
    @SerializedName("alias") val alias: String? = null,
    @SerializedName("_links") val links: Links? = null
) {
    data class Links(
        @SerializedName("self") val self: String? = null,
        @SerializedName("short") val shortUrl: String? = null
    )
}
