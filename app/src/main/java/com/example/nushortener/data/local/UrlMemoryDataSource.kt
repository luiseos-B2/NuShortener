package com.example.nushortener.data.local

import com.example.nushortener.domain.model.ShortenedUrl

interface UrlMemoryDataSource {

    fun save(url: ShortenedUrl)

    fun getAll(): List<ShortenedUrl>

    fun clear()
}