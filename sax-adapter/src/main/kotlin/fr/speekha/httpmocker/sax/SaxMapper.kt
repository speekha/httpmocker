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

package fr.speekha.httpmocker.sax

import fr.speekha.httpmocker.model.Matcher
import fr.speekha.httpmocker.serialization.Mapper
import fr.speekha.httpmocker.serialization.XML_FORMAT
import javax.xml.parsers.SAXParserFactory

class SaxMapper : Mapper {

    override val supportedFormat: String = XML_FORMAT

    /**
     * SAX parsers and handlers are stateful and not thread-safe (neither is SAXParserFactory),
     * so a new set is created for each call.
     */
    override fun deserialize(payload: String): List<Matcher>? {
        val handler = ScenarioHandler()
        SAXParserFactory.newInstance().newSAXParser().parse(payload.byteInputStream(), handler)
        return handler.getScenarios()
    }

    override fun serialize(matchers: List<Matcher>): String = matchers.toXml()
}
