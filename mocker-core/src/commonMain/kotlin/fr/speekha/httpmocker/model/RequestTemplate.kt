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

package fr.speekha.httpmocker.model

import fr.speekha.httpmocker.io.HttpRequest

/**
 * Describes a request to match
 */
data class RequestTemplate(

    /**
     * Request has to match exactly (extra parameters implies a failure)
     */
    val exactMatch: Boolean = false,

    /**
     * Protocol (HTTP, HTTPS)
     */
    val protocol: String? = null,

    /**
     * HTTP method (GET, POST...)
     */
    val method: String? = null,

    /**
     * URL host name
     */
    val host: String? = null,

    /**
     * URL TCP port
     */
    val port: Int? = null,

    /**
     * URL path
     */
    val path: String? = null,

    /**
     * List of request headers
     */
    val headers: List<NamedParameter> = emptyList(),

    /**
     * Query parameters
     */
    val params: List<NamedParameter> = emptyList(),

    /**
     * Request body
     */
    val body: String? = null
) {
    override fun equals(other: Any?): Boolean = other is RequestTemplate &&
            exactMatch == other.exactMatch &&
            protocol == other.protocol &&
            method == other.method &&
            host == other.host &&
            port == other.port &&
            path == other.path &&
            headers.sortedBy { it.name } == other.headers.sortedBy { it.name } &&
            params.sortedBy { it.name } == other.params.sortedBy { it.name } &&
            body == other.body

    override fun hashCode(): Int {
        var result = exactMatch.hashCode()
        result = 31 * result + port.hashCode()
        result = 31 * result + protocol.hashCode()
        result = 31 * result + method.hashCode()
        result = 31 * result + host.hashCode()
        result = 31 * result + path.hashCode()
        result = 31 * result + headers.hashCode()
        result = 31 * result + params.hashCode()
        result = 31 * result + body.hashCode()
        return result
    }
}

/**
 * Converts an OkHttp Request to a template
 * @return the request description
 */
internal fun HttpRequest.toDescriptor() = RequestTemplate(
    method = method,
    body = body?.asLiteralRegex(),
    params = params,
    headers = headers
)

private fun String?.asLiteralRegex(): String? = this?.let { Regex.escape(it) }
