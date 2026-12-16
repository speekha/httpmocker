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

import fr.speekha.httpmocker.io.IOException
import fr.speekha.httpmocker.io.MockedNetworkException
import fr.speekha.httpmocker.model.NetworkError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class CreateExceptionTest {

    @Test
    fun `supported exception type is instantiated with its message`() {
        val exception = createException(NetworkError("kotlin.IllegalArgumentException", "bad argument"))

        assertIs<IllegalArgumentException>(exception)
        assertEquals("bad argument", exception.message)
    }

    @Test
    fun `library IOException is supported`() {
        val exception = createException(NetworkError("fr.speekha.httpmocker.io.IOException", "connection lost"))

        assertIs<IOException>(exception)
        assertEquals("connection lost", exception.message)
    }

    @Test
    fun `missing message is kept null`() {
        val exception = createException(NetworkError("kotlin.IllegalStateException"))

        assertIs<IllegalStateException>(exception)
        assertNull(exception.message)
    }

    @Test
    fun `unsupported exception type falls back to MockedNetworkException`() {
        val exception = createException(NetworkError("com.example.CustomException", "custom"))

        assertIs<MockedNetworkException>(exception)
        assertEquals("com.example.CustomException", exception.exceptionType)
        assertEquals("custom", exception.message)
    }
}
