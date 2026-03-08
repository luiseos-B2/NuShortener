package com.example.nushortener.di

import com.example.nushortener.data.remote.datasource.ShortenUrlDataSource
import com.example.nushortener.data.remote.datasource.ShortenUrlRemoteDataSource
import com.example.nushortener.data.repository.UrlRepositoryImpl
import com.example.nushortener.domain.repository.UrlRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModuleBindings {

    @Binds
    @Singleton
    abstract fun bindShortenUrlDataSource(
        impl: ShortenUrlRemoteDataSource
    ): ShortenUrlDataSource

    @Binds
    @Singleton
    abstract fun bindUrlRepository(
        impl: UrlRepositoryImpl
    ): UrlRepository
}
