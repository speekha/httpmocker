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

package fr.speekha.httpmocker.policies

import fr.speekha.httpmocker.io.HttpRequest

/**
 * Allows to specify path and naming conventions for configuration files.
 */
fun interface FilingPolicy {

    /**
     * Computes the path where the appropriate configuration file should be for this request.
     * @param request the intercepted OkHttpRequest
     * @return the path where the JSON configuration can be loaded
     */
    fun getPath(request: HttpRequest): String
}

/**
 * Joins path segments into a file path, using "index" as file name when the last segment is empty.
 * @param fileType the extension to append to the file name
 * @return the file path built from these segments
 */
internal fun List<String>.toFilePath(fileType: String): String =
    joinToString("/") + if (last() == "") "index.$fileType" else ".$fileType"
