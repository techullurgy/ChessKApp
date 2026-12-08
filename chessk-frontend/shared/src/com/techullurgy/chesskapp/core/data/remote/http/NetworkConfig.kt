package com.techullurgy.chesskapp.core.data.remote.http

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class NetworkConfig(
    val maxRetries: Int = 1,
    val retryDelay: Duration = 500.milliseconds
)