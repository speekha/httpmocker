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

package fr.speekha.httpmocker.scenario

/**
 * Resolves the path of a response body file relative to the scenario file that references it.
 * `..` segments go up one folder (but never above the root folder), `.` and empty segments are ignored.
 * @param scenarioPath the path of the scenario file
 * @param bodyFile the body file path, relative to the scenario file's folder
 * @return the path of the body file
 */
internal fun resolveRelativePath(scenarioPath: String, bodyFile: String): String =
    concatenatePaths(scenarioPath, bodyFile).normalize().joinToString("/")

private fun concatenatePaths(base: String, child: String) =
    base.split("/").dropLast(1) + child.split("/")

private fun List<String>.normalize(): List<String> = fold(ArrayDeque<String>()) { segments, segment ->
    when (segment) {
        "", "." -> Unit
        ".." -> segments.removeLastOrNull()
        else -> segments.addLast(segment)
    }
    segments
}
