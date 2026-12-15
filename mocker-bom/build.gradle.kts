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

plugins {
    id("java-platform")
}


description = "Bom module of HttpMocker"

javaPlatform {
    allowDependencies()
}

val excludes = arrayOf("mocker-bom", "demo", "demo-ios", "tests", "tests-ios")

dependencies {
    constraints {
        project.rootProject.subprojects.forEach { subproject ->
            if (subproject.name !in excludes) {
                api(subproject)
            }
        }
    }
}

apply(from = "../gradle/publish.gradle")
