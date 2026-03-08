package com.example.nushortener.data.remote

import com.example.nushortener.BuildConfig

object NetworkConfig {
    val BASE_URL: String = if (BuildConfig.DEBUG) {
        "https://url-shortener-server.onrender.com/"
    } else {
        "https://url-shortener-server.onrender.com/"
    }
}
