package de.oehpehenvau.core.transit

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/**
 * A Transitous answering every request of a path with a recorded answer, and keeping the requests
 * it got.
 */
class FakeTransitous {

  private class Answer(val status: HttpStatusCode, val body: String)

  private val answers = mutableMapOf<String, Answer>()
  private var failure: Exception? = null

  val requests = mutableListOf<HttpRequestData>()

  val lastRequest: HttpRequestData
    get() = requests.last()

  /** Answers requests of [path] with [body] and [status]. */
  fun answer(path: String, body: String, status: HttpStatusCode = HttpStatusCode.OK) = apply {
    answers[path] = Answer(status, body)
  }

  /** Fails every request with [exception], as a network without connection does. */
  fun failWith(exception: Exception) = apply { failure = exception }

  fun client(appVersion: String = "0.1.0") =
    TransitousClient(
      appVersion,
      TransitousClient.DEFAULT_BASE_URL,
      MockEngine { request ->
        requests += request
        failure?.let { throw it }
        val answer =
          answers[request.url.encodedPath] ?: error("No answer for ${request.url.encodedPath}")
        respond(
          answer.body,
          answer.status,
          headersOf(HttpHeaders.ContentType, "application/json"),
        )
      },
    )
}

/** The value of the query parameter [name] of a request. */
fun HttpRequestData.parameter(name: String): String? = url.parameters[name]
