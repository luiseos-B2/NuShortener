package com.example.nushortener.data.utils

suspend fun <T> safeCall(block: suspend () -> T): Result<T> = runCatching { block() }
