package com.tkofficial.faabox.core.network

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Bounded exponential-backoff retry interceptor for transient GET failures only.
 * Never retries 4xx permanent client errors or non-idempotent requests.
 */
class SafeGetRetryInterceptor(
    private val maxRetries: Int = 2,
    private val baseDelayMs: Long = 350L
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.method.equals("GET", ignoreCase = true)) {
            return chain.proceed(request)
        }

        var attempt = 0
        var lastException: IOException? = null

        while (attempt <= maxRetries) {
            try {
                val response = chain.proceed(request)
                val code = response.code
                val isTransientServerError = code == 502 || code == 503 || code == 504
                if (!isTransientServerError || attempt == maxRetries) {
                    if (code >= 400) {
                        DiagnosticLog.record("HTTP", "$code on ${request.url.encodedPath}")
                    }
                    return response
                }
                response.close()
                DiagnosticLog.record("RETRY", "Transient HTTP $code on ${request.url.encodedPath} (attempt ${attempt + 1})")
            } catch (e: IOException) {
                lastException = e
                if (attempt == maxRetries) {
                    DiagnosticLog.record("NET_ERR", "${e.javaClass.simpleName} on ${request.url.encodedPath}")
                    throw e
                }
                DiagnosticLog.record("RETRY", "IOException on ${request.url.encodedPath} (attempt ${attempt + 1})")
            }
            attempt++
            try {
                Thread.sleep(baseDelayMs * attempt)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                throw lastException ?: IOException("Retry interrupted")
            }
        }
        throw lastException ?: IOException("Exhausted retries")
    }
}
