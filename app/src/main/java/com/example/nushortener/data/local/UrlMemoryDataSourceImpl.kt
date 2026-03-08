package com.example.nushortener.data.local

import com.example.nushortener.domain.model.ShortenedUrl
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UrlMemoryDataSourceImpl @Inject constructor(
    private val maxSize: Int
) : UrlMemoryDataSource {

    private val cache = object : LinkedHashMap<String, ShortenedUrl>(
        maxSize,
        LOAD_FACTOR,
        ACCESS_ORDER
    ) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ShortenedUrl>): Boolean =
            size > maxSize
    }

    @Synchronized
    override fun save(url: ShortenedUrl) {
        cache[url.alias] = url
    }

    @Synchronized
    override fun getAll(): List<ShortenedUrl> =
        cache.values.toList().reversed()

    @Synchronized
    override fun clear() {
        cache.clear()
    }

    companion object {
        private const val LOAD_FACTOR = 0.75f
        private const val ACCESS_ORDER = true
    }
}
