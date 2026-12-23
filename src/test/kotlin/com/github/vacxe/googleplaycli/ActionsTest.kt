package com.github.vacxe.googleplaycli

import com.github.vacxe.googleplaycli.actions.Listings
import com.github.vacxe.googleplaycli.actions.Testers
import com.github.vacxe.googleplaycli.actions.Tracks
import com.github.vacxe.googleplaycli.actions.model.*
import com.google.api.client.http.LowLevelHttpRequest
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.testing.http.MockHttpTransport
import com.google.api.client.testing.http.MockLowLevelHttpRequest
import com.google.api.client.testing.http.MockLowLevelHttpResponse
import com.google.api.services.androidpublisher.AndroidPublisher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayOutputStream

class ActionsTest {

    private data class Call(val method: String, val path: String, val body: String)

    /** Records every request and answers it with a canned response chosen by [respond]. */
    private class RecordingTransport(
        private val respond: (method: String, path: String) -> Pair<Int, String>
    ) : MockHttpTransport() {
        val calls = mutableListOf<Call>()
        val urls = mutableListOf<String>()

        override fun buildRequest(method: String, url: String): LowLevelHttpRequest =
            object : MockLowLevelHttpRequest(url) {
                override fun execute(): MockLowLevelHttpResponse {
                    val body = ByteArrayOutputStream().also { streamingContent?.writeTo(it) }.toString()
                    val path = url.substringAfter("androidpublisher/v3/").substringBefore("?")
                    calls += Call(method, path, body)
                    urls += url
                    val (status, content) = respond(method, path)
                    return MockLowLevelHttpResponse()
                        .setStatusCode(status)
                        .setContentType("application/json")
                        .setContent(content)
                }
            }
    }

    private class Api(transport: RecordingTransport) : Tracks, Testers, Listings {
        override val androidPublisher: AndroidPublisher =
            AndroidPublisher.Builder(transport, GsonFactory.getDefaultInstance(), null)
                .setApplicationName("test")
                // Keep request bodies readable for assertions.
                .setGoogleClientRequestInitializer { it.disableGZipContent = true }
                .build()
    }

    private val ok: (String, String) -> Pair<Int, String> = { method, path ->
        when {
            method == "POST" && path == "applications/$PKG/edits" -> 200 to """{"id":"$TEMP_EDIT"}"""
            else -> 200 to "{}"
        }
    }

    @Test
    fun readWithoutEditIdDeletesTemporaryEdit() {
        val transport = RecordingTransport(ok)
        Api(transport).tracksList(EditModel(PKG, null, null))

        assertEquals(
            listOf(
                "POST applications/$PKG/edits",
                "GET applications/$PKG/edits/$TEMP_EDIT/tracks",
                "DELETE applications/$PKG/edits/$TEMP_EDIT"
            ),
            transport.calls.map { "${it.method} ${it.path}" }
        )
    }

    @Test
    fun writeWithoutEditIdCommitsTemporaryEdit() {
        val transport = RecordingTransport(ok)
        Api(transport).testersUpdate(TestersUpdateModel(PKG, null, "beta", listOf("g@example.com"), null))

        assertEquals(
            listOf(
                "POST applications/$PKG/edits",
                "PUT applications/$PKG/edits/$TEMP_EDIT/testers/beta",
                "POST applications/$PKG/edits/$TEMP_EDIT:commit"
            ),
            transport.calls.map { "${it.method} ${it.path}" }
        )
    }

    @Test
    fun explicitEditIdIsUsedAsIsWithoutCommit() {
        val transport = RecordingTransport(ok)
        Api(transport).testersUpdate(TestersUpdateModel(PKG, "my-edit", "beta", listOf("g@example.com"), null))

        assertEquals(
            listOf("PUT applications/$PKG/edits/my-edit/testers/beta"),
            transport.calls.map { "${it.method} ${it.path}" }
        )
    }

    @Test
    fun failedWriteDeletesTemporaryEditAndRethrows() {
        val transport = RecordingTransport { method, path ->
            if (path.endsWith("/testers/beta")) 400 to """{"error":{"code":400,"message":"bad"}}"""
            else ok(method, path)
        }
        try {
            Api(transport).testersUpdate(TestersUpdateModel(PKG, null, "beta", emptyList(), null))
            fail("Expected the API error to propagate")
        } catch (expected: Exception) {
        }

        assertEquals(
            "DELETE applications/$PKG/edits/$TEMP_EDIT",
            transport.calls.last().let { "${it.method} ${it.path}" }
        )
        assertTrue(transport.calls.none { it.path.endsWith(":commit") })
    }

    @Test
    fun failedAutoCommitDeletesTemporaryEditAndRethrows() {
        val transport = RecordingTransport { method, path ->
            if (path.endsWith(":commit")) 400 to """{"error":{"code":400,"message":"changesNotSentForReview"}}"""
            else ok(method, path)
        }
        try {
            Api(transport).testersUpdate(TestersUpdateModel(PKG, null, "beta", listOf("g@example.com"), null))
            fail("Expected the commit error to propagate")
        } catch (expected: Exception) {
        }

        assertEquals(
            listOf(
                "POST applications/$PKG/edits",
                "PUT applications/$PKG/edits/$TEMP_EDIT/testers/beta",
                "POST applications/$PKG/edits/$TEMP_EDIT:commit",
                "DELETE applications/$PKG/edits/$TEMP_EDIT"
            ),
            transport.calls.map { "${it.method} ${it.path}" }
        )
    }

    @Test
    fun autoCommitForwardsChangesNotSentForReview() {
        val transport = RecordingTransport(ok)
        val api = object : Testers {
            override val androidPublisher = Api(transport).androidPublisher
            override val changesNotSentForReviewOnAutoCommit = true
        }
        api.testersUpdate(TestersUpdateModel(PKG, null, "beta", listOf("g@example.com"), null))

        assertTrue(transport.urls.last().contains("changesNotSentForReview=true"))
    }

    @Test
    fun testersPatchUsesPatchMethod() {
        val transport = RecordingTransport(ok)
        Api(transport).testersPatch(TestersPatchModel(PKG, "e", "beta", listOf("g@example.com"), null))

        assertEquals("PATCH applications/$PKG/edits/e/testers/beta", transport.calls.single().let { "${it.method} ${it.path}" })
    }

    @Test
    fun listingsPatchUsesPatchMethod() {
        val transport = RecordingTransport(ok)
        Api(transport).listingsPatch(ListingsPatchModel(PKG, "e", "en-US", null, null, "Title", null, null))

        val call = transport.calls.single()
        assertEquals("PATCH applications/$PKG/edits/e/listings/en-US", "${call.method} ${call.path}")
        assertEquals("""{"title":"Title"}""", call.body)
    }

    @Test
    fun tracksUpdateSendsFullRelease() {
        val transport = RecordingTransport(ok)
        val release = TrackReleaseModel(
            versionCodes = listOf(41L, 42L),
            userFraction = 0.1,
            status = "inProgress",
            name = "4.2",
            releaseNotes = mapOf("en-US" to "Bug fixes"),
            inAppUpdatePriority = 3
        )
        Api(transport).tracksUpdate(TracksUpdateModel(PKG, "e", "production", release, null))

        val body = GsonFactory.getDefaultInstance().createJsonParser(transport.calls.single().body)
            .parse(com.google.api.services.androidpublisher.model.Track::class.java)
        val sent = body.releases.single()
        assertEquals(listOf(41L, 42L), sent.versionCodes)
        assertEquals("4.2", sent.name)
        assertEquals(3, sent.inAppUpdatePriority)
        assertEquals("inProgress", sent.status)
        assertEquals("en-US", sent.releaseNotes.single().language)
        assertEquals("Bug fixes", sent.releaseNotes.single().text)
    }

    @Test
    fun tracksReleasesListUsesApplicationsParent() {
        val transport = RecordingTransport(ok)
        Api(transport).tracksReleasesList(TracksReleasesListModel(PKG, "beta", null))

        assertEquals("GET applications/$PKG/tracks/beta/releases", transport.calls.single().let { "${it.method} ${it.path}" })
    }

    private companion object {
        const val PKG = "com.example.app"
        const val TEMP_EDIT = "temp-edit"
    }
}
