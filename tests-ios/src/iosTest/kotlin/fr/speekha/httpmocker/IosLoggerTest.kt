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

package fr.speekha.httpmocker

import fr.speekha.httpmocker.client.ktor.FakeNetworkEngine
import fr.speekha.httpmocker.ktor.builder.logging
import fr.speekha.httpmocker.ktor.builder.mockableHttpClient
import fr.speekha.httpmocker.model.ResponseDescriptor
import io.ktor.client.request.get
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class IosLoggerTest {

    private data class Entry(val level: LogLevel, val tag: String, val message: String, val exception: Throwable?)

    private val entries = mutableListOf<Entry>()
    private val recordEntry: LogOutput = { level, tag, message, exception ->
        entries += Entry(level, tag, message, exception)
    }
    private val logger = IosLogger(IosLoggerTest::class)

    @BeforeTest
    fun setUp() {
        LogConfiguration.output = recordEntry
    }

    @AfterTest
    fun tearDown() {
        LogConfiguration.minLevel = LogLevel.WARN
        LogConfiguration.output = LogConfiguration::printOutput
    }

    @Test
    fun `default level only keeps warnings and errors`() {
        logAllLevels()

        assertEquals(listOf(LogLevel.WARN, LogLevel.ERROR), entries.map { it.level })
    }

    @Test
    fun `debug level keeps all messages`() {
        LogConfiguration.minLevel = LogLevel.DEBUG

        logAllLevels()

        assertEquals(listOf(LogLevel.DEBUG, LogLevel.INFO, LogLevel.WARN, LogLevel.ERROR), entries.map { it.level })
    }

    @Test
    fun `none level disables all messages`() {
        LogConfiguration.minLevel = LogLevel.NONE

        logAllLevels()

        assertTrue(entries.isEmpty())
    }

    @Test
    fun `output receives tag message and exception`() {
        val exception = IllegalStateException("failure")

        logger.error("error message", exception)

        val entry = entries.single()
        assertEquals("IosLoggerTest", entry.tag)
        assertEquals("error message", entry.message)
        assertSame(exception, entry.exception)
    }

    @Test
    fun `logging configured through the client DSL applies to library loggers`() = runBlocking {
        LogConfiguration.output = LogConfiguration::printOutput

        mockableHttpClient(FakeNetworkEngine()) {
            logging {
                minLevel = LogLevel.INFO
                output = recordEntry
            }
            mock {
                setMode(Mode.ENABLED)
                useDynamicMocks { ResponseDescriptor(body = "mocked") }
            }
        }.use { client ->
            client.get("http://example.com/path")
        }

        assertTrue(entries.isNotEmpty())
        assertTrue(entries.all { it.level >= LogLevel.INFO })
    }

    private fun logAllLevels() {
        logger.debug("debug")
        logger.info("info")
        logger.warn("warn")
        logger.error("error")
    }
}
