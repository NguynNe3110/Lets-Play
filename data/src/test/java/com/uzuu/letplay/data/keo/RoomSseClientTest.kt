package com.uzuu.letplay.data.keo

import com.uzuu.letplay.data.keo.sse.RoomSseClient
import com.uzuu.letplay.data.keo.sse.RoomSseParser
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.shared.error.AppException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

class RoomSseClientTest {

    private lateinit var server: MockWebServer

    @BeforeTest
    fun setUp() {
        server = MockWebServer().apply { start() }
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun parserHandlesBomMultilineCommentsAndRetryFields() {
        val parser = RoomSseParser(initialLastEventId = "1")
        assertNull(parser.addLine("\uFEFF: heartbeat"))
        assertNull(parser.addLine("retry: 500"))
        assertEquals(500L, parser.retryMilliseconds)
        assertNull(parser.addLine("id: 2"))
        assertNull(parser.addLine("event: room.updated"))
        assertNull(parser.addLine("data: {\"roomId\":\"r1\","))
        assertNull(parser.addLine("data: \"revision\":2}"))
        val message = parser.addLine("")
        assertEquals("room.updated", message?.type)
        assertEquals("2", message?.id)
        assertEquals("{\"roomId\":\"r1\",\n\"revision\":2}", message?.data)
    }

    @Test
    fun clientParsesAllSupportedEventsAndReconnectsWithLastEventId() = runTest {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody(
                    buildString {
                        append("retry: 200\n")
                        append("id: 10\n")
                        append("event: ready\n")
                        append("data: {\"roomId\":\"room-1\",\"revision\":10}\n\n")
                        append("event: heartbeat\n")
                        append("data: {}\n\n")
                        append("id: 11\n")
                        append("event: room.updated\n")
                        append("data: {\"roomId\":\"room-1\",\"revision\":11,\"changedAt\":\"2026-12-07T10:00:00Z\"}\n\n")
                    }
                )
        )
        server.enqueue(MockResponse().setResponseCode(503))
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody(
                    buildString {
                        append("id: 12\n")
                        append("event: room.presence\n")
                        append(
                            "data: {\"roomId\":\"room-1\",\"membershipId\":\"m1\",\"online\":true," +
                                "\"onlineMembershipIds\":[\"m1\"],\"revision\":12}\n\n"
                        )
                        append("id: 13\n")
                        append("event: room.proposal-created\n")
                        append("data: {\"roomId\":\"room-1\",\"proposalId\":\"p1\",\"title\":\"Phở\"}\n\n")
                    }
                )
        )

        val client = RoomSseClient(
            okHttpClient = OkHttpClient(),
            baseUrl = server.url("/").toString(),
            defaultReconnectDelayMs = 1_000L
        )

        val events = client.watch(roomId = "room-1", accessToken = "room-tok", lastKnownRevision = 9L)
            .take(4)
            .toList()

        assertEquals(RoomEvent.Ready(roomId = "room-1", revision = 10L), events[0])
        assertEquals(RoomEvent.Updated(roomId = "room-1", revision = 11L, changedAt = "2026-12-07T10:00:00Z"), events[1])
        assertEquals(
            RoomEvent.Presence(
                roomId = "room-1",
                membershipId = "m1",
                online = true,
                onlineMembershipIds = listOf("m1"),
                revision = 12L
            ),
            events[2]
        )
        assertEquals(RoomEvent.ProposalCreated(roomId = "room-1", proposalId = "p1", title = "Phở"), events[3])

        val req1 = server.takeRequest()
        assertEquals("/api/rooms/room-1/events", req1.path)
        assertEquals("Bearer room-tok", req1.getHeader("Authorization"))
        assertEquals("9", req1.getHeader("Last-Event-ID"))

        val req2 = server.takeRequest()
        assertEquals("11", req2.getHeader("Last-Event-ID"))
        val req3 = server.takeRequest()
        assertEquals("11", req3.getHeader("Last-Event-ID"))
    }

    @Test
    fun clientStopsOnTerminal4xxAndDecodeErrors() = runTest {
        server.enqueue(MockResponse().setResponseCode(401))
        val client = RoomSseClient(OkHttpClient(), server.url("/").toString())

        val authError = assertFailsWith<AppException.ServerError> {
            client.watch(roomId = "room-1", accessToken = "bad-tok").toList()
        }
        assertEquals(401, authError.httpCode)
        assertEquals(1, server.requestCount)

        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody("event: ready\ndata: {not-valid-json\n\n")
        )
        assertFailsWith<AppException.ParseError> {
            client.watch(roomId = "room-1", accessToken = "tok").toList()
        }
        assertEquals(2, server.requestCount)

        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("{}")
        )
        assertFailsWith<AppException.ParseError> {
            client.watch(roomId = "room-1", accessToken = "tok").toList()
        }
    }

    @Test
    fun clientPropagatesCancellationException() = runTest {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody("event: ready\ndata: {\"roomId\":\"r1\",\"revision\":1}\n\n")
        )
        val client = RoomSseClient(OkHttpClient(), server.url("/").toString())
        assertFailsWith<CancellationException> {
            client.watch(roomId = "r1", accessToken = "tok").collect {
                throw CancellationException("stop")
            }
        }
    }
}
