package com.sabrina.gooline

import com.sabrina.gooline.features.orders.data.SupabaseOrdersRepositoryImpl
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupabaseOrdersRepositoryIntegrationTest {

    private val mockWebServer = MockWebServer()
    private lateinit var repository: SupabaseOrdersRepositoryImpl

    @Before
    fun setUp() {
        mockWebServer.start()
        val localUrl = mockWebServer.url("/").toString()

        val client = createSupabaseClient(
            supabaseUrl = localUrl,
            supabaseKey = "dummy-key"
        ) {
            install(Postgrest)
        }

        repository = SupabaseOrdersRepositoryImpl(client)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `getAvailableCargos parses JSON correctly`() = runTest {
        val jsonPayload = """
            [
                {
                    "id": "123",
                    "title": "Box",
                    "status": "pending",
                    "from_city": "Tashkent",
                    "from_date": "2026-08-20",
                    "to_city": "Samarkand",
                    "to_date": "2026-08-21",
                    "distance": 300,
                    "transport_type": "Truck",
                    "weight": 1500,
                    "volume": 12,
                    "price": 250,
                    "cargo_type": "General",
                    "payment_type": "Cash"
                }
            ]
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(jsonPayload)
        )

        val result = repository.getAvailableCargos()

        assertEquals(1, result.size)
        assertEquals("123", result[0].id)
    }

    @Test
    fun `getAvailableCargos when server error occurs returns empty list safely`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("""{"message": "Internal Server Error"}""")
        )

        val result = repository.getAvailableCargos()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getCargoById when record not found or server error occurs returns null safely`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody("""{"message": "Not Found"}""")
        )

        val result = repository.getCargoById("invalid_id")

        assertNull(result)
    }
}