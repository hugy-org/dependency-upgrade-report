package hugy.dependencyreport.core.http

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpTimeoutException
import java.time.Duration
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

internal fun HttpClient.readText(
    request: HttpRequest,
    timeout: Duration = Duration.ofSeconds(30),
): HttpResponse<String> {
    val response = sendAsync(request, HttpResponse.BodyHandlers.ofString())
    try {
        return response.get(timeout.toMillis(), TimeUnit.MILLISECONDS)
    } catch (exception: TimeoutException) {
        throw HttpTimeoutException("HTTP response timed out after ${timeout.toMillis()} ms")
    } catch (exception: ExecutionException) {
        throw exception.cause ?: exception
    } finally {
        response.cancel(true)
    }
}
