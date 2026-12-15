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

private val supportedExceptions: Map<String, (String?) -> Throwable> = mapOf(
    "kotlin.Exception" to { message -> Exception(message) },
    "kotlin.RuntimeException" to { message -> RuntimeException(message) },
    "kotlin.IllegalStateException" to { message -> IllegalStateException(message) },
    "kotlin.IllegalArgumentException" to { message -> IllegalArgumentException(message) },
    "kotlin.UnsupportedOperationException" to { message -> UnsupportedOperationException(message) },
    "fr.speekha.httpmocker.io.IOException" to { message -> IOException(message) }
)

actual fun createException(error: NetworkError): Throwable =
    supportedExceptions[error.exceptionType]?.invoke(error.message)
        ?: MockedNetworkException(error.exceptionType, error.message)
