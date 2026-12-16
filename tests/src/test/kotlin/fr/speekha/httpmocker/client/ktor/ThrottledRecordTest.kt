/*
 * Copyright 2019-2026 David Blanc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package fr.speekha.httpmocker.client.ktor

import fr.speekha.httpmocker.Mode
import fr.speekha.httpmocker.custom.CustomMapper
import fr.speekha.httpmocker.ktor.builder.mockableHttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.concurrent.TimeUnit

@DisplayName("Record tests with Ktor and a throttled server")
class ThrottledRecordTest {

    private val server = MockWebServer()

    @TempDir
    lateinit var folder: File

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    @DisplayName(
        "When recording a response received in chunks smaller than the read buffer, " +
            "then the full body should be returned and recorded"
    )
    fun `should record response body received in small chunks`() = runBlocking {
        val body = (0 until BODY_SIZE).joinToString("") { ('a' + it % ALPHABET_SIZE).toString() }
        server.enqueue(
            MockResponse()
                .setBody(body)
                .addHeader("Content-Type", "text/plain")
                .throttleBody(CHUNK_SIZE, CHUNK_PERIOD_MS, TimeUnit.MILLISECONDS)
        )

        val client = mockableHttpClient(CIO) {
            mock {
                parseScenariosWith(CustomMapper())
                recordScenariosIn(folder.absolutePath)
                failOnRecordingError(true)
                setMode(Mode.RECORD)
            }
        }

        val response = client.use { it.get(server.url("/throttled").toString()).bodyAsText() }

        assertEquals(body, response)
        assertEquals(body, File(folder, "throttled_body_0.txt").readText())
    }

    private companion object {
        const val BODY_SIZE = 5000
        const val ALPHABET_SIZE = 26
        const val CHUNK_SIZE = 500L
        const val CHUNK_PERIOD_MS = 50L
    }
}
