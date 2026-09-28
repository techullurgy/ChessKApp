package com.techullurgy.chesskapp.core.data.remote.http

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds


context(request: SafeNetworkRequest)
inline fun <reified T> safeNetworkFlow(
    params: NetworkRequestParams,
    config: NetworkConfig = NetworkConfig()
): Flow<Result<T>> {
    return request.internalSafeNetworkFlow<T>(params, config)
}

class SafeNetworkRequest internal constructor(
    @PublishedApi internal val client: HttpClient
) {
    @PublishedApi
    internal inline fun <reified T> internalSafeNetworkFlow(
        params: NetworkRequestParams,
        config: NetworkConfig = NetworkConfig()
    ): Flow<Result<T>> =
        flow {
            emit(executeRequest<T>(params))
        }.retryWhen { cause, attempt ->
            if (
                cause.isRetryable() &&
                attempt < config.maxRetries
            ) {
                delay(
                    calculateRetryDelay(
                        attempt,
                        config
                    )
                )

                true
            } else {
                false
            }
        }.map<T, Result<T>> {
            Result.success(it)
        }.catch { cause ->
            if(cause is CancellationException) throw cause

            emit(Result.failure(cause))
        }

    @PublishedApi
    internal suspend inline fun <reified T> executeRequest(
        params: NetworkRequestParams
    ): T {
        val response = client.request {
            params.applyTo(this)
        }

        if (!response.status.isSuccess()) {
            throw HttpException(
                status = response.status.value,
                body = response.bodyAsText()
            )
        }

        return response.body<T>()
    }

    @PublishedApi
    internal fun Throwable.isRetryable(): Boolean = when (this) {
        is IOException -> true

        is HttpException ->
            status == 429 || status in 500..599

        else -> false
    }

    @PublishedApi
    internal fun calculateRetryDelay(
        attempt: Long,
        config: NetworkConfig
    ): Duration {
        val exponent = attempt.coerceAtMost(30)

        return (config.retryDelay.inWholeMilliseconds * (1L shl exponent.toInt())).milliseconds
    }

    @PublishedApi
    internal fun NetworkRequestParams.applyTo(builder: HttpRequestBuilder) {
        with(builder) {
            url(this@applyTo.url)

            method = when(this@applyTo.method) {
                NetworkRequestMethod.GET -> HttpMethod.Get
                NetworkRequestMethod.POST -> HttpMethod.Post
                NetworkRequestMethod.PUT -> HttpMethod.Put
                NetworkRequestMethod.DELETE -> HttpMethod.Delete
            }

            this@applyTo.headers.forEach { (key, value) ->
                header(key, value)
            }

            this@applyTo.queryParams.forEach { (key, value) ->
                parameter(key, value)
            }

            if(this@applyTo is NetworkRequestParams.WithBody<*>) {
                if(!this@applyTo.headers.containsKey(HttpHeaders.ContentType)) {
                    contentType(ContentType.Application.Json)
                }
                setBody(this@applyTo.body)
            }
        }
    }
}

class HttpException(
    val status: Int,
    val body: String? = null
) : Exception("HTTP $status: $body")