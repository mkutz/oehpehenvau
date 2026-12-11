package de.oehpehenvau.core.transit

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable

/** Covers `transit-data-access`. */
class TransitDataAccessTest {

  @Serializable private class Health(val status: String)

  private val path = "/api/v1/health"

  private suspend fun TransitousClient.health() = fetch(path, mapOf(), Health.serializer())

  // Requirement: Identifying the app

  @Test
  fun `User-Agent of a search names the app with its version and the project`() = runTest {
    val transitous = FakeTransitous().answer("/api/v1/geocode", PlaceRecordings.NO_MATCH)
    transitous.client(appVersion = "0.1.0").searchPlaces("Berlin Hbf", near = null)
    assertEquals(
      "Oehpehenvau/0.1.0 (+https://github.com/mkutz/oehpehenvau)",
      transitous.lastRequest.headers[HttpHeaders.UserAgent],
    )
  }

  @Test
  fun `every request asks for German names`() = runTest {
    val transitous = FakeTransitous().answer(path, """{"status":"ok"}""")
    transitous.client().health()
    assertEquals("de", transitous.lastRequest.parameter("language"))
  }

  // Requirement: Kinds of failure

  @Test
  fun `No network`() = runTest {
    val transitous = FakeTransitous().failWith(IllegalStateException("offline"))
    assertFailsWith<TransitException.Unreachable> { transitous.client().health() }
  }

  @Test
  fun `Source failing`() = runTest {
    val transitous =
      FakeTransitous().answer(path, """{"error":"internal"}""", HttpStatusCode.InternalServerError)
    val failure = assertFailsWith<TransitException.SourceFailed> { transitous.client().health() }
    assertEquals(500, failure.status)
  }

  @Test
  fun `Source overloaded`() = runTest {
    val transitous = FakeTransitous().answer(path, "", HttpStatusCode.TooManyRequests)
    assertFailsWith<TransitException.Overloaded> { transitous.client().health() }
  }

  @Test
  fun `Request rejected`() = runTest {
    // Recorded: a journey search with the start "nowhere".
    val transitous =
      FakeTransitous().answer(path, """{"error":"unknown feed id \"\""}""", HttpStatusCode.NotFound)
    val failure = assertFailsWith<TransitException.Rejected> { transitous.client().health() }
    assertEquals("unknown feed id \"\"", failure.sourceMessage)
  }

  @Test
  fun `rejected request without the source's message`() = runTest {
    val transitous = FakeTransitous().answer(path, "Bad Request", HttpStatusCode.BadRequest)
    val failure = assertFailsWith<TransitException.Rejected> { transitous.client().health() }
    assertEquals(null, failure.sourceMessage)
  }
}
