package com.example.nushortener.di

import com.example.nushortener.BuildConfig
import com.example.nushortener.data.local.UrlMemoryDataSource
import com.example.nushortener.data.local.UrlMemoryDataSourceImpl
import com.example.nushortener.data.remote.NetworkConfig
import com.example.nushortener.data.remote.UrlShortenerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            )
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(NetworkConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideUrlShortenerApi(retrofit: Retrofit): UrlShortenerApi =
        retrofit.create(UrlShortenerApi::class.java)

    @Provides
    @Named(URL_CACHE_MAX_SIZE_QUALIFIER)
    @Singleton
    fun provideUrlCacheMaxSize(): Int = DEFAULT_URL_CACHE_MAX_SIZE

    @Provides
    @Singleton
    fun provideUrlMemoryDataSource(
        @Named(URL_CACHE_MAX_SIZE_QUALIFIER) maxSize: Int
    ): UrlMemoryDataSource = UrlMemoryDataSourceImpl(maxSize)

    private const val URL_CACHE_MAX_SIZE_QUALIFIER = "url_cache_max_size"
    private const val NETWORK_TIMEOUT_SECONDS = 60L
    private const val DEFAULT_URL_CACHE_MAX_SIZE = 100
}
