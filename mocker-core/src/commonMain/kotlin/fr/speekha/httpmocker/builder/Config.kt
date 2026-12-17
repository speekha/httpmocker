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

package fr.speekha.httpmocker.builder

import fr.speekha.httpmocker.Mode
import fr.speekha.httpmocker.io.RequestWriter
import fr.speekha.httpmocker.policies.FilingPolicy
import fr.speekha.httpmocker.scenario.ScenarioProvider
import fr.speekha.httpmocker.serialization.Mapper

/**
 * Builder to instantiate an interceptor.
 */
data class Config(
    val filingPolicy: List<FilingPolicy> = emptyList(),
    val openFile: FileLoader? = null,
    val mapper: Mapper? = null,
    val simulatedDelay: Long = 0,
    val mode: Mode = Mode.DISABLED,
    val showSavingErrors: Boolean = false,
    val providers: List<ScenarioProvider> = emptyList(),
    val requestWriter: RequestWriter? = null
) {
    operator fun plus(policy: FilingPolicy) = Config(
        filingPolicy + policy,
        openFile, mapper,
        simulatedDelay,
        mode,
        showSavingErrors,
        providers,
        requestWriter
    )
}
