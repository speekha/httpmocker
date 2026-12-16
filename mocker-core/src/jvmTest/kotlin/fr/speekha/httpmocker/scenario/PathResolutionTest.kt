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

import org.junit.Test
import kotlin.test.assertEquals

class PathResolutionTest {

    @Test
    fun `should resolve body file in the same folder`() {
        assertEquals("folder/body.txt", resolveRelativePath("folder/scenario.json", "body.txt"))
    }

    @Test
    fun `should resolve body file in a child folder`() {
        assertEquals("folder/child/body.txt", resolveRelativePath("folder/scenario.json", "child/body.txt"))
    }

    @Test
    fun `should resolve body file in a parent folder`() {
        assertEquals("other/body.txt", resolveRelativePath("folder/scenario.json", "../other/body.txt"))
    }

    @Test
    fun `should resolve body file several folders up`() {
        assertEquals("other/body.txt", resolveRelativePath("folder/sub/scenario.json", "../../other/body.txt"))
    }

    @Test
    fun `should ignore current folder segments`() {
        assertEquals("folder/body.txt", resolveRelativePath("folder/scenario.json", "./body.txt"))
    }

    @Test
    fun `should not go above the root folder`() {
        assertEquals("body.txt", resolveRelativePath("scenario.json", "../../body.txt"))
    }
}
